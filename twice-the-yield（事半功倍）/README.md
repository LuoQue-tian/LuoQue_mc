# Twice the Yield（事半功倍）

面向Minecraft Java单人的中文收益倍率菜单。**不开作弊、不输入指令，按F12设置方块掉落、生物掉落和经验倍率**；方块支持分类、名称/ID/#标签搜索、跨页全选、批量设置和撤销。

基于[Pol Vallverdu的xCraft 2.2.0](https://github.com/polvallverdu/xcraft)。掉落引擎来自上游，本项目贡献包括汉化、原生菜单整合、规则保存、批量交互、多版本适配及测试；不是xCraft官方发行版。

当前预发布**[1.1.0-alpha.3](https://github.com/LuoQue-tian/LuoQue_mc/releases/tag/twice-the-yield-v1.1.0-alpha.3)**已发布，三目标本机回归及GitHub构建通过。已发布1.0.0的功能和配置格式不同，旧版说明见[RELEASE_NOTES.md](RELEASE_NOTES.md)。

## 版本与安装

| Minecraft（精确匹配） | 游戏Java | 实测Loader／声明最低版本 | 安装文件 |
| --- | --- | --- | --- |
| 1.21.1 | 21 | 0.20.1／>=0.20.1 | `twice-the-yield-1.1.0-alpha.3+mc1.21.1-fabric.jar` |
| 1.21.11 | 21 | 0.18.4／>=0.18.4 | `twice-the-yield-1.1.0-alpha.3+mc1.21.11-fabric.jar` |
| 26.3 | 25 | 0.20.1／>=0.20.1 | `twice-the-yield-1.1.0-alpha.3+mc26.3-fabric.jar` |

每个游戏版本使用独立JAR，不支持Forge/NeoForge。最低版本声明不是对所有更新Loader的实测保证。测试启动器为PCL正式版2.12.2；不依赖其私有接口，其他启动器未逐一验证。无需Mod Menu、MidnightLib或Cloth Config。Fabric API未列为强制依赖，但三个实测实例均装有API，不能称为无API已实测。

从[Releases](https://github.com/LuoQue-tian/LuoQue_mc/releases)选择对应版本主JAR，放入该实例`mods`；`-sources.jar`仅供阅读源码。**mod ID仍为`xcraft`，请替换旧包，不能与上游或本项目其他版本共装。** 完整步骤见[安装教程](../docs/INSTALLATION.zh-CN.md)。

## 菜单

- **方块掉落**：选择来源方块，设置1～64倍；默认不覆盖。石英要选择下界石英矿石，不能给最终石英物品设置通用规则。时运先改变原版掉落，再乘倍率；精准采集矿石保留上游保护。
- **标签与批量**：输入`#logs`或`#minecraft:logs`搜索实际方块标签；“全部矿石”使用内置`#ores`筛选。全选覆盖当前筛选的全部分页，翻页保留选择，改变筛选清空选择；首次点击批量保存/恢复默认显示数量，第二次才执行。
- **撤销**：当前方块菜单会话内可撤销上一次批量操作。关闭菜单去挖矿或切换顶部功能页后失效；相关规则已被再次修改时拒绝覆盖。
- **生物掉落**：全局、敌对/其他分类、单个原版生物。优先级为单项 > 分类 > 全局；分类0表示继承。全局和单项范围1～64。
- **经验**：经验球拾取时按1～64倍应用，先参与经验修补，剩余给予玩家。经验球外观不作为倍率证据。

“全部矿石”包含原版`_ore`来源、远古残骸和匹配通用矿石标签；不虚构`minecraft:ores`标签。批量仍保存为逐方块规则，新加入方块不会自动继承。方块选择范围是有物品形态的原版方块。

F12可在原版按键绑定中修改；菜单空间不足时最大化窗口或降低GUI缩放。默认收益倍率均为1，**本版不包含熔炉加速和指令系统**。

## 配置与兼容边界

设置保存在实例级`config/twice-the-yield.json`，同一实例各存档共享。首次无新配置时从旧`xcraft.json`导入支持的合法规则，旧文件不修改；旧熔炉等已移除功能不会迁移。修改前可备份配置。格式损坏会禁用编辑并保留文件，见[排错教程](../docs/INSTALLATION.zh-CN.md#常见问题)。

菜单仅面向本地单人宿主；未实现远程服务器配置同步。第三方实测范围、特殊掉落边界、既有原生启动异常记录见[兼容矩阵](../docs/COMPATIBILITY.zh-CN.md)。没有性能基准，不宣称零冲突或具体提速。

## 开发与来源

本目录负责1.21.11接口；`../mc-1.21.1`、`../mc-26.3`负责其他目标，共用`../shared`的菜单、语言和配置。根目录运行`./gradlew :twice-the-yield:build`，输出`build/libs/`；JDK25运行Gradle，JDK21编译本目标。

- 原作者：**Pol Vallverdu**；上游版本2.2.0，固定提交`c66237967da7dbea9a3375d83b7bfda1e87b709c`。
- [Apache-2.0 LICENSE](LICENSE)、[原始版权许可](UPSTREAM-LICENSE.txt)、[修改说明与AI辅助披露](NOTICE.md)。
- 保留上游名称和图标来源；不表示原作者、Fabric、Mojang或Microsoft背书。
