# Minecraft 26.3 开发目标

预发布版 1.1.0-alpha.3，Fabric Loader >=0.20.1，Java 25。当前实测 PCL 正式版 2.12.2、Loader 0.20.1；测试实例保留 Fabric API 0.169.0+26.3，主包未将其声明为强制依赖。

使用 Loom 无混淆构建，共用 `shared/` 配置、三分页菜单和语言资源；此目录仅承担游戏版本接口适配。F12 打开菜单，单人无需开启作弊。

构建：在仓库根目录运行 `gradlew.bat :mc-26.3:build`。产物位于 `build/libs/`，安装不带 `sources` 或 `integration-test` 的主 JAR。不要与原版 xCraft 同时安装。来源、许可与修改说明见本目录 NOTICE.md 和根目录文档。

本地回归见[阶段5A报告](../docs/STAGE_5A_REVIEW.zh-CN.md)；阶段5A已核验，[1.1.0-alpha.3](https://github.com/LuoQue-tian/LuoQue_mc/releases/tag/twice-the-yield-v1.1.0-alpha.3)已发布且GitHub构建通过。玩家操作见[安装教程](../docs/INSTALLATION.zh-CN.md)。
