# Bedrock Skeleton

让 Minecraft Java 版骷髅弓箭手拥有基岩版般超高瞄准精度的插件/模组。

**版本: 1.2.0** | 支持 Minecraft **1.20.5** / **1.21.4 - 1.21.11**

**让 Java 版玩家感受一下基岩版玩家的痛！**

## 功能特性

- **智能目标预判** - 预测目标移动轨迹并提前瞄准，可调节强度
- **重力补偿** - 根据距离自动补偿箭矢下坠
- **可调精度等级** - 0-2 精细调控
- **按生物类型配置** - 不同生物独立设置精度
- **精准箭矢生成** - 使用服务端 API 直接生成精确方向的箭矢
- 支持多种服务端和客户端平台
- 命令行实时调整参数
- 完全服务端/客户端分离，互不依赖

## 命令

```
/brsk accuracy <0-2>        设置全局瞄准精度 (0=Java默认, 2=基岩版精度)
/brsk mob <类型> <0-2>     设置指定生物的精度
/brsk predict <on|off> [强度]  开启/关闭移动预判 (强度 0.1-2.0)
/brsk gravity <on|off>     开启/关闭重力补偿
/brsk reload               重载配置
/brsk debug                切换调试模式
```

**精度等级说明**:
- `0` - Java 版默认精度
- `1` - 中等精度
- `2` - 基岩版超高精度

**预判说明**:
- 基岩版骷髅会预测目标移动轨迹并提前瞄准
- 开启预判后，骷髅会根据目标移动速度和方向计算拦截点
- `predictionStrength` 默认 0.8，可调整为 0.1-2.0

## 产物列表

### 服务端插件 (构建后位于各模块 `build/libs/`)

| 模块 | 文件 | 适用平台 |
|------|------|----------|
| `bukkit/` | `BedrockSkeleton-Bukkit-1.2.0.jar` | Paper / Spigot / Bukkit |
| `leaves/` | `BedrockSkeleton-Leaves-1.2.0.jar` | Leaves |
| `purpur/` | `BedrockSkeleton-Purpur-1.2.0.jar` | Purpur |

### 客户端模组 (需在对应平台 IDE 中构建)

| 目录 | 适用平台 | 构建方式 |
|------|----------|----------|
| `fabric/` | Fabric | 在 IntelliJ IDEA 中导入 Gradle 项目，构建 `:fabric:jar` |
| `forge/` | Forge | 在 IntelliJ IDEA 中导入 Gradle 项目，构建 `:forge:jar` |
| `neoforge/` | NeoForge | 在 IntelliJ IDEA 中导入 Gradle 项目，构建 `:neoforge:jar` |
| `quilt/` | Quilt | 在 IntelliJ IDEA 中导入 Gradle 项目，构建 `:quilt:jar` |

> **注意**：客户端模组需要使用 **IntelliJ IDEA** 和对应的平台插件（Fabric Loom/NeoGradle）才能正确构建。命令行构建需要特殊配置 Java 版本。

## 服务端部署

### Paper / Spigot / Bukkit

1. 下载 `BedrockSkeleton-Bukkit-1.2.0.jar`
2. 放入服务器的 `plugins/` 目录
3. 重启服务器
4. 使用 `/brsk accuracy 2` 体验基岩版精度

### Leaves

1. 下载 `BedrockSkeleton-Leaves-1.2.0.jar`
2. 放入服务器的 `plugins/` 目录
3. 重启服务器
4. 使用 `/brsk predict on` 开启移动预判

### Purpur

1. 下载 `BedrockSkeleton-Purpur-1.2.0.jar`
2. 放入服务器的 `plugins/` 目录
3. 重启服务器

## 服务端插件编译

### 环境要求

- JDK 21
- Gradle 8.11+

### 编译服务端插件

```bash
# 克隆项目
git clone https://github.com/bedrockskeleton/bedrock-skeleton.git
cd bedrock-skeleton

# 构建所有服务端插件 (排除客户端模块以避免 Fabric Loom 问题)
# 需要先注释掉 settings.gradle.kts 中的客户端模块
./gradlew :common:build :bukkit:build :leaves:build :purpur:build
```

构建产物位置：
- `bukkit/build/libs/BedrockSkeleton-Bukkit-1.2.0.jar`
- `leaves/build/libs/BedrockSkeleton-Leaves-1.2.0.jar`
- `purpur/build/libs/BedrockSkeleton-Purpur-1.2.0.jar`

## 客户端模组编译

### 环境要求

- JDK 21
- Gradle 8.11+
- IntelliJ IDEA (推荐)

### 编译步骤

