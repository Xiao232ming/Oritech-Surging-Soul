# Oritech Surging Soul

Oritech 附属模组，当前已添加灵魂容器与灵魂管道的 26.1.2 首版实现；不依赖 Oritech Addons One。

## 支持矩阵

| Git 分支 | Minecraft | 加载器 | Java 编译目标 | Oritech 开发依赖 |
| --- | --- | --- | --- | --- |
| 26.1.2（默认） | 26.1.2 | NeoForge 26.1.2.109 | 25 | 2.0.0-exp13（Modrinth z6rSM3hY） |
| 1.21.1 | 1.21.1 | NeoForge 21.1.200 / Fabric Loader 0.17.3 | 21 | 1.2.12 |

版本和构建环境取自本地 Oritech-Addons-One 对应分支，保持其 Gradle 9.2.1、
ModDevGradle 2.0.146 及 1.21.1 Fabric Loom 环境。Oritech 上游源码在 ../Oritech。
保留模板依赖以方便后续开发，但没有复制原附属的方块、资源、Mixin 或访问转换器。

## 开发

使用 IntelliJ IDEA 导入当前分支的 Gradle 工程。本机默认 Java 8，构建前请使用：

```sh
export JAVA_HOME=/usr/lib/jvm/msopenjdk-25-amd64
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew build
```

1.21.1 的 Java 21 编译 toolchain 由 Gradle 自动查找/下载，需要网络。
新功能先在 26.1.2 开发，再移植到 1.21.1，并分别验证两个加载器。

- 26.1.2：`./gradlew runClient` / `./gradlew runServer`；产物 `build/libs/`。
- 1.21.1：`./gradlew :neoforge:runClient` / `./gradlew :fabric:runClient`；
  产物 `neoforge/build/libs/` 和 `fabric/build/libs/`。
- 安装时选择对应加载器的普通 jar，不要安装 sources jar 或 common jar。
- 测试实例与本地提交/构建规则见本地 AGENTS.md（不进入 Git）。
- 尚未设置远程仓库，不自动推送。

## 当前内容（26.1.2）

- **灵魂容器**：保存整数灵魂值，容量默认 1000，可在 common config 修改；支持比较器和简单灵魂条界面。
- **大型灵魂容器**：Oritech 多方块机器版本，结构为 2×2×2（1 个控制器 + 7 个机器核心）；默认容量 4000，支持灵魂管道和相同的容量条界面。
- **灵魂管道**：复用 Oritech 的通用管网、连接状态、抽取面和管道增幅器机制；使用独立 `soul_pipe_data` 管网数据。
- 灵魂管道可以从灵魂容器以及 Oritech **奥术触媒**抽取灵魂，目标端按灵魂存储能力注入。
- 当前资源沿用 Oritech 流体管道模型作为占位外观；灵魂容器复用奥术触媒纹理作为首版占位。

当前实现已通过本地离线 `./gradlew build`，但尚未安装到测试实例，也尚未移植到 `1.21.1`。

## 许可证和来源

沿用 MIT 许可证。构建模板来自 Oritech Addons One（Xiao232ming）和 NeoForged MDK，
原许可分别保留在 LICENSE 与 TEMPLATE_LICENSE.txt。
