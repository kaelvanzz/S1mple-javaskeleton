package com.bedrockskeleton.fabric;

import com.bedrockskeleton.platform.PlatformConfig;
import com.bedrockskeleton.platform.PlatformInit;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;

public class BedrockSkeletonFabric implements ModInitializer, ClientModInitializer {

    private static PlatformConfig config;

    @Override
    public void onInitialize() {
        loadConfig();
        PlatformInit.init(config);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            registerCommands(dispatcher);
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> saveConfig());
    }

    @Override
    public void onInitializeClient() {
    }

    private void loadConfig() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("bedrock-skeleton.json");
        try {
            config = PlatformConfig.load(configPath);
        } catch (Exception e) {
            config = new PlatformConfig();
        }
    }

    private void saveConfig() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve("bedrock-skeleton.json");
        try {
            config.save(configPath);
        } catch (Exception e) {
            System.err.println("[BedrockSkeleton] Failed to save config: " + e.getMessage());
        }
    }

    private void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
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