<div align="center">

<img src="docs/images/brand.svg" alt="Luoque Minecraft Workshop · 事半功倍" width="100%">

# Luoque Minecraft Workshop

**Luoque 的 Minecraft DIY 模组工坊**

少些重复采集，多些建造时间。以清晰的中文交互，改善自己的单人生存体验。

[下载正式版](https://github.com/LuoQue-tian/LuoQue_mc/releases/latest) · [安装与升级](#安装与升级) · [功能介绍](#功能介绍) · [开发路线](#开发路线) · [问题反馈](https://github.com/LuoQue-tian/LuoQue_mc/issues/new/choose)

</div>

---

## 项目一览

| 项目 | 定位 | 当前版本 | 支持环境 |
| --- | --- | --- | --- |
| **事半功倍 · Twice the Yield** | F12中文菜单调整方块、生物掉落和经验倍率 | [1.1.0 正式版](https://github.com/LuoQue-tian/LuoQue_mc/releases/tag/twice-the-yield-v1.1.0) | Minecraft Java 1.21.1 / 1.21.11 / 26.3 · Fabric |

这个仓库将逐步收录独立的DIY模组。每个项目单独说明来源、许可证和兼容版本；目前主项目是**事半功倍**。

## 安装与升级

### 1. 下载与你的游戏版本匹配的 JAR

| Minecraft | 主安装包 | 游戏Java | 实测Fabric Loader |
| --- | --- | --- | --- |
| **1.21.1** | [下载 1.21.1 版](https://github.com/LuoQue-tian/LuoQue_mc/releases/download/twice-the-yield-v1.1.0/twice-the-yield-1.1.0%2Bmc1.21.1-fabric.jar) | Java 21 | 0.20.1 |
| **1.21.11** | [下载 1.21.11 版](https://github.com/LuoQue-tian/LuoQue_mc/releases/download/twice-the-yield-v1.1.0/twice-the-yield-1.1.0%2Bmc1.21.11-fabric.jar) | Java 21 | 0.18.4 |
| **26.3** | [下载 26.3 版](https://github.com/LuoQue-tian/LuoQue_mc/releases/download/twice-the-yield-v1.1.0/twice-the-yield-1.1.0%2Bmc26.3-fabric.jar) | Java 25 | 0.20.1 |

每个版本使用独立JAR，**1.21.1与1.21.11不能混用**。Fabric Loader必需，不支持Forge/NeoForge。无需Mod Menu、Cloth Config或MidnightLib；Fabric API未声明为本项目强制依赖，但三个测试环境均保留API，不要卸载其他模组所需的依赖。

### 2. 放入对应实例的 mods 文件夹

完全退出游戏。在PCL选择准确的实例，打开“版本设置 → Mod管理 → 打开文件夹”，放入下载的主JAR。

升级时把旧事半功倍或原版xCraft主JAR移到mods以外备份，**只保留一个主包**。本项目沿用mod ID `xcraft`，不能与上游或旧版共装。Release的“Source code”是开发者源码，不是安装包。

已在PCL正式版2.12.2创建的实例测试；不依赖PCL私有接口，其他启动器尚未逐一实测。

### 3. 进入世界，按 F12

进入**本地单人世界**后按F12打开菜单，无需开启作弊或输入指令。F12可在原版“选项 → 控制 → 按键绑定”中修改；笔记本可能需Fn+F12。

> **升级配置**：先备份实例的config文件夹。新版使用 `config/twice-the-yield.json`；首次没有该文件时，会导入旧 `xcraft.json` 中支持的合法规则，旧文件保持不变。已存在新版配置则沿用它。同一实例的不同存档共享设置；回退旧版时旧版仍读取旧xcraft.json，不会自动导入新设置。

## 功能介绍

| 菜单 | 可以设置什么 | 规则 |
| --- | --- | --- |
| **方块掉落** | 单个来源方块，或标签筛选后批量设置 | 1～64倍；未设置时使用原版数量 |
| **生物掉落** | 全局、敌对/其他分类、单个原版生物 | 单项 > 分类 > 全局；分类0表示继承 |
| **经验收益** | 经验球拾取倍率 | 1～64倍；先参与经验修补，再给予剩余经验 |

### 示例：挖一个石英矿，掉64个石英

F12 → 方块掉落 → 搜索“石英” → 选择“下界石英矿石” → 输入64 → 保存倍率。

关闭菜单，用合适工具挖矿。普通原版掉1个时获得64个；时运原本掉3个时会得到192个并正常拆分堆叠。倍率针对**来源方块**，不是给最终石英物品添加通用规则；精准采集矿石保留上游保护。

### 示例：一批矿石统一设为4倍

F12 → 方块掉落 → **全部矿石** → **全选结果** → 输入4 → 批量设置 → 再次确认。

- 搜索支持中文名称、注册ID和实际方块标签，如 `#logs`、`#minecraft:logs`。`#ores`是本项目的矿石快捷筛选，包含原版矿石及远古残骸，不代表原版存在 `minecraft:ores` 标签。
- 全选覆盖当前筛选的**所有分页**，翻页保留选择；改变搜索、分类或已配置筛选会清空选择。
- 批量设置和恢复默认都先显示数量，第二次点击才执行。它会覆盖所选方块已有值，未来新加入的方块不会自动继承。
- 保持当前方块菜单开启，可**撤销上次批量操作**；关闭菜单去挖矿或切换顶部功能页后，撤销记录失效。

<details>
<summary><strong>查看实际菜单截图</strong></summary>

以下为1.21.1测试实例的实际界面；三版本共享菜单逻辑。

![矿石批量设置与确认](docs/images/batch-ores.png)

![生物掉落菜单](docs/images/mob-menu.png)

![经验收益菜单](docs/images/xp-menu.png)

</details>

## 兼容范围与常见问题

默认收益倍率为1。本版**不包含熔炉加速或指令系统**，菜单面向本地单人宿主，未实现远程服务器同步。方块选择范围是有物品形态的原版方块，特殊头颅、装备或剪羊毛等来源未承诺覆盖。

- **F12没反应**：确认正在本地单人世界，检查按键冲突或Fn键。空间不足时最大化窗口或调低GUI缩放。
- **标签没有结果**：标签依赖当前版本和数据包；试用 `#logs` 或“全部矿石”。全选仅作用当前筛选结果。
- **保存失败**：检查整数范围与本地宿主身份；配置格式损坏时文件会保留并禁用编辑。退出游戏后先备份，再修复或移走损坏配置重建。
- **掉落多于输入值**：倍率乘在原版基础数量上，时运等机制会先影响基础数量。

1.21.11已与常用21个第三方JAR组合回归，其中Liteminer实测三块石英矿64倍得到192个石英；不能把共同加载视作所有第三方功能全部通过。[精确环境与已知限制](docs/COMPATIBILITY.zh-CN.md)。

遇到问题请通过[反馈模板](https://github.com/LuoQue-tian/LuoQue_mc/issues/new/choose)提供游戏/Loader/模组版本、复现步骤及预期与实际数量；日志先去掉账号、地址、令牌和私人聊天，不上传私人存档或完整启动命令。

## 开发路线

按实际游玩和社区反馈逐步推进，不把未完成事项写成已支持：

- [x] 三个Fabric目标版本：1.21.1、1.21.11、26.3。
- [x] 中文F12菜单、方块/生物/经验倍率。
- [x] 标签搜索、跨页全选、批量确认与撤销。
- [ ] 继续打磨菜单布局、搜索与批量操作体验。
- [ ] 按需求补充目标版本和第三方兼容验证。
- [ ] 逐步增加独立DIY模组，条件成熟后整理个性化整合包。

新功能可在[Issues](https://github.com/LuoQue-tian/LuoQue_mc/issues)提出；增加版本前需要相应测试，不承诺一个JAR覆盖所有版本。

## 来源与许可

**事半功倍基于 [Pol Vallverdu 的 xCraft 2.2.0](https://github.com/polvallverdu/xcraft)**，掉落核心来自上游。本项目的贡献为汉化、原生菜单整合、批量交互、多版本适配和相关修复；不是xCraft官方发行版，也不将上游核心宣传为独立原创。

遵循[Apache-2.0](twice-the-yield（事半功倍）/LICENSE)，保留[原始版权许可](twice-the-yield（事半功倍）/UPSTREAM-LICENSE.txt)与[修改说明](twice-the-yield（事半功倍）/NOTICE.md)。开发使用AI编码辅助。上游图标与名称来源按原许可保留，不表示原作者、Fabric、Mojang或Microsoft背书。

<details>
<summary><strong>从源码构建</strong></summary>

JDK25运行Gradle，另装JDK21作为两个1.21.x目标的编译工具链。Windows使用 `gradlew.bat`，其他环境使用 `./gradlew`：

```sh
./gradlew :twice-the-yield:build :mc-1.21.1:build :mc-26.3:build
python scripts/check_resources.py
python scripts/package_release.py --output release-assets
```

`shared/`为共享菜单、语言和配置，三个目标模块分别维护版本接口。每目标check包含70项配置/搜索断言；integration为显式启用的开发测试夹具，不包含在玩家主JAR中。

</details>
