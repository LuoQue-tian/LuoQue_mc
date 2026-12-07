---
name: pcl-mod-testing
description: Use PCL on Windows to prepare isolated Minecraft test instances, launch Fabric mod tests, diagnose startup results, and retain compatibility evidence. Applies to mod development using PCL, including selecting exact game and Loader versions.
---

# PCL mod testing

Produce a tested JAR and an exact environment/result record. Inspect the repository plan first: preserve any stage gates and the user's current testing permissions. This skill does not authorize writing to formal game instances or publishing releases.

## Select the actual instance

Discover the user's launcher location and allowed game roots from task context. Confirm the current PCL game folder before choosing a version. Similar names such as 1.21.2 and 1.21.11 are not interchangeable. Use `scripts/inspect_instance.py INSTANCE --output MANIFEST.json` for a read-only version/mod manifest. It intentionally omits launch arguments and account data; unresolved Minecraft versions must be investigated, never guessed from folder names.

Before mutations, record current mod hashes and config; back up the disposable world while the game is closed. Match Minecraft, Fabric Loader, Java and required dependencies separately. Existing `test` naming is a useful convention, not permission for a new task. Keep user settings unless a particular test requires a temporary change, then restore them.

## Operate PCL and Minecraft

Use the available Windows computer-use capability and its current skill/API instructions. Read [references/ui-paths.md](references/ui-paths.md) for observed PCL 2.12.2 navigation, isolated settings, downloading, and focus recovery. Use current returned windows/screenshots rather than saved coordinates; activate and reobserve when PCL obscures a game window. Do not interact with an authentication dialog on the user's behalf.

Launching through PCL is complete only when the actual game reaches the intended world; “waiting for game window” is still startup. When the game is loading, use newly appended game log records to distinguish progress from a failure. Pause the world before inspecting logs for an extended time. Do not output full launcher commands or account caches.

If a startup fails, preserve the failure evidence and classify Java/Mixin vs native renderer/driver errors. One retry can distinguish a transient issue; if the same failure recurs, investigate or stop with the exact blocker rather than looping or declaring a fix from a later successful launch.

## Verify and hand off

A successful build, successful startup, and successful gameplay are separate checks. Prefer observable interactions and actual drop/XP results; if using an opt-in helper, disclose which native paths it calls and do not call a direct loot-method fixture a complete boss fight. Test the distributed main JAR, not only a development run. Scope third-party conclusions to exact tested versions and exercised features.

Remove temporary project helper JARs before handoff, verify installed main hashes match the candidate, preserve user configuration, and verify protected original files remain unchanged. Package no private worlds, account caches, third-party JAR copies or sensitive logs. Keep detailed evidence locally and put a concise compatibility matrix/limitations in the project. Update the stage plan and stop at the user's next review gate.
