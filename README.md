# Bedrock Skeleton

让 Minecraft Java 版骷髅弓箭手拥有基岩版般超高瞄准精度的插件/模组。

**让 Java 版玩家感受一下基岩版玩家的痛！**

## 功能特性

- 将骷髅、流浪者、剥皮者的箭矢精度提升至基岩版水平
- 支持配置瞄准精度等级（0-2）
- 支持多种服务端和客户端平台
- 命令行实时调整参数
- 完全服务端/客户端分离，互不依赖

## 命令

```
/brsk accuracy <0-2>  设置瞄准精度
/brsk reload         重载配置
/brsk debug          切换调试模式
```

**精度等级说明**:
- `0` - Java 版默认精度
- `1` - 中等精度
- `2` - 基岩版超高精度

## 产物列表

### 服务端插件 (dist/)

| 文件 | 适用平台 |
|------|----------|
| `BedrockSkeleton-Bukkit-1.0.0.jar` | Paper / Spigot / Bukkit |
| `BedrockSkeleton-Leaves-1.0.0.jar` | Leaves |
| `BedrockSkeleton-Purpur-1.0.0.jar` | Purpur |

### 客户端模组 (需自行编译)

| 目录 | 适用平台 | 构建命令 |
|------|----------|----------|
| `fabric/` | Fabric | `./gradlew :fabric:jar` |
| `forge/` | Forge | `./gradlew :forge:jar` |
| `neoforge/` | NeoForge | `./gradlew :neoforge:jar` |
| `quilt/` | Quilt | `./gradlew :quilt:jar` |

## 服务端部署

### Paper / Spigot / Bukkit

1. 下载 `BedrockSkeleton-Bukkit-1.0.0.jar`
2. 放入服务器的 `plugins/` 目录
3. 重启服务器
4. 使用 `/brsk accuracy 2` 体验基岩版精度

### Leaves

1. 下载 `BedrockSkeleton-Leaves-1.0.0.jar`
2. 放入服务器的 `plugins/` 目录
3. 重启服务器

### Purpur

1. 下载 `BedrockSkeleton-Purpur-1.0.0.jar`
2. 放入服务器的 `plugins/` 目录
3. 重启服务器

## 客户端模组编译

### 环境要求

- JDK 21
- Gradle 8.11+
- Minecraft 1.21.4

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

# 编译所有
./gradlew build
```

### 安装客户端模组

编译完成后，模组 jar 文件位于各模块的 `build/libs/` 目录：

- Fabric: `fabric/build/libs/BedrockSkeleton-Fabric-*.jar`
- Forge: `forge/build/libs/BedrockSkeleton-Forge-*.jar`
- NeoForge: `neoforge/build/libs/BedrockSkeleton-NeoForge-*.jar`
- Quilt: `quilt/build/libs/BedrockSkeleton-Quilt-*.jar`

将对应的模组文件放入游戏 mods 目录即可。

## 项目结构

```
bedrock-skeleton/
├── common/              # 共享代码（服务端和客户端共用）
│   └── src/main/java/com/bedrockskeleton/
│       ├── BedrockSkeletonCore.java    # 核心逻辑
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
├── fabric/            # Fabric 客户端模组
├── forge/             # Forge 客户端模组
├── neoforge/          # NeoForge 客户端模组
└── quilt/             # Quilt 客户端模组
```

## 配置文件

插件会自动在数据目录下生成 `config.json`：

```json
{
  "accuracyLevel": 0.0,
  "showDebugMessages": false,
  "mobTypeAccuracy": {
    "skeleton": 0.0,
    "stray": 0.0,
    "pillager": 0.0,
    "witch": 0.0
  }
}
```

## 权限

| 权限节点 | 说明 | 默认 |
|----------|------|------|
| `bedrockskeleton.command` | 使用 brsk 命令 | OP |

## API 集成

### PlaceholderAPI (仅服务端)

```
%bedrockskeleton_accuracy%  - 当前瞄准精度
```

## 已知问题

- 客户端模组在 Java 25 环境下编译可能需要使用 Java 21
- Fabric/NeoForge/Quilt 模组需要各自平台的开发环境

## 许可证

MIT License

## 作者

BedrockSkeleton