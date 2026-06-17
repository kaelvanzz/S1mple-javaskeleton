package com.bedrockskeleton.leaves;

import com.bedrockskeleton.config.AccuracyConfig;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class BrskCommandHandler implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§6§l[BedrockSkeleton]§r 高精度骷髅弓箭手插件 (Leaves)");
            sender.sendMessage("§e/brsk accuracy <0-2> §7- 设置全局精度 (0=Java默认, 2=基岩版精度)");
            sender.sendMessage("§e/brsk mob <生物类型> <0-2> §7- 设置单个生物精度");
            sender.sendMessage("§e/brsk gravity <on|off> §7- 切换重力补偿");
            sender.sendMessage("§e/brsk predict <on|off> [强度] §7- 切换预判");
            sender.sendMessage("§e/brsk reload §7- 重载配置");
            sender.sendMessage("§e/brsk debug §7- 切换调试模式");
            return true;
        }

        BedrockSkeletonLeaves inst = BedrockSkeletonLeaves.getInstance();
        AccuracyConfig config = inst.getAccuracyConfig();

        switch (args[0].toLowerCase()) {
            case "accuracy" -> {
                if (args.length < 2) {
                    sender.sendMessage("§6§l[BedrockSkeleton]§r 当前全局精度: §e" + String.format("%.1f", config.accuracyLevel));
                    return true;
                }
                try {
                    float level = Float.parseFloat(args[1]);
                    if (level < 0 || level > 2) {
                        sender.sendMessage("§c精度值必须在 0 到 2 之间");
                        return true;
                    }
                    config.setAccuracy(level);
                    inst.saveConfig();
                    sender.sendMessage("§6§l[BedrockSkeleton]§r 全局精度已设置为: §e" + String.format("%.1f", level));
                } catch (NumberFormatException e) {
                    sender.sendMessage("§c无效的数字: " + args[1]);
                }
            }
            case "mob" -> {
                if (args.length < 3) {
                    sender.sendMessage("§c用法: /brsk mob <生物类型> <0-2>");
                    return true;
                }
                try {
                    float level = Float.parseFloat(args[2]);
                    if (level < 0 || level > 2) {
                        sender.sendMessage("§c精度值必须在 0 到 2 之间");
                        return true;
                    }
                    config.setMobAccuracy(args[1], level);
                    inst.saveConfig();
                    sender.sendMessage("§6§l[BedrockSkeleton]§r " + args[1] + " 精度已设置为: §e" + String.format("%.1f", level));
                } catch (NumberFormatException e) {
                    sender.sendMessage("§c无效的数字: " + args[2]);
                }
            }
            case "gravity" -> {
                if (args.length < 2) {
                    sender.sendMessage("§6§l[BedrockSkeleton]§r 重力补偿: §e" + config.enableGravityCompensation);
                    return true;
                }
                String value = args[1].toLowerCase();
                boolean enable = value.equals("on") || value.equals("true") || value.equals("1");
                config.enableGravityCompensation = enable;
                inst.saveConfig();
                sender.sendMessage("§6§l[BedrockSkeleton]§r 重力补偿: §e" + config.enableGravityCompensation);
            }
            case "predict" -> {
                if (args.length < 2) {
                    sender.sendMessage("§6§l[BedrockSkeleton]§r 预判: §e" + config.enableLeadPrediction
                            + " §7强度: §e" + String.format("%.1f", config.predictionStrength));
                    return true;
                }
                String value = args[1].toLowerCase();
                boolean enable = value.equals("on") || value.equals("true") || value.equals("1");
                config.enableLeadPrediction = enable;
                if (args.length >= 3) {
                    try {
                        config.predictionStrength = Float.parseFloat(args[2]);
                    } catch (NumberFormatException ignored) {
                    }
                }
                inst.saveConfig();
                sender.sendMessage("§6§l[BedrockSkeleton]§r 预判: §e" + config.enableLeadPrediction
                        + " §7强度: §e" + String.format("%.1f", config.predictionStrength));
            }
            case "reload" -> {
                inst.reloadAccuracyConfig();
                sender.sendMessage("§6§l[BedrockSkeleton]§r 配置已重载");
            }
            case "debug" -> {
                config.showDebugMessages = !config.showDebugMessages;
                inst.saveConfig();
                sender.sendMessage("§6§l[BedrockSkeleton]§r 调试模式: §e" + (config.showDebugMessages ? "开启" : "关闭"));
            }
            default -> sender.sendMessage("§c未知命令. 使用 /brsk 查看帮助");
        }
        return true;
    }
}
