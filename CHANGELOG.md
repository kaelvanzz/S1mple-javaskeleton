# 更新日志

## [1.1.0] - 2024-XX-XX

### 重大更新

#### 瞄准预判优化
- **目标移动预判** - 根据目标速度和距离预测其位置，弓箭提前瞄准目标轨迹
- **重力补偿** - 根据箭矢飞行时间和距离自动补偿下坠效果
- **可配置预测强度** - 玩家可调整预判的强度（predictionStrength）
- **开关控制** - 可单独开启/关闭预判和重力补偿功能

#### 版本兼容
- 扩展支持范围从 1.21.4 到 1.21.11
- 更新各平台版本配置

#### 精度算法优化
- 优化 `getInaccuracy` 注入逻辑，距离因素影响更合理
- 改进 `shootFromRotation` 注入，减少不必要的方差
- 提升 `performRangedAttack` 注入的预测准确性

#### 新配置选项
```json
{
  "enableLeadPrediction": true,
  "enableGravityCompensation": true,
  "predictionStrength": 0.8,
  "accuracyLevel": 2.0
}
```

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

## 精度算法说明

### 1.0 版本算法
- 基于方差注入的简单精度调整
- 固定的方差范围

### 1.1 版本算法改进

#### 目标预判（Lead Prediction）
```
预测时间 = 距离 / 箭矢速度
预测位置 = 目标当前位置 + 目标速度 × 预测时间 × 预测强度
```

#### 重力补偿（Gravity Compensation）
```
重力影响 = 0.5 × 重力加速度 × 时间²
补偿Y坐标 = 原始Y + 重力影响 × 预测强度
```

#### 参数说明
- `predictionStrength`: 0.0-1.0, 默认 0.8
- `enableLeadPrediction`: 是否启用目标预判
- `enableGravityCompensation`: 是否启用重力补偿