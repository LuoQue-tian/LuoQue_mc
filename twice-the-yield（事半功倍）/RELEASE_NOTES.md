# Twice the Yield（事半功倍）1.0.0

基于 [Pol Vallverdu 的 xCraft 2.2.0](https://github.com/polvallverdu/xcraft) 的汉化与少量优化版，遵循 Apache-2.0。掉落核心来自上游；本项目增加中文 F12 菜单、原版类型筛选、搜索及本地免作弊配置，不宣称独立原创掉落引擎。

## 下载

正常游玩下载 `twice-the-yield-1.0.0+mc1.21.11-fabric.jar`。`-sources.jar` 是源码包，不是安装包。

## 支持版本与启动器

- Minecraft **Java 1.21.11**，Fabric Loader **0.18.4**，游戏 Java **21**。
- 测试环境为 **PCL 正式版 2.12.2** 创建的 Fabric 单人实例；不依赖 PCL 私有接口，其他启动器未逐一实测。
- 不支持 Forge / NeoForge，不保证 1.21.1、1.21.2 或后续版本。
- 不要求额外安装 Mod Menu、MidnightLib、Cloth Config；测试实例原有 Fabric API 0.141.7+1.21.11。

## 主要功能

- 单人不开作弊，F12 打开菜单，按键可修改。
- 全部、建筑、彩色、自然、功能、红石分类，可叠加名称/ID 搜索与已配置筛选。
- 选择来源方块，设置 1～64 倍，保存或恢复 1 倍；中文和英文菜单资源。
- 保留上游时运叠乘和精准采集矿石保护；保存更可靠。

配置仍在实例级 `config/xcraft.json` 中，同一实例各存档共用。当前按来源方块配置，不是最终掉落物。

**mod ID 仍是 `xcraft`，请替换原版，不能和原版 xCraft 同时安装。** 本项目不包含 Minecraft 本体、私人存档或测试辅助包。
