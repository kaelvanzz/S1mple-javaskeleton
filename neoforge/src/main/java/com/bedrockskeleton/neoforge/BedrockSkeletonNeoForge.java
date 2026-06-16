package com.bedrockskeleton.neoforge;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import com.mojang.brigadier.CommandDispatcher;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Mod("bedrockskeleton")
public class BedrockSkeletonNeoForge {

    private static AccuracyConfig config;
    private static Path configPath;
    public static final String MODID = "bedrockskeleton";

    public BedrockSkeletonNeoForge() {
        configPath = Path.of("config", "bedrock-skeleton.json");
        loadConfig();
        BedrockSkeletonCore.init(config);

        FMLCommonSetupEvent.EVENT.register(this::onCommonSetup);
        ServerStoppedEvent.EVENT.register(this::onServerStopped);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
        });
    }

    private void onServerStopped(ServerStoppedEvent event) {
        saveConfig();
    }

    private void loadConfig() {
        try {
            if (!Files.exists(configPath.getParent())) {
                Files.createDirectories(configPath.getParent());
            }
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

    @SubscribeEvent
    public void onRegisterCommands(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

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

    public static AccuracyConfig getConfig() {
        return config;
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class RegistryEvents {
    }
}