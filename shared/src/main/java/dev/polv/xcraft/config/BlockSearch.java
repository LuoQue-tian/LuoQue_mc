package dev.polv.xcraft.config;

import java.util.Locale;
import java.util.Set;

/** Pure selection semantics; tags select concrete source blocks and are not persistent rules. */
public final class BlockSearch {
    private BlockSearch() {}
    public static boolean matches(String id, String label, Set<String> tags, String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        if (!q.startsWith("#")) return id.contains(q) || label.toLowerCase(Locale.ROOT).contains(q);
        String tag = q.substring(1);
        if (tag.equals("ores")) return id.endsWith("_ore") || id.equals("minecraft:ancient_debris")
            || tags.contains("c:ores") || tags.contains("forge:ores");
        return tags.stream().anyMatch(t -> t.contains(tag));
    }
}
