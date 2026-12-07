# 事半功倍 · Minecraft 1.21.11模块

[安装、使用与下载](../README.md#安装与升级) · [兼容记录](../docs/COMPATIBILITY.zh-CN.md) · [来源与修改说明](NOTICE.md)

本模块与 `../mc-1.21.1`、`../mc-26.3` 共同组成事半功倍，菜单和配置共享 `../shared`。当前正式版1.1.0；本目标游戏Java21、Fabric Loader最低声明0.18.4（实测同版本）。

根目录运行 `./gradlew :twice-the-yield:build`；JDK25运行Gradle，JDK21编译本目标。输出在 `build/libs/`。测试夹具只在显式启用时构建，不进入玩家安装包。

基于Pol Vallverdu的[xCraft](https://github.com/polvallverdu/xcraft)，遵循[Apache-2.0](LICENSE)，保留[上游版权](UPSTREAM-LICENSE.txt)。
