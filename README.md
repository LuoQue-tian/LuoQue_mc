# Luoque's Minecraft Workshop

Luoque 的 Minecraft DIY 模组集合。这里逐步收录我游玩 Minecraft 时使用的汉化、修改和小工具，每个项目独立说明来源、许可证、支持版本和安装方法。

## 项目

| 项目 | 功能 | 游戏与加载器 | 来源 |
| --- | --- | --- | --- |
| [Twice the Yield（事半功倍）](twice-the-yield（事半功倍）/) | 不开作弊，通过 F12 中文分类菜单配置方块掉落倍率 | Java 1.21.11 / Fabric | 基于 [xCraft](https://github.com/polvallverdu/xcraft) 汉化和优化 |

可安装 JAR 放在 [Releases](https://github.com/LuoQue-tian/LuoQue_mc/releases)，不把构建缓存或游戏文件放进源码仓库。

## 约定

- 修改别人的项目时保留原作者署名，明确区分上游功能和本地改动。
- 各项目分别遵循自己的许可证，详见项目目录；这个集合不改变上游许可。
- 支持版本以各项目 README 和 Release 为准，不把未测试的后续游戏版本写成兼容。
- 本仓库目前是模组集合，尚不是整合包。以后可将选定模组、配置和资源整理成独立整合包；不包含 Minecraft 本体、账户信息或私人存档。

## 构建

使用 JDK 25 运行 Gradle，安装 JDK 21 作为 Minecraft 1.21.11 的编译工具链。Windows 用 `gradlew.bat`，Linux/macOS 用 `./gradlew`：

```text
./gradlew :twice-the-yield:build
```

更具体的环境与测试方法见各项目说明。无需安装全局 Gradle。
