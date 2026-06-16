package com.bedrockskeleton.purpur;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class BrskCommandHandler implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§6§l[BedrockSkeleton]§r 高精度骷髅弓箭手插件 (Purpur)");
            sender.sendMessage("§e/brsk accuracy <0-2> §7- 设置瞄准精度 (0=Java默认, 2=基岩版精度)");
            sender.sendMessage("§e/brsk reload §7- 重载配置");
            sender.sendMessage("§e/brsk debug §7- 切换调试模式");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "accuracy" -> {
                if (args.length < 2) {
                    float current = BedrockSkeletonPurpur.getInstance().getAccuracyConfig().accuracyLevel;
                    sender.sendMessage("§6§l[BedrockSkeleton]§r 当前精度: §e" + String.format("%.1f", current));
                    return true;
                }
                try {
                    float level = Float.parseFloat(args[1]);
                    if (level < 0 || level > 2) {
                        sender.sendMessage("§c精度值必须在 0 到 2 之间");
                        return true;
                    }
                    BedrockSkeletonPurpur.getInstance().getAccuracyConfig().setAccuracy(level);
                    BedrockSkeletonPurpur.getInstance().saveConfig();
                    sender.sendMessage("§6§l[BedrockSkeleton]§r 瞄准精度已设置为: §e" + String.format("%.1f", level));
                } catch (NumberFormatException e) {
                    sender.sendMessage("§c无效的数字: " + args[1]);
                }
            }
            case "reload" -> {
                BedrockSkeletonPurpur.getInstance().reloadAccuracyConfig();
                sender.sendMessage("§6§l[BedrockSkeleton]§r 配置已重载");
            }
            case "debug" -> {
                var config = BedrockSkeletonPurpur.getInstance().getAccuracyConfig();
                config.showDebugMessages = !config.showDebugMessages;
                sender.sendMessage("§6§l[BedrockSkeleton]§r 调试模式: §e" + (config.showDebugMessages ? "开启" : "关闭"));
            }
            default -> sender.sendMessage("§c未知命令. 使用 /brsk 查看帮助");
        }
        return true;
    }
}