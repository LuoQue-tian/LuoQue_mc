# Twice the Yield（事半功倍）— Minecraft 1.21.1

当前预发布[1.1.0-alpha.3](https://github.com/LuoQue-tian/LuoQue_mc/releases/tag/twice-the-yield-v1.1.0-alpha.3)已发布，阶段5A及GitHub构建核验通过。

- Minecraft Java 1.21.1；本包保守声明 Fabric Loader >=0.20.1，实际测试 0.20.1；更老 Loader 尚未回测。
- Java 21；Fabric API 不属于声明的强制依赖，但本轮实例保留 0.116.19+1.21.1。
- F12 中文菜单：方块、生物、经验；默认收益倍率为 1；熔炉加速和指令系统不包含在本版本。
- 方块、生物单项倍率 1～64；敌对/其他分类可设 0 继承全局。设置按游戏实例保存。
- 配置 `config/twice-the-yield.json`；首次可从原 `xcraft.json` 导入合法规则，旧文件保持不变。
- 与上游 xCraft 使用相同 mod ID，二者不能同时安装。请安装与 Minecraft 版本准确匹配的 JAR。
- 菜单空间不足时请最大化窗口或调低界面缩放，再点击“打开菜单”。

## 构建与检查

在仓库根目录运行：

```text
./gradlew :mc-1.21.1:build
python scripts/check_resources.py
```

Gradle 由 JDK 25 运行，编译目标与游戏运行使用 Java 21。`check` 包含 70 项配置/搜索断言。
测试辅助包显式启用：`./gradlew :mc-1.21.1:remapIntegrationJar -PlocalIntegration`；辅助包不应分发给普通玩家。

菜单、语言和通用规则来自 `shared/`，本目录仅维护需要游戏版本适配的部分。当前测试范围见[阶段5A报告](../docs/STAGE_5A_REVIEW.zh-CN.md)与[安装教程](../docs/INSTALLATION.zh-CN.md)。
基于 [xCraft](https://github.com/polvallverdu/xcraft)，遵守 Apache-2.0；保留 LICENSE、UPSTREAM-LICENSE.txt 和 NOTICE.md。
