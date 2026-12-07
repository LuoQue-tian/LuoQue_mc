package dev.polv.xcraft.config;

import java.nio.file.Path;
import java.util.*;

/** Shared rules: per-mob > hostile/other > global. Zero means inherit for categories. */
public final class XcraftConfig {
    public static final int MIN = 1, MAX = 64;
    private static ConfigStore store;
    private static volatile Map<Overrides, Map<String, Integer>> ruleCache = Map.of();
    private XcraftConfig() {}
    public static void init(Path dir) {
        store = new JsonConfigStore(dir.resolve("twice-the-yield.json"));
        store.load();
        refreshRuleCache();
    }
    public static int get(Multiplier m) { return store == null ? m.min : store.get(m); }
    public static void set(Multiplier m, int n) {
        if (n < m.min || n > MAX) throw new IllegalArgumentException("Multiplier out of range");
        int previous = store.get(m);
        store.set(m, n);
        try { store.save(); } catch (RuntimeException e) { store.set(m, previous); throw e; }
    }
    public static int mobMultiplier(String id, boolean hostile) {
        Integer own = override(Overrides.MOB, id);
        if (own != null) return own;
        int category = get(hostile ? Multiplier.HOSTILE : Multiplier.PASSIVE);
        return category == 0 ? get(Multiplier.MOBS) : category;
    }
    public static int blockMultiplier(String id, boolean ore) {
        Integer n = override(Overrides.BLOCK, id);
        return n == null ? 1 : n;
    }
    public static Integer override(Overrides o, String id) { return overrides(o).get(normalize(id)); }
    public static Map<String, Integer> overrides(Overrides o) { return ruleCache.getOrDefault(o, Map.of()); }
    private static void refreshRuleCache() {
        Map<Overrides, Map<String, Integer>> snapshot = new EnumMap<>(Overrides.class);
        for (Overrides o : Overrides.values()) {
            Map<String, Integer> entries = new LinkedHashMap<>();
            for (String entry : store.getList(o)) {
                int at = entry.lastIndexOf('=');
                entries.put(entry.substring(0, at), Integer.parseInt(entry.substring(at + 1)));
            }
            snapshot.put(o, Collections.unmodifiableMap(entries));
        }
        ruleCache = Collections.unmodifiableMap(snapshot);
    }
    public static void setOverride(Overrides o, String id, int n) {
        setOverrides(o, Map.of(id, n));
    }
    /** A scoped, immutable undo receipt. Zero represents an absent rule, not multiplier zero. */
    public record RuleEdit(Overrides kind, Map<String, Integer> before, Map<String, Integer> after) {
        public RuleEdit { before = Map.copyOf(before); after = Map.copyOf(after); }
    }
    public static final class UndoConflictException extends IllegalStateException {
        public UndoConflictException() { super("Affected rules changed after this edit"); }
    }
    /** Validate everything first and save once; a failed disk write rolls the whole batch back. */
    public static RuleEdit setOverrides(Overrides o, Map<String, Integer> updates) {
        Map<String, Integer> canonical = new LinkedHashMap<>();
        updates.forEach((id, n) -> {
            if (n == null || n < 0 || n > MAX) throw new IllegalArgumentException("Multiplier out of range");
            if (canonical.putIfAbsent(normalize(id), n) != null) throw new IllegalArgumentException("Duplicate canonical ID");
        });
        Map<String, Integer> entries = new LinkedHashMap<>(overrides(o)), before = new LinkedHashMap<>();
        canonical.forEach((id, n) -> {
            before.put(id, entries.getOrDefault(id, 0));
            if (n == 0) entries.remove(id); else entries.put(id, n);
        });
        if (!canonical.isEmpty()) {
            List<String> previous = store.getList(o);
            store.setList(o, entries.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).toList());
            try { store.save(); } catch (RuntimeException e) { store.setList(o, previous); throw e; }
            refreshRuleCache();
        }
        return new RuleEdit(o, before, canonical);
    }
    /** Preserve unrelated edits; refuse to overwrite a later edit to any affected rule. */
    public static void undo(RuleEdit edit) {
        Map<String, Integer> current = overrides(edit.kind());
        if (edit.after().entrySet().stream().anyMatch(e -> !Objects.equals(current.getOrDefault(e.getKey(), 0), e.getValue())))
            throw new UndoConflictException();
        setOverrides(edit.kind(), edit.before());
    }
    static String normalize(String id) {
        String key = Objects.requireNonNull(id).trim().toLowerCase(Locale.ROOT);
        if (!key.contains(":")) key = "minecraft:" + key;
        if (!key.matches("[a-z0-9_.-]+:[a-z0-9/._-]+")) throw new IllegalArgumentException("Invalid registry ID");
        return key;
    }
    public static void reload() { store.load(); refreshRuleCache(); }
    public static String summary() {
        return "blocks=" + overrides(Overrides.BLOCK).size() + ", mobs=" + overrides(Overrides.MOB).size()
            + ", global mobs x" + get(Multiplier.MOBS) + ", XP x" + get(Multiplier.XP);
    }
}
