# Shared code and resources

- `src/main/java`: pure configuration and priority rules, without Minecraft imports.
- `minecraft/src/main/java`: common menus, entrypoint, multiplier utility and client mixins for all three targets.
- `minecraft/src/main/resources`: bilingual messages, icon and the common mixin declaration.

The `twice-the-yield` (1.21.11) and `mc-1.21.1` / `mc-26.3` targets compile these sources into their individual JARs.
Players install a single JAR matching their exact Minecraft version. No additional shared mod is needed.
Registry lookups are isolated in each target's GameBridge; native key registration, owner checks and changed
loot methods remain version-specific. The legacy MenuScreen bridges GuiGraphics; mc-26.3 provides the GuiGraphicsExtractor backend and the new GUI lifecycle.

Configuration uses schemaVersion 1 in `config/twice-the-yield.json`; valid block/mob/category/XP rules are
imported once from `xcraft.json` when the new file is absent. Furnace and global ore values are omitted.
The original configuration is preserved. Apache-2.0 and upstream attribution remain in each target.
