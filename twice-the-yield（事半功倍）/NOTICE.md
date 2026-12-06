# Attribution and local changes

Twice the Yield（事半功倍）is an unofficial derivative of **xCraft**, by **Pol Vallverdu**.

Upstream repository: https://github.com/polvallverdu/xcraft  
Upstream version: 2.2.0  
Upstream commit: c66237967da7dbea9a3375d83b7bfda1e87b709c  
Upstream copyright notice: Copyright 2024 Pol  
License: Apache License, Version 2.0; see LICENSE and UPSTREAM-LICENSE.txt.

The block/mob/XP/furnace multiplier implementation, command infrastructure, stack splitting, and original icon derive from upstream. They are not claimed as newly authored original features of this project.

Local changes maintained for LuoQue's Minecraft workshop:

- Added a client-only F12 menu and configurable key binding.
- Added local-world owner validation without granting vanilla command permissions.
- Added localized Chinese/English menu resources, name/ID search, paging, configured-only filter, and native creative-tab category filters.
- Improved JSON save reporting and temporary-file replacement, with in-memory rule rollback on save failure.
- Reduced the build to Fabric / Minecraft 1.21.11, removed inactive multi-version branches and the optional MidnightLib configuration bridge.
- Retained the xcraft mod ID and instance-level config format for compatibility; this derivative replaces, rather than accompanies, upstream xCraft.

Local changes were developed with AI coding assistance. This project does not claim endorsement by the xCraft author, Fabric, Mojang, or Microsoft.
