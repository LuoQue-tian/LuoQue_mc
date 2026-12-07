# 多版本测试：1.1.0-alpha.3

构建与配置断言、真正启动游戏、玩法结果是三种独立证据。当前三目标回归见[阶段5A报告](../docs/STAGE_5A_REVIEW.zh-CN.md)与[兼容矩阵](../docs/COMPATIBILITY.zh-CN.md)。普通玩家只安装主JAR。

## 常规检查

在仓库根目录运行（Windows使用gradlew.bat）：

```sh
./gradlew :twice-the-yield:build :mc-1.21.1:build :mc-26.3:build
python scripts/check_resources.py
python scripts/package_release.py --output release-assets
```

每个目标check执行70项配置/搜索断言，包括范围、迁移、批量原子性、保存失败回滚和撤销冲突；双语资源检查覆盖69条消息。打包脚本检查精确版本、依赖、许可文件，排除测试夹具、私有配置和存档；拒绝覆盖非空输出目录。

## 可选游戏夹具

```sh
./gradlew :twice-the-yield:remapIntegrationJar :mc-1.21.1:remapIntegrationJar :mc-26.3:integrationJar -PlocalIntegration
```

生成每目标独立的 `twice-the-yield-integration-test-1.1.0-alpha.3.jar`。仅配合对应目标主JAR装入已授权的test实例，不分发到Release。游戏完全退出后备份世界及配置，再通过PCL启动，进入一次性生存测试世界。

夹具临时改动方块、实体、装备、经验和配置；finally恢复配置及部分玩家状态，不代表完整恢复世界，因此结束后退出游戏并从备份恢复测试世界。不得安装到正式游玩实例。

检查原版方块破坏、时运、精准采集、合法堆叠、修补和XP拾取、普通生物优先级与凋灵专用死亡掉落。凋灵路径直接调用原版方法，不是完整Boss战。仅1.21.11安装了对应Liteminer时检查真实三块连锁x64=192。

批量夹具在核心回归后调用真实原生按钮处理程序，38项检查包括标签、跨页选择、取消/重选保留输入、确认、真实x4破坏、配置重载、默认恢复和撤销。它会打开菜单暂停，不把全部检查描述为手工鼠标操作。

日志应包含 `STAGE5 ALL GAMEPLAY CHECKS PASSED`、奖励两组PASS及 `BATCH_INTEGRATION ALL CHECKS PASSED checks=38 ores=19`。存在失败或未完成时不得标记通过。退出游戏、移除辅助JAR、还原备份，核对主JAR与交付哈希一致。

## 手工交互与第三方

按[安装教程](../docs/INSTALLATION.zh-CN.md)检查中文显示、按键、分页、输入与确认。当前已实测范围仅[兼容矩阵](../docs/COMPATIBILITY.zh-CN.md)所列精确环境；第三方能加载不等于所有功能通过。PCL操作见[本地skill](../skills/pcl-mod-testing/SKILL.md)，历史授权不扩展到未来其他实例。
