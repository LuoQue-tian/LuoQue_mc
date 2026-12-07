package dev.polv.xcraft.config;

import java.nio.file.*;
import java.util.*;

/** Runs without bootstrapping Minecraft: migration, rule precedence and disk-error recovery. */
public final class ConfigRulesTest {
    private static int checks;
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("twice-the-yield-tests-");
        try {
            Path empty = Files.createDirectory(root.resolve("empty"));
            XcraftConfig.init(empty);
            check(XcraftConfig.get(Multiplier.XP) == 1, "Default XP is vanilla");
            check(XcraftConfig.mobMultiplier("zombie", true) == 1, "Default mobs are vanilla");
            check(XcraftConfig.blockMultiplier("stone", false) == 1, "Default blocks are vanilla");
            XcraftConfig.set(Multiplier.MOBS, 2);
            check(XcraftConfig.mobMultiplier("zombie", true) == 2, "Hostile inherits global");
            XcraftConfig.set(Multiplier.HOSTILE, 3);
            check(XcraftConfig.mobMultiplier("zombie", true) == 3, "Hostile overrides global");
            check(XcraftConfig.mobMultiplier("cow", false) == 2, "Other category still inherits");
            XcraftConfig.setOverride(Overrides.MOB, " ZOMBIE ", 4);
            check(XcraftConfig.mobMultiplier("minecraft:zombie", true) == 4, "Per-mob wins; ID canonicalized");
            XcraftConfig.setOverride(Overrides.MOB, "zombie", 0);
            check(XcraftConfig.mobMultiplier("zombie", true) == 3, "Removing rule restores inheritance");
            XcraftConfig.set(Multiplier.HOSTILE, 0);
            check(XcraftConfig.mobMultiplier("zombie", true) == 2, "Category 0 restores global inheritance");
            XcraftConfig.setOverride(Overrides.BLOCK, "stone", 64);
            XcraftConfig.set(Multiplier.XP, 5);
            XcraftConfig.init(empty);
            check(XcraftConfig.blockMultiplier("minecraft:stone", false) == 64, "Block persists across reinit");
            check(XcraftConfig.get(Multiplier.XP) == 5, "XP persists across reinit");
            for (int n : new int[]{-1, 65}) {
                try { XcraftConfig.set(Multiplier.XP, n); throw new AssertionError("Accepted invalid value"); }
                catch (IllegalArgumentException expected) { check(XcraftConfig.get(Multiplier.XP) == 5, "Invalid value preserves settings"); }
            }
            Path legacy = Files.createDirectory(root.resolve("legacy"));
            String old = "{\"oreDropMultiplier\":9,\"entityDropMultiplier\":3,\"xpMultiplier\":2,\"furnaceSpeedMultiplier\":64,\"blockDropMultipliers\":[\"stone=4\",\"dirt=1000\",\"bad\"],\"mobDropMultipliers\":[\"cow=6\"]}";
            Files.writeString(legacy.resolve("xcraft.json"), old);
            XcraftConfig.init(legacy);
            check(Files.readString(legacy.resolve("xcraft.json")).equals(old), "Legacy file untouched");
            check(XcraftConfig.blockMultiplier("stone", false) == 4, "Block migration");
            check(XcraftConfig.blockMultiplier("dirt", false) == 1, "Out-of-range rule skipped");
            check(XcraftConfig.blockMultiplier("diamond_ore", true) == 1, "Old global ores not imported");
            check(XcraftConfig.mobMultiplier("cow", false) == 6, "Mob migration");
            check(XcraftConfig.get(Multiplier.XP) == 2, "XP migration");
            check(!Files.readString(legacy.resolve("twice-the-yield.json")).contains("furnace"), "Furnace settings omitted");
            XcraftConfig.set(Multiplier.XP, 7);
            XcraftConfig.init(legacy);
            check(XcraftConfig.get(Multiplier.XP) == 7, "Existing config wins over legacy");
            Path invalid = Files.createDirectory(root.resolve("invalid"));
            Path file = invalid.resolve("twice-the-yield.json");
            Files.writeString(file, "{not-json");
            XcraftConfig.init(invalid);
            try { XcraftConfig.set(Multiplier.XP, 9); throw new AssertionError("Overwrote invalid file"); }
            catch (IllegalStateException expected) { check(Files.readString(file).equals("{not-json"), "Corrupt file preserved"); }
            check(XcraftConfig.get(Multiplier.XP) == 1, "Corrupt config write rolled back");
            Path disk = Files.createDirectory(root.resolve("disk"));
            XcraftConfig.init(disk);
            Path config = disk.resolve("twice-the-yield.json");
            Files.move(config, disk.resolve("backup.json"));
            Files.createDirectory(config); Files.writeString(config.resolve("obstacle"), "keep");
            try { XcraftConfig.set(Multiplier.MOBS, 8); throw new AssertionError("Expected disk failure"); }
            catch (RuntimeException expected) { check(XcraftConfig.get(Multiplier.MOBS) == 1, "Global rolled back on disk error"); }
            try { XcraftConfig.setOverride(Overrides.MOB, "cow", 8); throw new AssertionError("Expected disk failure"); }
            catch (RuntimeException expected) { check(XcraftConfig.overrides(Overrides.MOB).isEmpty(), "Rule rolled back on disk error"); }
            try (var paths = Files.list(disk)) { check(paths.noneMatch(p -> p.toString().endsWith(".tmp")), "Temporary files cleaned after failure"); }
            Path boundaries = Files.createDirectory(root.resolve("boundaries"));
            XcraftConfig.init(boundaries);
            for (Multiplier m : Multiplier.values()) {
                XcraftConfig.set(m, 64);
                check(XcraftConfig.get(m) == 64, "Maximum accepted for " + m);
                for (int n : new int[]{m.min - 1, 65, Integer.MAX_VALUE}) {
                    try { XcraftConfig.set(m, n); throw new AssertionError("Accepted invalid " + m); }
                    catch (IllegalArgumentException expected) { check(XcraftConfig.get(m) == 64, "Invalid boundary preserves " + m); }
                }
            }
            for (Overrides o : Overrides.values()) {
                XcraftConfig.setOverride(o, "minecraft:stone", 64);
                for (int n : new int[]{-1, 65, Integer.MAX_VALUE}) {
                    try { XcraftConfig.setOverride(o, "minecraft:stone", n); throw new AssertionError("Accepted invalid override"); }
                    catch (IllegalArgumentException expected) { check(XcraftConfig.override(o, "stone") == 64, "Invalid override preserves rule"); }
                }
            }
            Path future = Files.createDirectory(root.resolve("future"));
            String futureText = "{\"schemaVersion\":2,\"xpMultiplier\":3}";
            Files.writeString(future.resolve("twice-the-yield.json"), futureText);
            XcraftConfig.init(future);
            try { XcraftConfig.set(Multiplier.XP, 2); throw new AssertionError("Overwrote future schema"); }
            catch (IllegalStateException expected) { check(Files.readString(future.resolve("twice-the-yield.json")).equals(futureText), "Future schema preserved"); }
            Path partial = Files.createDirectory(root.resolve("partial"));
            String partialText = "{\"schemaVersion\":1,\"xpMultiplier\":1.5,\"entityDropMultiplier\":\"4\",\"blockDropMultipliers\":[\"stone=2\",\"stone=3\",\"dirt=65\"]}";
            Files.writeString(partial.resolve("twice-the-yield.json"), partialText);
            XcraftConfig.init(partial);
            check(XcraftConfig.get(Multiplier.XP) == 1, "Fractional multiplier skipped");
            check(XcraftConfig.get(Multiplier.MOBS) == 1, "String multiplier skipped");
            check(XcraftConfig.override(Overrides.BLOCK, "stone") == 3, "Duplicate rule last wins");
            check(XcraftConfig.override(Overrides.BLOCK, "dirt") == null, "Invalid loaded rule skipped");
            check(Files.readString(partial.resolve("twice-the-yield.json")).equals(partialText), "Loading existing config does not rewrite it");
            Path batch = Files.createDirectory(root.resolve("batch"));
            XcraftConfig.init(batch);
            XcraftConfig.setOverride(Overrides.BLOCK, "stone", 7);
            var edit = XcraftConfig.setOverrides(Overrides.BLOCK, Map.of("stone", 4, "dirt", 4, "sand", 4));
            check(XcraftConfig.overrides(Overrides.BLOCK).size() == 3, "Batch updates all rules");
            check(edit.before().get("minecraft:stone") == 7 && edit.before().get("minecraft:dirt") == 0, "Undo records explicit and absent rules");
            XcraftConfig.setOverride(Overrides.BLOCK, "gravel", 6);
            XcraftConfig.undo(edit);
            check(XcraftConfig.override(Overrides.BLOCK, "stone") == 7 && XcraftConfig.override(Overrides.BLOCK, "dirt") == null, "Undo restores prior values and absence");
            check(XcraftConfig.override(Overrides.BLOCK, "gravel") == 6, "Undo preserves unrelated edits");
            var resetEdit = XcraftConfig.setOverrides(Overrides.BLOCK, Map.of("stone", 0, "gravel", 0));
            check(XcraftConfig.overrides(Overrides.BLOCK).isEmpty(), "Batch reset removes rules");
            XcraftConfig.undo(resetEdit);
            check(XcraftConfig.override(Overrides.BLOCK, "gravel") == 6, "Batch reset can be undone");
            var conflict = XcraftConfig.setOverrides(Overrides.BLOCK, Map.of("stone", 4, "dirt", 4));
            XcraftConfig.setOverride(Overrides.BLOCK, "stone", 8);
            try { XcraftConfig.undo(conflict); throw new AssertionError("Undo overwrote later change"); }
            catch (XcraftConfig.UndoConflictException expected) { check(XcraftConfig.override(Overrides.BLOCK, "stone") == 8 && XcraftConfig.override(Overrides.BLOCK, "dirt") == 4, "Conflict aborts whole undo"); }
            var beforeBatch = XcraftConfig.overrides(Overrides.BLOCK);
            try { XcraftConfig.setOverrides(Overrides.BLOCK, Map.of("dirt", 3, "sand", 65)); throw new AssertionError("Partial invalid batch accepted"); }
            catch (IllegalArgumentException expected) { check(XcraftConfig.overrides(Overrides.BLOCK).equals(beforeBatch), "Invalid batch has no partial mutation"); }
            Path batchFile = batch.resolve("twice-the-yield.json");
            Files.move(batchFile, batch.resolve("backup.json")); Files.createDirectory(batchFile); Files.writeString(batchFile.resolve("obstacle"), "keep");
            try { XcraftConfig.setOverrides(Overrides.BLOCK, Map.of("stone", 2, "sand", 2)); throw new AssertionError("Expected batch disk failure"); }
            catch (RuntimeException expected) { check(XcraftConfig.overrides(Overrides.BLOCK).equals(beforeBatch), "Disk failure rolls back entire batch"); }
            check(BlockSearch.matches("minecraft:oak_log", "Oak Log", Set.of("minecraft:logs"), "#logs"), "Partial tag search");
            check(BlockSearch.matches("minecraft:oak_log", "Oak Log", Set.of("minecraft:logs"), "#minecraft:logs"), "Namespaced tag search");
            check(!BlockSearch.matches("minecraft:stone", "Stone", Set.of("minecraft:mineable/pickaxe"), "#unknown"), "Unknown tag has no matches");
            check(BlockSearch.matches("minecraft:ancient_debris", "Ancient Debris", Set.of(), "#ores"), "All ores includes ancient debris");
            check(BlockSearch.matches("minecraft:diamond_ore", "Diamond Ore", Set.of(), "#ORES"), "All ores fallback and case normalization");
            check(!BlockSearch.matches("minecraft:diamond_block", "Diamond Block", Set.of(), "#ores"), "All ores excludes storage blocks");
            check(BlockSearch.matches("minecraft:oak_log", "Oak Log", Set.of(), "oak"), "Name and ID search retained");
            System.out.println("PASS: " + checks + " config assertions (defaults, precedence, migration, persistence, invalid input, disk rollback)");
        } finally {
            try (var paths = Files.walk(root)) { for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(p); }
        }
    }
}
