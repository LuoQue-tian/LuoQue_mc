package dev.polv.xcraft.config;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.slf4j.LoggerFactory;

/** Version-independent configuration. Loading never rewrites an existing file. */
public final class JsonConfigStore implements ConfigStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final Path path;
    private final Map<Multiplier, Integer> values = new EnumMap<>(Multiplier.class);
    private final Map<Overrides, List<String>> lists = new EnumMap<>(Overrides.class);
    private boolean writable = true;
    public JsonConfigStore(Path path) { this.path = path; reset(); }
    private void reset() {
        for (Multiplier m : Multiplier.values()) values.put(m, m.min);
        for (Overrides o : Overrides.values()) lists.put(o, new ArrayList<>());
    }
    public int get(Multiplier m) { return values.get(m); }
    public void set(Multiplier m, int n) { values.put(m, n); }
    public List<String> getList(Overrides o) { return List.copyOf(lists.get(o)); }
    public void setList(Overrides o, List<String> entries) { lists.put(o, new ArrayList<>(entries)); }
    public void load() {
        reset(); writable = true;
        boolean exists = Files.exists(path);
        Path source = exists ? path : path.resolveSibling("xcraft.json");
        if (Files.exists(source)) {
            try (Reader reader = Files.newBufferedReader(source)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (exists && (!json.has("schemaVersion") || integer(json.get("schemaVersion")) != 1))
                    throw new IllegalArgumentException("Unsupported schemaVersion");
                for (Multiplier m : Multiplier.values()) {
                    if (!json.has(m.key)) continue;
                    try {
                        int n = integer(json.get(m.key));
                        if (n < m.min || n > 64) throw new IllegalArgumentException("out of range");
                        values.put(m, n);
                    } catch (RuntimeException e) { warn("Ignored invalid " + m.key); }
                }
                for (Overrides o : Overrides.values()) {
                    if (!json.has(o.key)) continue;
                    if (!json.get(o.key).isJsonArray()) { warn("Ignored invalid " + o.key); continue; }
                    Map<String, Integer> valid = new LinkedHashMap<>();
                    for (JsonElement element : json.getAsJsonArray(o.key)) {
                        try {
                            String entry = element.getAsString();
                            int split = entry.lastIndexOf('=');
                            String id = XcraftConfig.normalize(entry.substring(0, split));
                            int n = Integer.parseInt(entry.substring(split + 1).trim());
                            if (n < 1 || n > 64) throw new IllegalArgumentException("out of range");
                            valid.put(id, n);
                        } catch (RuntimeException e) { warn("Ignored invalid " + o.key + " entry"); }
                    }
                    lists.put(o, valid.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList());
                }
            } catch (IOException | RuntimeException e) {
                reset(); writable = false;
                LoggerFactory.getLogger("Twice the Yield").error("Cannot load {}; file preserved, editing disabled", source, e);
                return;
            }
        }
        if (!exists) {
            try { save(); } catch (RuntimeException e) { warn("Initial configuration could not be saved; edits can be retried"); }
        }
    }
    private static int integer(JsonElement e) {
        if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) throw new IllegalArgumentException("not an integer");
        return e.getAsBigDecimal().intValueExact();
    }
    private static void warn(String message) { LoggerFactory.getLogger("Twice the Yield").warn(message); }
    public void save() {
        if (!writable) throw new IllegalStateException("Repair or remove the invalid configuration before editing");
        JsonObject json = new JsonObject();
        json.addProperty("schemaVersion", 1);
        for (Multiplier m : Multiplier.values()) json.addProperty(m.key, values.get(m));
        for (Overrides o : Overrides.values()) json.add(o.key, GSON.toJsonTree(lists.get(o)));
        Path temporary = null;
        try {
            Files.createDirectories(path.getParent());
            temporary = Files.createTempFile(path.getParent(), "twice-the-yield-", ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary)) { GSON.toJson(json, writer); }
            try { Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException e) { throw new UncheckedIOException(e); }
        finally {
            if (temporary != null) try { Files.deleteIfExists(temporary); } catch (IOException ignored) {}
        }
    }
}
