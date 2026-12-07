# Observed PCL 2.12.2 UI paths

Observed on Windows in December 2026. These are navigation landmarks, not coordinates. Other PCL versions and window scaling can differ.

## Launch and switch

Top “启动” returns to the launch page. Bottom-left “版本选择” opens folders/instances: verify the game root on the left, then choose the exact target on the right. The home launch button shows the selected instance underneath its label; check it again before launching. The game often opens as a small window; activate it before double-clicking its title bar to maximize.

“已启动游戏 / 等待游戏窗口出现” may still precede atlas/shader/JEI initialization. A multi-mod instance can need tens of seconds. Avoid repeated launch clicks. Enter 单人游戏, select the disposable world and pause promptly; a character can die while the agent reads logs.

Save/exit the world, wait for the title screen, then exit Minecraft before replacing JARs or restoring backups. A menu-open screenshot alone does not establish that file locks are released.

An observed “100次启动!” support popup can interrupt launching. Read the current choices and dismiss with the explicit decline option (observed “但我拒绝”) when sponsorship is outside the task. Do not initiate payment. Reobserve the launch state afterward.

## Instance settings

Home bottom-left “版本设置” opens a page whose title includes the instance name. Left navigation: 概览 / 设置 / Mod 管理 / 导出.

- 概览 offers instance/world/mod/screenshot-folder shortcuts; also rename, repair, export launch script and delete. Routine test work does not need deletion or export of launch scripts, which may expose authentication arguments.
- 设置 is explicitly per-instance. It shows 版本隔离, Java selection and a blue actual-runtime hint; memory has global/automatic/custom choices. Prefer an instance override when necessary instead of changing global settings. Observed 1.21.1 and 1.21.11 use Java21; 26.3 uses Java25. Check metadata for future targets.
- Mod 管理 offers search, 打开文件夹, 从文件安装 and 下载新 Mod; list entries sometimes show a filename instead of parsed display metadata. Confirm successful loading using Fabric logs and the JAR descriptor, not just this list.
- 导出 was seen as an entry point; its full export workflow has not been validated here. Inspect exclusions before using it.

In Minecraft, a native menu may need a maximized window and lower GUI scale (observed scale2 works for this project). Change this inside the game video settings, not in OS display settings. 26.3 video controls differ from 1.21.

## Download a new test instance

Top 下载 → left 原版游戏. The right side has latest versions plus expandable 正式版 / 预览版 / 远古版 / 愚人节版. Choose the exact release, not the newest preview by accident.

Selecting a game version opens a composition page with an editable instance name, Forge / NeoForge / Fabric / OptiFine sections, and 开始下载 at the bottom. Expand Fabric for Loader choices. Give the new instance a distinct test name and verify the destination does not overwrite another instance. Loader presence in a list is not proof of compatibility. This record verifies navigation through the Loader list only; a fresh install's completion must be tested in the actual task.

The download sidebar also exposes Mod, 整合包, 数据包, 资源包 and 光影包. Do not install unneeded components just to explore. For a mod dependency, match exact game/loader versions and record its source/version.

## Focus and failure recovery

Window IDs change at every launch. Re-select from current window inventory; do not reconstruct guessed handles. If a point is over PCL instead of Minecraft, activate Minecraft and reobserve before retrying. If a captured image is actually Codex or another unrelated app, do not type into it.

Text entry into a game numeric field: click, observe focus, Ctrl+A, then type and verify. Double-click did not reliably select numbers in previous tests.

A native lwjgl.dll /0xc0000005 crash has occurred in prior local tests; its root cause was not proven. Separate it from a Java/Mixin stacktrace. A subsequent successful launch is evidence of that run, not proof of a permanent fix.