```bash
# 克隆项目
git clone https://github.com/bedrockskeleton/bedrock-skeleton.git
cd bedrock-skeleton

# 编译 Fabric 模组
./gradlew :fabric:jar

# 编译 Forge 模组
./gradlew :forge:jar

# 编译 NeoForge 模组
./gradlew :neoforge:jar

# 编译 Quilt 模组
./gradlew :quilt:jar
```

### 安装客户端模组

编译完成后，模组 jar 文件位于各模块的 `build/libs/` 目录：
- `fabric/build/libs/BedrockSkeleton-Fabric-*.jar`
- `forge/build/libs/BedrockSkeleton-Forge-*.jar`
- `neoforge/build/libs/BedrockSkeleton-NeoForge-*.jar`
- `quilt/build/libs/BedrockSkeleton-Quilt-*.jar`

将对应的模组文件放入游戏 mods 目录即可。

## 项目结构

```
bedrock-skeleton/
├── common/              # 共享代码（服务端和客户端共用）
│   └── src/main/java/com/bedrockskeleton/
│       ├── BedrockSkeletonCore.java    # 核心逻辑（瞄准计算、箭矢重定向）
│       └── config/
│           └── AccuracyConfig.java      # 配置类
├── platform/            # 客户端平台共享代码
│   └── src/main/java/com/bedrockskeleton/platform/
│       ├── PlatformConfig.java         # 平台配置
│       ├── PlatformInit.java           # 平台初始化
│       └── mixin/
│           ├── MixinArrow.java        # 箭矢 Mixin
│           └── MixinLivingEntity.java  # 生物 Mixin
├── bukkit/             # Bukkit/Paper 服务端插件
├── leaves/             # Leaves 服务端插件
├── purpur/             # Purpur 服务端插件
├── fabric/             # Fabric 客户端模组
├── forge/              # Forge 客户端模组
├── neoforge/           # NeoForge 客户端模组
└── quilt/              # Quilt 客户端模组
```

### 服务端插件架构

服务端插件通过 `EntityShootBowEvent` 拦截骷髅射箭事件：
1. 计算到目标的方向向量
2. 根据预判和重力补偿调整瞄准点
3. 生成新的精准箭矢替换原箭矢

### 客户端模组架构

客户端模组使用 Mixin 直接修改游戏逻辑：
- `MixinArrow.getInaccuracy()` - 修改箭矢散布
- `MixinLivingEntity.performRangedAttack()` - 修改骷髅瞄准角度
- `MixinLivingEntity.getProjectileAimOffset()` - 调整瞄准偏移

## 配置文件

插件会自动在数据目录下生成 `config.json`：

```json
{
  "accuracyLevel": 1.0,
  "showDebugMessages": false,
  "enableLeadPrediction": true,
  "predictionStrength": 0.8,
  "enableGravityCompensation": true,
  "arrowGravity": 0.03,
  "arrowDrag": 0.99,
  "mobTypeAccuracy": {
    "skeleton": 1.0,
    "stray": 1.0,
    "pillager": 0.8,
    "illusioner": 1.0,
    "bogged": 1.0
  }
}
```

**配置说明**：
| 字段 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `accuracyLevel` | float | 1.0 | 全局精度 (0-2) |
| `showDebugMessages` | boolean | false | 显示调试信息 |
| `enableLeadPrediction` | boolean | true | 启用移动预判 |
| `predictionStrength` | float | 0.8 | 预判强度 (0.1-2.0) |
| `enableGravityCompensation` | boolean | true | 启用重力补偿 |
| `arrowGravity` | float | 0.03 | 箭矢重力值 |
| `mobTypeAccuracy` | map | - | 各生物独立精度 |

## 权限

| 权限节点 | 说明 | 默认 |
|----------|------|------|
| `bedrockskeleton.command` | 使用 brsk 命令 | OP |

## 已知问题

- 客户端模组在 Java 25 环境下编译可能需要使用 Java 21
- Fabric/NeoForge/Quilt 模组需要各自平台的开发环境
- 服务端插件需要网络环境下载 Paper API 依赖

## 基岩版与 Java 版差异

本插件尝试复刻基岩版骷髅的以下特性：

| 特性 | Java 版 | 基岩版 | 本插件支持 |
|------|---------|--------|-----------|
| 瞄准精度 | 低（高散布） | 高（几乎无散布） | ✅ (可配置 0-2) |
| 移动预判 | 无 | 有 | ✅ (`/brsk predict on`) |
| 重力补偿 | 无 | 有 | ✅ (`/brsk gravity on`) |
| 躲避行为 | 会左右后撤步 | 固定位置射箭 | ❌ (需要 AI 修改) |
| 射箭速度 | 较慢 | 更快 | ❌ (需要修改攻击冷却) |

## 许可证

MIT License

## 作者

BedrockSkeleton