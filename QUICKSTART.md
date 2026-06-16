# Bedrock Skeleton - 快速上手

**版本 1.1.0 | 支持 Minecraft 1.21.4 - 1.21.11**

## 我是服主

### 1. 下载插件

从 Release 页面下载对应版本的 jar 文件：
- **Paper/Spigot/Bukkit** → `BedrockSkeleton-Bukkit-1.0.0.jar`
- **Leaves** → `BedrockSkeleton-Leaves-1.0.0.jar`
- **Purpur** → `BedrockSkeleton-Purpur-1.0.0.jar`

### 2. 安装

将下载的 jar 文件放入服务器的 `plugins` 文件夹。

### 3. 启动服务器

插件会自动创建配置文件。

### 4. 设置精度

在游戏内输入：
```
/brsk accuracy 2
```

现在骷髅将以基岩版的超高精度射箭！

## 我是玩家（客户端模组）

### 前提条件

安装对应的模组加载器（Fabric/Forge/NeoForge/Quilt）以及 Minecraft 1.21.4。

### 1. 下载模组

从 Release 页面下载对应平台的模组：
- **Fabric** → `BedrockSkeleton-Fabric-*.jar`
- **Forge** → `BedrockSkeleton-Forge-*.jar`
- **NeoForge** → `BedrockSkeleton-NeoForge-*.jar`
- **Quilt** → `BedrockSkeleton-Quilt-*.jar`

### 2. 安装

将模组放入游戏的 mods 文件夹。

### 3. 启动游戏

模组会自动加载。

## 常用命令

| 命令 | 说明 |
|------|------|
| `/brsk` | 显示帮助信息 |
| `/brsk accuracy 2` | 设置为基岩版精度 |
| `/brsk accuracy 0` | 恢复默认精度 |
| `/brsk reload` | 重载配置 |
| `/brsk debug` | 开启/关闭调试模式 |

## 精度对比

| 等级 | 效果 |
|------|------|
| 0 | Java 版原版精度 |
| 1 | 中等提升 |
| 2 | **基岩版精度**（推荐） |

## 权限

需要 OP 权限才能使用 `/brsk` 命令。

## 常见问题

### Q: 插件/模组没有加载？
A: 检查服务器/游戏日志中的错误信息，确认版本对应。

### Q: 精度没有变化？
A: 确保服务端和客户端都安装了插件/模组，使用 `/brsk accuracy 2` 设置精度。

### Q: 如何单独设置某种生物的精度？
A: 手动编辑配置文件 `config.json`，修改 `mobTypeAccuracy` 部分。

## 获取帮助

- GitHub Issues: https://github.com/bedrockskeleton/bedrock-skeleton/issues
- 提交 Bug 或功能请求