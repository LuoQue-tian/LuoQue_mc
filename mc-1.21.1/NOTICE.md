# Attribution and local changes

Twice the Yield（事半功倍）is an unofficial derivative of **xCraft**, by **Pol Vallverdu**.

Upstream repository: https://github.com/polvallverdu/xcraft  
Upstream version: 2.2.0  
Upstream commit: c66237967da7dbea9a3375d83b7bfda1e87b709c  
Upstream copyright notice: Copyright 2024 Pol  
License: Apache License, Version 2.0; see LICENSE and UPSTREAM-LICENSE.txt.

The block/mob/XP/furnace multiplier implementation, command infrastructure, stack splitting, and original icon derive from upstream. They are not claimed as newly authored original features of this project.

Initial 1.0 changes maintained for LuoQue's Minecraft workshop (historical baseline):

- Added a client-only F12 menu and configurable key binding.
- Added local-world owner validation without granting vanilla command permissions.
- Added localized Chinese/English menu resources, name/ID search, paging, configured-only filter, and native creative-tab category filters.
- Improved JSON save reporting and temporary-file replacement, with in-memory rule rollback on save failure.
- Reduced the build to Fabric / Minecraft 1.21.11, removed inactive multi-version branches and the optional MidnightLib configuration bridge.
- Retained the xcraft mod ID and instance-level config format for compatibility; this derivative replaces, rather than accompanies, upstream xCraft.

Local changes were developed with AI coding assistance. This project does not claim endorsement by the xCraft author, Fabric, Mojang, or Microsoft.


Development 1.1.0-alpha.1: added localized native mob/XP pages, standalone configuration migration and rule verification; removed furnace/command registration and special entity-spawn hooks. Block/mob/XP gameplay hooks continue to derive from xCraft.

Development 1.1.0-alpha.2: added explicit Fabric targets for Minecraft 1.21.1, 1.21.11 and 26.3, sharing native menu layout, translations and configuration rules. The new twice-the-yield.json schema imports supported legacy rules without modifying xcraft.json. Moved block multiplication from Block.getDrops to BlockStateBase.getDrops to cover Liteminer's connected-block loot path without multiplying vanilla drops twice. Added configuration boundary verification and opt-in gameplay regression fixtures; fixtures are never included in the player-facing JAR. These changes do not claim universal mod compatibility or measured performance improvements.

Development 1.1.0-alpha.3: added block-tag search and an all-ores shortcut, cross-page batch selection with count confirmation, atomic batch saving/reset, and conflict-aware one-step undo within the block-menu session. Stored rules remain individual source-block overrides. Cached immutable rule maps avoid reparsing all overrides for each drop. No universal compatibility or benchmark claim is made.

Release 1.1.0: promoted the tested three-target alpha.3 gameplay implementation to the stable channel; revised player-facing documentation and release packaging. No gameplay logic changes in this promotion.
