# 阶段六：发布与宣传资料审阅

日期：2026-12-07。阶段5及5A已获用户授权通过，候选保持 **1.1.0-alpha.3**。**用户授权上传后，三版本预发布已完成并核验。** 过程与最终远端证据见下文。

## 本轮交付

| 内容 | 审阅入口 |
| --- | --- |
| 三版本定位、来源与功能边界 | [根README](../README.md)、[项目README](../twice-the-yield（事半功倍）/README.md) |
| Java/Loader、准确选包、菜单、迁移/回退、排错 | [安装教程](INSTALLATION.zh-CN.md) |
| GitHub Release正文 | [1.1.0-alpha.3更新说明](releases/1.1.0-alpha.3.zh-CN.md) |
| 实机截图、介绍文案、60秒录制分镜 | [宣传资料](PROMOTION.zh-CN.md)；视频未录制 |
| 精确兼容范围与限制 | [兼容矩阵](COMPATIBILITY.zh-CN.md) |
| 问题反馈入口 | [.github/ISSUE_TEMPLATE/bug_report.yml](../.github/ISSUE_TEMPLATE/bug_report.yml) |
| 六JAR打包校验 | [package_release.py](../scripts/package_release.py) |
| 三目标CI及手动预发布草稿 | [build.yml](../.github/workflows/build.yml)、[release-draft.yml](../.github/workflows/release-draft.yml) |

来源统一注明Pol Vallverdu的xCraft 2.2.0、固定提交、Apache-2.0及本地修改。既有1.0.0更新说明作为历史保留，不把旧包标成三版本通用。新文档纠正配置路径、指令/熔炉范围及旧测试断言数量。

## 核验结果

- 六个本地附件由阶段5A原实测包复制，主包哈希不变；打包脚本检查精确Minecraft/Loader/Java描述、许可和测试/私人文件排除，生成SHA256SUMS。
- 本阶段不改玩法代码，不为文档更新重复三目标玩法测试；此前70项配置/搜索、38项批量检查及玩法回归仍见阶段5A报告。
- 69条双语资源、YAML语法、工作流关键结构与本地文档链接检查通过；源码待上传清单排除构建缓存、日志、存档、私人配置与第三方JAR。Python缓存加入gitignore。
- 使用1.21.1无辅助包的实际主JAR，通过PCL启动世界并按F12，手工展示矿石19项全选、4倍待确认、生物及经验页，保存3张原始配图。未执行批量二次确认，原配置保持一致；退出后还原本阶段前测试世界。
- GitHub连接器读取成功：仓库为公开，main仍为`0f4e354db41d5d721428d299d630fcc857c8befb`，现有发布仅1.0.0。仓库元数据显示push权限；本阶段未做写入，不能仅凭此宣称旧403已验证解决。
- 新工作流移除写死1.0.0的自动发布任务。普通push只构建；手动workflow_dispatch才创建新标签的draft prerelease，已有Release则拒绝覆写。工作流已本地检查，GitHub托管运行尚未执行。

## 最后发布步骤

1. 用户审阅本页链接的Release正文、安装说明与截图，确认后上传本轮源码；现有1.0.0不改动，不自动对外发帖。
2. 优先使用GitHub连接器同步。先重新读取main，比较预期基线，再提交，避免覆盖用户后续修改；如再次403，记录具体失败，不反复盲写或要求用户提供令牌。
3. 检查远端CI结果，创建独立 `twice-the-yield-v1.1.0-alpha.3` 预发布，附三个主JAR、三个源码JAR、SHA256SUMS与发布说明。普通玩家不下载integration辅助包。
4. 当前本地待发布文件在工作区外层 `release-assets/stage-6/`；如果通过GitHub草稿工作流重建，会生成相同版本源码的新构建。必须以那次附件自己的SHA256SUMS为准，不能把本地实测二进制哈希套给CI产物；保留二者来源记录。
5. 实际发布后再把README中的“发布审阅中”改为已发布并链接新Release，回读附件清单，更新本报告与计划书。当前不得把未执行的远端CI或上传写为完成。

## 请核验

核对：名称与署名、三版本范围、预发布编号、菜单截图、介绍文字及已知限制。通过后按上面步骤上传源码和发布预发布版。此审阅要求来自[项目计划书阶段6](TWICE_THE_YIELD_PROJECT_PLAN.zh-CN.md#5-分阶段实施及验收)“用户审阅资料后发布”，不是额外技能审批。

## 用户授权发布（2026-12-07）

发布准备核验后，用户明确要求上传三版本。连接器create_blob写入成功，旧403本次未复现；因连接器无Release写入/二进制附件接口，使用仓库Actions发布。新增显式release-request.json；只有本次push更改此文件且三目标构建通过才创建对应预发布，普通源码push不会自动改版发布。发布附件由CI从同一提交重建，附独立校验值。旧1.0.0保持不变。

## 发布完成证据

- [Release](https://github.com/LuoQue-tian/LuoQue_mc/releases/tag/twice-the-yield-v1.1.0-alpha.3)：公开预发布，三个主JAR、三个源码JAR、SHA256SUMS和发布说明共8个附件。
- [GitHub Actions](https://github.com/LuoQue-tian/LuoQue_mc/actions/runs/47816567588)：build及release均success；每目标70项配置断言通过，69条双语资源检查通过，构建1分19秒。
- 玩法及构建来源提交：`bc45c7f3c390273be84f37f7228e6223dc46a6cd`；发布后文档同步为后续独立提交，不修改已发布JAR。
- 8个公开附件实际下载并核对GitHub SHA256，清单内6个JAR再次校验通过；六个JAR逐字节与阶段5A本地实测包完全一致。CI重建此次恰好可复现，不外推所有后续构建。
- 旧1.0.0的附件ID、大小和SHA256保持不变。源码123个文件在上传时逐一核对远端blob与本地一致。
- 当前发布说明通过独立文档同步任务更新正文及说明MD附件，不改动三个主JAR、源码JAR或校验清单；普通文档更新不触发新版JAR发布。
- 本地发布证据在工作区外层development-archive/github-publication，实际下载附件在release-assets/stage-6-github；不上传私人日志或世界。
