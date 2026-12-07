# Luoque's Minecraft Workshop

Luoque 的 Minecraft DIY 模组集合，收录汉化、修改和自用小工具，逐项说明来源、许可证、安装方法和实测版本。

| 项目 | 功能 | 游戏与加载器 | 来源 |
| --- | --- | --- | --- |
| [Twice the Yield（事半功倍）](twice-the-yield（事半功倍）/) | 单人免作弊F12中文菜单：方块掉落、生物掉落、经验倍率；标签搜索与批量设置 | Java 1.21.1 / 1.21.11 / 26.3，分别提供Fabric JAR | 基于[xCraft](https://github.com/polvallverdu/xcraft)汉化、菜单整合与适配 |

当前预发布：**[1.1.0-alpha.3](https://github.com/LuoQue-tian/LuoQue_mc/releases/tag/twice-the-yield-v1.1.0-alpha.3)**，分别支持Minecraft Java 1.21.1、1.21.11和26.3。GitHub构建与发布通过，三个主JAR和三个源码JAR均与本地实测包SHA256一致。旧1.0.0仅支持1.21.11，继续保留。

- 玩家：[安装与菜单教程](docs/INSTALLATION.zh-CN.md)、[兼容记录](docs/COMPATIBILITY.zh-CN.md)、[反馈问题](https://github.com/LuoQue-tian/LuoQue_mc/issues/new/choose)。
- 发布：[1.1.0-alpha.3更新说明](docs/releases/1.1.0-alpha.3.zh-CN.md)、[演示与介绍文案](docs/PROMOTION.zh-CN.md)。
- 开发：[项目计划](docs/TWICE_THE_YIELD_PROJECT_PLAN.zh-CN.md)、[共享源码](shared/)、[PCL测试skill](skills/pcl-mod-testing/)。

## 来源与范围

项目保留上游署名和许可；事半功倍掉落核心来自Pol Vallverdu的xCraft，新增贡献见项目[NOTICE](twice-the-yield（事半功倍）/NOTICE.md)。不承诺全部Minecraft版本、所有启动器或所有模组兼容。

本仓库目前是模组集合。以后可以另行整理选定模组、配置和资源作为整合包；发布时仍需逐项确认分发许可，不包含Minecraft本体、账户信息或私人存档。

## 构建

使用JDK25运行Gradle，同时安装JDK21作为两个1.21.x目标的编译工具链。在仓库根目录运行（Windows使用`gradlew.bat`）：

```sh
./gradlew :twice-the-yield:build :mc-1.21.1:build :mc-26.3:build
python scripts/check_resources.py
python scripts/package_release.py --output release-assets
```

无需全局Gradle。每个目标的`check`包含70项配置/搜索断言；游戏测试夹具仅显式启用，不进入玩家安装包。CI构建不能代替实际游戏验收。
