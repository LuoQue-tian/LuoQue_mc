# 事半功倍 · Minecraft 1.21.1模块

[安装、使用与下载](../README.md#安装与升级) · [兼容记录](../docs/COMPATIBILITY.zh-CN.md) · [来源与修改说明](NOTICE.md)

当前正式版1.1.0；游戏Java21，Fabric Loader最低声明0.20.1（实测同版本）。共用 `../shared` 的菜单、语言与配置，仅在本目录维护版本接口。

仓库根目录运行 `./gradlew :mc-1.21.1:build`，JDK25运行Gradle，JDK21编译本目标，输出在 `build/libs/`。测试辅助包不属于正常安装包。

基于Pol Vallverdu的[xCraft](https://github.com/polvallverdu/xcraft)，保留[Apache-2.0许可](LICENSE)与[原始版权](UPSTREAM-LICENSE.txt)。
