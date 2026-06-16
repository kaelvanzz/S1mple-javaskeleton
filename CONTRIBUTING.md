# 开发指南

## 环境要求

- JDK 21 (推荐使用 Eclipse Temurin 或 Adoptium)
- Gradle 8.11+
- Git

## 开发环境设置

### 1. 克隆项目

```bash
git clone https://github.com/bedrockskeleton/bedrock-skeleton.git
cd bedrock-skeleton
```

### 2. 使用 Java 21

```bash
# 设置 JAVA_HOME
export JAVA_HOME=/path/to/jdk-21

# 验证
java -version
# openjdk version "21.0.x" ...
```

### 3. 生成 Gradle Wrapper

```bash
./gradlew wrapper --gradle-version 8.11
```

## 构建

### 构建服务端插件

```bash
# 构建所有服务端插件
./gradlew :bukkit:shadowJar :leaves:shadowJar :purpur:shadowJar

# 构建单个插件
./gradlew :bukkit:shadowJar
```

### 构建客户端模组

```bash
# 构建 Fabric 模组
./gradlew :fabric:jar

# 构建 Forge 模组
./gradlew :forge:jar

# 构建所有客户端模组
./gradlew :fabric:jar :forge:jar :neoforge:jar :quilt:jar
```

### 清理构建

```bash
./gradlew clean
```

## 代码规范

### 命名规范

- 类名：`PascalCase`
- 方法名：`camelCase`
- 常量：`SCREAMING_SNAKE_CASE`
- 包名：`lowercase`

### 代码风格

- 使用 4 空格缩进
- 字段声明在类顶部
- getter/setter 在字段后
- 公共方法在前，私有方法在后

## 模块说明

### common 模块

服务端和客户端共用的核心代码，包括：
- `AccuracyConfig` - 配置管理
- `BedrockSkeletonCore` - 核心逻辑

### platform 模块

客户端模组共享的平台代码，包括：
- `PlatformConfig` - 平台配置
- `PlatformInit` - 初始化
- Mixin 类 - 字节码注入

### 服务端插件 (bukkit/leaves/purpur)

- 继承 `JavaPlugin`
- 使用 Bukkit 事件系统
- 包含命令处理和事件监听

### 客户端模组 (fabric/forge/neoforge/quilt)

- 使用各平台专用的初始化入口
- 通过 Mixin 修改游戏行为
- 注册客户端命令

## 添加新平台支持

### 1. 创建模块目录

```bash
mkdir -p newplatform/src/main/java/com/bedrockskeleton/newplatform
mkdir -p newplatform/src/main/resources
```

### 2. 创建 build.gradle.kts

参考现有模块的 build 文件。

### 3. 添加到 settings.gradle.kts

```kotlin
include("newplatform")
```

### 4. 实现主类

- 注册命令
- 加载配置
- 初始化 PlatformInit

### 5. 添加 Mixin 配置

创建 `resources/bedrockskeleton.mixin.json`。

## 测试

### 本地测试

1. 编译插件：`./gradlew :bukkit:shadowJar`
2. 将 jar 放入测试服务器的 plugins 目录
3. 启动服务器并测试命令

### 测试精度调整

```bash
/brsk accuracy 0   # 默认精度
/brsk accuracy 1   # 中等精度
/brsk accuracy 2   # 基岩版精度
/brsk debug        # 开启调试模式查看详细信息
```

## 提交规范

### Commit 消息格式

```
<type>: <subject>

<body>
```

### Type

- `feat`: 新功能
- `fix`: Bug 修复
- `docs`: 文档更新
- `refactor`: 代码重构
- `build`: 构建相关

### Example

```
feat: 添加 NeoForge 支持

- 新增 neoforge 模块
- 添加 NeoForge 专用事件处理
- 更新平台配置加载逻辑
```

## 发布流程

### 1. 更新版本号

编辑 `gradle.properties`:

```
modVersion=1.0.0
```

### 2. 构建所有产物

```bash
./gradlew clean build
```

### 3. 验证产物

检查 `*/build/libs/` 目录下的 jar 文件。

### 4. 创建 Release

在 GitHub 创建新的 Release 并上传产物。

## 故障排查

### 编译错误

- 确保使用 JDK 21
- 清理 Gradle 缓存：`./gradlew --stop && rm -rf .gradle`

### Mixin 注入失败

- 检查 mixin 配置文件路径
- 确认目标类名正确
- 查看游戏日志中的 Mixin 相关错误

### 插件未加载

- 检查 server.log 中的错误信息
- 确认使用正确版本的 jar
- 验证插件是否在 plugins 目录

## 相关链接

- [Mixins 文档](https://github.com/SpongePowered/Mixin)
- [Paper API 文档](https://papermc.io/docs/paper/)
- [Fabric Wiki](https://fabricmc.net/wiki/)
- [Forge Wiki](https://mcforge.readthedocs.io/)