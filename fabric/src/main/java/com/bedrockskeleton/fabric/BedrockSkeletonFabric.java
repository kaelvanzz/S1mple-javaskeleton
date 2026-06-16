package com.bedrockskeleton.fabric;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Path;

public class BedrockSkeletonFabric implements ModInitializer {

    private static AccuracyConfig config;
    private static Path configPath;

    @Override
    public void onInitialize() {
        configPath = FabricLoader.getInstance().getConfigDir().resolve("bedrock-skeleton.json");
        loadConfig();
        BedrockSkeletonCore.init(config);

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            AccuracyCommand.register(dispatcher);
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> saveConfig());
    }

    private void loadConfig() {
        try {
            config = AccuracyConfig.load(configPath);
        } catch (IOException e) {
            config = new AccuracyConfig();
            saveConfig();
        }
    }

    private void saveConfig() {
        try {
            config.save(configPath);
        } catch (IOException e) {
            System.err.println("[BedrockSkeleton] Failed to save config: " + e.getMessage());
        }
    }

    public static AccuracyConfig getConfig() {
        return config;
    }

    public static class AccuracyCommand {
        public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
            dispatcher.register(Commands.literal("brsk")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("accuracy")
                    .then(Commands.argument("level", net.minecraft.commands.arguments.FloatArgumentType.floatArg(0f, 2f))
                        .executes(ctx -> {
                            float level = net.minecraft.commands.arguments.FloatArgumentType.getFloat(ctx, "level");
                            config.setAccuracy(level);
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                "§6[BedrockSkeleton]§r 瞄准精度已设置为: §e" + String.format("%.1f", level)
                            ), true);
                            saveConfig();
                            return (int) level;
                        })
                    )
                    .executes(ctx -> {
                        ctx.getSource().sendSuccess(() -> Component.literal(
                            "§6[BedrockSkeleton]§r 当前瞄准精度: §e" + String.format("%.1f", config.accuracyLevel)
                        ), false);
                        return (int) config.accuracyLevel;
                    })
                )
                .then(Commands.literal("reload")
                    .executes(ctx -> {
                        loadConfig();
                        ctx.getSource().sendSuccess(() -> Component.literal("§6[BedrockSkeleton]§r 配置已重载"), true);
                        return 1;
                    })
                )
                .then(Commands.literal("debug")
                    .executes(ctx -> {
                        config.showDebugMessages = !config.showDebugMessages;
                        ctx.getSource().sendSuccess(() -> Component.literal(
                            "§6[BedrockSkeleton]§r 调试模式: §e" + (config.showDebugMessages ? "开启" : "关闭")
                        ), true);
                        return config.showDebugMessages ? 1 : 0;
                    })
                )
            );
        }
    }
}