package com.bedrockskeleton.quilt;

import com.bedrockskeleton.platform.PlatformConfig;
import com.bedrockskeleton.platform.PlatformInit;
import com.mojang.brigadier.CommandDispatcher;
import net.quiltmc.loader.api.ModContainer;
import net.quiltmc.loader.api.entrypoint.Entrypoint;
import net.quiltmc.qsl.base.api.entrypoint.ModInitializer;
import net.quiltmc.qsl.command.api.QuiltCommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;

public class BedrockSkeletonQuilt implements ModInitializer {
    private static PlatformConfig config;

    @Override
    public void onInitialize(ModContainer mod) {
        loadConfig();
        PlatformInit.init(config);

        QuiltCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("brsk")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("accuracy")
                    .then(Commands.argument("level", net.minecraft.commands.arguments.FloatArgumentType.floatArg(0f, 2f))
                        .executes(ctx -> {
                            float level = net.minecraft.commands.arguments.FloatArgumentType.getFloat(ctx, "level");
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
        });
    }

    private void loadConfig() {
        try { config = PlatformConfig.load(mod.configDir().resolve("bedrock-skeleton.json")); } catch (Exception e) { config = new PlatformConfig(); }
    }

    private void saveConfig() {
        try { config.save(mod.configDir().resolve("bedrock-skeleton.json")); } catch (Exception e) { System.err.println("[BedrockSkeleton] Failed to save config"); }
    }
}