package com.bedrockskeleton.neoforge;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.minecraft.server.permissions.Permissions;

import java.nio.file.Path;

@Mod("bedrockskeleton")
public class BedrockSkeletonNeoForge {
    private static AccuracyConfig config;
    public static final String MODID = "bedrockskeleton";

    public BedrockSkeletonNeoForge(IEventBus modEventBus) {
        loadConfig();
        BedrockSkeletonCore.init(config);
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(this::onServerStopped);
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("brsk")
            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
            .then(Commands.literal("accuracy")
                .then(Commands.argument("level", FloatArgumentType.floatArg(0f, 2f))
                    .executes(ctx -> {
                        float level = FloatArgumentType.getFloat(ctx, "level");
                        config.setAccuracy(level);
                        ctx.getSource().sendSuccess(() -> Component.literal("§6[BedrockSkeleton]§r 瞄准精度已设置为: §e" + String.format("%.1f", level)), true);
                        saveConfig();
                        return (int) level;
                    })
                )
                .executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal("§6[BedrockSkeleton]§r 当前瞄准精度: §e" + String.format("%.1f", config.accuracyLevel)), false);
                    return (int) config.accuracyLevel;
                })
            )
            .then(Commands.literal("reload").executes(ctx -> { loadConfig(); ctx.getSource().sendSuccess(() -> Component.literal("§6[BedrockSkeleton]§r 配置已重载"), true); return 1; }))
            .then(Commands.literal("debug").executes(ctx -> { config.showDebugMessages = !config.showDebugMessages; ctx.getSource().sendSuccess(() -> Component.literal("§6[BedrockSkeleton]§r 调试模式: §e" + (config.showDebugMessages ? "开启" : "关闭")), true); return config.showDebugMessages ? 1 : 0; }))
        );
    }

    private void loadConfig() {
        try { config = AccuracyConfig.load(Path.of("config", "bedrock-skeleton.json")); }
        catch (Exception e) { config = new AccuracyConfig(); }
        BedrockSkeletonCore.init(config);
    }

    private void saveConfig() {
        try { config.save(Path.of("config", "bedrock-skeleton.json")); }
        catch (Exception e) { System.err.println("[BedrockSkeleton] Failed to save config: " + e.getMessage()); }
    }

    private void onServerStopped(ServerStoppedEvent event) {
        saveConfig();
    }
}
