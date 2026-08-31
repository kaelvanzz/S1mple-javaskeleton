package com.bedrockskeleton.bukkit;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class CommandHandler implements CommandExecutor, TabCompleter {

    private static final List<String> ROOT = List.of(
            "on", "off", "accuracy", "mob", "predict", "gravity", "debug", "reload"
    );

    private final BedrockSkeletonPlugin plugin;

    public CommandHandler(BedrockSkeletonPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        AccuracyConfig config = plugin.getAccuracyConfig();

        if (args.length == 0) {
            sender.sendMessage("§6[BedrockSkeleton]§r 基岩版骷髅瞄准");
            sender.sendMessage("§7状态: " + (config.enabled ? "§a开启" : "§c关闭")
                    + " §7精度: §e" + fmt(config.accuracyLevel)
                    + " §7预判: " + onOff(config.enableLeadPrediction)
                    + " §7重力: " + onOff(config.enableGravityCompensation));
            sender.sendMessage("§e/brsk on|off");
            sender.sendMessage("§e/brsk accuracy <0-2>");
            sender.sendMessage("§e/brsk mob <类型> <0-2>");
            sender.sendMessage("§e/brsk predict <on|off> [0.1-2.0]");
            sender.sendMessage("§e/brsk gravity <on|off>");
            sender.sendMessage("§e/brsk debug | reload");
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "on" -> {
                config.enabled = true;
                plugin.saveAccuracyConfig();
                sender.sendMessage("§6[BedrockSkeleton]§r §a已开启基岩版瞄准");
            }
            case "off" -> {
                config.enabled = false;
                plugin.saveAccuracyConfig();
                sender.sendMessage("§6[BedrockSkeleton]§r §c已关闭，恢复 Java 原版散布");
            }
            case "accuracy" -> {
                if (args.length < 2) {
                    sender.sendMessage("§6[BedrockSkeleton]§r 当前精度: §e" + fmt(config.accuracyLevel));
                    return true;
                }
                Float level = parseLevel(args[1]);
                if (level == null) {
                    sender.sendMessage("§c精度必须是 0 到 2 的数字");
                    return true;
                }
                config.setAccuracy(level);
                plugin.saveAccuracyConfig();
                sender.sendMessage("§6[BedrockSkeleton]§r 全局精度: §e" + fmt(config.accuracyLevel));
            }
            case "mob" -> {
                if (args.length < 3) {
                    sender.sendMessage("§c用法: /brsk mob <类型> <0-2>");
                    return true;
                }
                Float level = parseLevel(args[2]);
                if (level == null) {
                    sender.sendMessage("§c精度必须是 0 到 2 的数字");
                    return true;
                }
                String type = args[1].toLowerCase(Locale.ROOT);
                config.setMobAccuracy(type, level);
                plugin.saveAccuracyConfig();
                sender.sendMessage("§6[BedrockSkeleton]§r " + type + " 精度: §e" + fmt(level));
            }
            case "predict" -> {
                if (args.length < 2) {
                    sender.sendMessage("§c用法: /brsk predict <on|off> [强度]");
                    return true;
                }
                Boolean on = parseToggle(args[1]);
                if (on == null) {
                    sender.sendMessage("§c用法: /brsk predict <on|off> [强度]");
                    return true;
                }
                config.enableLeadPrediction = on;
                if (args.length >= 3) {
                    try {
                        config.predictionStrength = (float) BedrockSkeletonCore.clamp(
                                Float.parseFloat(args[2]), 0.1, 2.0);
                    } catch (NumberFormatException e) {
                        sender.sendMessage("§c强度必须是 0.1 到 2.0");
                        return true;
                    }
                }
                plugin.saveAccuracyConfig();
                sender.sendMessage("§6[BedrockSkeleton]§r 预判: " + onOff(config.enableLeadPrediction)
                        + " §7强度: §e" + fmt(config.predictionStrength));
            }
            case "gravity" -> {
                if (args.length < 2) {
                    sender.sendMessage("§c用法: /brsk gravity <on|off>");
                    return true;
                }
                Boolean on = parseToggle(args[1]);
                if (on == null) {
                    sender.sendMessage("§c用法: /brsk gravity <on|off>");
                    return true;
                }
                config.enableGravityCompensation = on;
                plugin.saveAccuracyConfig();
                sender.sendMessage("§6[BedrockSkeleton]§r 重力补偿: " + onOff(config.enableGravityCompensation));
            }
            case "debug" -> {
                config.showDebugMessages = !config.showDebugMessages;
                plugin.saveAccuracyConfig();
                sender.sendMessage("§6[BedrockSkeleton]§r 调试: " + onOff(config.showDebugMessages));
            }
            case "reload" -> {
                plugin.loadAccuracyConfig();
                sender.sendMessage("§6[BedrockSkeleton]§r 配置已重载");
            }
            default -> sender.sendMessage("§c未知命令. 使用 §e/brsk §c查看帮助");
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return prefix(ROOT.stream(), args[0]);
        }
        if (args.length == 2) {
            return switch (args[0].toLowerCase(Locale.ROOT)) {
                case "accuracy" -> prefix(Stream.of("0", "1", "2"), args[1]);
                case "mob" -> prefix(BedrockSkeletonCore.RANGED_MOBS.stream(), args[1]);
                case "predict", "gravity" -> prefix(Stream.of("on", "off"), args[1]);
                default -> List.of();
            };
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("mob")) {
            return prefix(Stream.of("0", "1", "2"), args[2]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("predict")) {
            return prefix(Stream.of("0.5", "1.0", "1.5"), args[2]);
        }
        return List.of();
    }

    private static List<String> prefix(Stream<String> values, String token) {
        String t = token.toLowerCase(Locale.ROOT);
        return values.filter(s -> s.startsWith(t)).toList();
    }

    private static Float parseLevel(String raw) {
        try {
            float v = Float.parseFloat(raw);
            if (v < 0f || v > 2f) return null;
            return v;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Boolean parseToggle(String raw) {
        return switch (raw.toLowerCase(Locale.ROOT)) {
            case "on", "true", "1" -> true;
            case "off", "false", "0" -> false;
            default -> null;
        };
    }

    private static String onOff(boolean v) {
        return v ? "§a开" : "§c关";
    }

    private static String fmt(float v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }
}
