# 更新日志

## [1.0.0] - 2024-XX-XX

### 首次发布

#### 服务端插件
- **Bukkit/Paper/Spigot 支持** - 完整功能的服务器插件
- **Leaves 支持** - Leaf 服务端兼容
- **Purpur 支持** - Purpur 服务端兼容

#### 客户端模组
- **Fabric 支持** - Fabric 模组
- **Forge 支持** - Forge 模组
- **NeoForge 支持** - NeoForge 模组
- **Quilt 支持** - Quilt 模组

#### 核心功能
- `/brsk accuracy <0-2>` - 调整瞄准精度
- `/brsk reload` - 重载配置
- `/brsk debug` - 调试模式
- 配置精度范围：0（Java默认）到 2（基岩版超高精度）
- 按生物类型独立设置精度
- PlaceholderAPI 支持（%bedrockskeleton_accuracy%）

#### 技术特性
- 使用 Mixin 字节码注入
- 服务端与客户端完全分离
- 支持配置持久化
- bStats 统计支持

## 功能说明

### 精度等级

| 等级 | 精度 | 描述 |
|------|------|------|
| 0 | 默认 | Java 版原始精度 |
| 1 | 中等 | 略微提升精度 |
| 2 | 基岩版 | 完全基岩版精度 |

### 支持的生物

- Skeleton（骷髅）
- Stray（流浪者）
- Pillager（掠夺者）
- Illusioner（幻术师）
- Vex（恼鬼）
- Evoker（唤魔师）
- Witch（女巫）
- EnderMite（末影螨）
- Phantom（Phantom）
- Hoglin（疣猪兽）
- Zoglin（僵尸疣猪兽）
- Piglin（猪灵）
- PiglinBrute（猪灵蛮兵）

## 已知问题

- 客户端模组在 Java 25 环境下需要使用 Java 21 编译
- Fabric/NeoForge/Quilt 需要各自平台的开发环境

## 后续计划

- [ ] 添加更多生物类型支持
- [ ] 优化精度算法
- [ ] 添加配置文件 GUI
- [ ] 支持玩家自定义每种生物的精度
- [ ] 添加命中率统计