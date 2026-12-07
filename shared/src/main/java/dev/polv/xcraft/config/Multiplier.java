package dev.polv.xcraft.config;

/** Zero for a category means inherit the global mob multiplier. */
public enum Multiplier {
    MOBS("mobs", "entityDropMultiplier", 1),
    HOSTILE("hostile", "hostileMobDropMultiplier", 0),
    PASSIVE("passive", "passiveMobDropMultiplier", 0),
    XP("xp", "xpMultiplier", 1);
    public final String commandName, key;
    public final int min;
    Multiplier(String name, String key, int min) { this.commandName = name; this.key = key; this.min = min; }
}
