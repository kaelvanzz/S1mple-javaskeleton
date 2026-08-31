# Bedrock Skeleton

让 Java 版的骷髅、流浪者、沼骸和其他弓箭生物使用更接近基岩版的射击逻辑。

当前主项目以 Java 21 + Minecraft 1.21.11 为 NeoForge 构建基线。Bukkit/Paper 插件按 1.20 API 编译，目标是让同一个 JAR 覆盖 Minecraft 1.20.5 到 1.21.11；NeoForge 必须按 Minecraft 版本分别构建。

## 模块

- `common`: 配置和预判、重力补偿、散布计算
- `bukkit`: Paper/Spigot/Bukkit 插件，通过 `ProjectileLaunchEvent` 修正已生成箭矢
- `fabric`: Fabric 1.21.11 模组，通过 Mixin 修正骷髅射击散布
- `neoforge`: NeoForge 1.21.11 服务端 Mixin，覆盖原版骷髅射击入口

旧的 Fabric、Forge、Quilt、Leaves、Purpur 和实验性构建目录已从主项目移除，避免多个实现互相漂移。`bedrock-skeleton` 和 `bedrock-skeleton-client` 是历史副本，不参与当前构建。

## 构建

环境要求：JDK 21、Gradle Wrapper、可访问 Maven 仓库。

```text
gradlew.bat clean build
```

只构建 Paper 插件：

```text
gradlew.bat :common:build :bukkit:jar
```

只编译 NeoForge 1.21.11：

```text
gradlew.bat :neoforge:build
```

产物位于：

- `bukkit/build/libs/BedrockSkeleton-Bukkit-1.2.0.jar`
- `neoforge/build/libs/BedrockSkeleton-NeoForge-1.2.0.jar`
- `fabric/build/libs/BedrockSkeleton-Fabric-1.2.0.jar`

## Bukkit 命令

```text
/brsk
/brsk on|off
/brsk accuracy <0-2>
/brsk mob <类型> <0-2>
/brsk predict <on|off> [0.1-2.0]
/brsk gravity <on|off>
/brsk debug
/brsk reload
```

精度 `2` 表示接近无散布，`0` 表示不由插件修正。默认配置对 skeleton、stray、bogged 和 wither_skeleton 使用 `2.0`，pillager 使用 `1.6`。

配置文件：`plugins/BedrockSkeleton/config.json`。

## 版本兼容

- Bukkit/Paper：使用 `api-version: 1.20`，只依赖 Bukkit 1.20 以后仍存在的 API，目标为一个 JAR 覆盖 1.20.5–1.21.11。需要在实际 Paper 版本上验证事件行为。
- NeoForge：必须按 Minecraft 版本单独构建。1.20.5、1.21.4、1.21.11 的 NeoForge 依赖、类路径和 Mixin 映射不同，不能共用一个运行时 JAR。
- Fabric：当前提供 1.21.11 构建。Fabric API 和 Loom 也需要按 Minecraft 版本匹配，不能用 1.21.11 JAR 直接放到旧版本。
- Forge：Minecraft 1.21.11 没有官方 Forge 发行线；原历史 `forge/` 实际使用 NeoForge UserDev，不是真正的 Forge 模块，因此没有伪造一个 Forge 产物。

## 设计限制

- 预判使用目标当前速度，无法保证目标突然改变方向时仍然命中。
- 重力补偿使用箭矢的近似飞行时间；地形遮挡、盾牌和目标碰撞箱仍由游戏原版处理。
- Bukkit 插件和 NeoForge 模组应二选一安装，不要在同一服务器同时启用。

## 许可证

MIT License
