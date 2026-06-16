package com.bedrockskeleton.quilt;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import com.mojang.brigadier.CommandDispatcher;
import net.quiltmc.loader.api.ModContainer;
import net.quiltmc.loader.api.entrypoint.EntrypointContainer;
import net.quiltmc.qsl.base.api.entrypoint.ModInitializer;
import net.quiltmc.qsl.command.api.QuiltCommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BedrockSkeletonQuilt implements ModInitializer {

    private static final Logger LOGGER = LoggerFactory.getLogger("BedrockSkeleton");
    private static AccuracyConfig config;
    private static Path configPath;

    @Override
    public void onInitialize(ModContainer mod) {
        configPath = mod.configDir().resolve("bedrock-skeleton.json");
        loadConfig();
        BedrockSkeletonCore.init(config);

        QuiltCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            AccuracyCommand.register(dispatcher);
        });

        LOGGER.info("BedrockSkeleton initialized with accuracy: {}", config.accuracyLevel);
    }

    private void loadConfig() {
        try {
            config = AccuracyConfig.load(configPath);
        } catch (IOException e) {
            config = new AccuracyConfig();
            try {
                Files.createDirectories(configPath.getParent());
                config.save(configPath);
            } catch (IOException ex) {
                LOGGER.error("Failed to save config: {}", ex.getMessage());
            }
        }
    }

    private void saveConfig() {
        try {
            config.save(configPath);
        } catch (IOException e) {
            LOGGER.error("Failed to save config: {}", e.getMessage());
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