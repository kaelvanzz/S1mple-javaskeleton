package com.bedrockskeleton.forge;

import com.bedrockskeleton.platform.PlatformConfig;
import com.bedrockskeleton.platform.PlatformInit;
import com.mojang.brigadier.CommandDispatcher;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;

@Mod("bedrockskeleton")
public class BedrockSkeletonForge {

    private static PlatformConfig config;
    public static final String MODID = "bedrockskeleton";

    public BedrockSkeletonForge() {
        FMLClientSetupEvent.EVENT.register(this::onClientSetup);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        loadConfig();
        PlatformInit.init(config);

        event.enqueueWork(() -> {
            RegisterClientCommandsEvent.EVENT.register(this::onRegisterCommands);
        });
    }

    private void onRegisterCommands(RegisterClientCommandsEvent event) {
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

    private void loadConfig() {
        Path configPath = Path.of("config", "bedrock-skeleton.json");
        try {
            config = PlatformConfig.load(configPath);
        } catch (Exception e) {
            config = new PlatformConfig();
        }
    }

    private void saveConfig() {
        Path configPath = Path.of("config", "bedrock-skeleton.json");
        try {
            config.save(configPath);
        } catch (Exception e) {
            System.err.println("[BedrockSkeleton] Failed to save config: " + e.getMessage());
        }
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppedEvent event) {
        saveConfig();
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class RegistryEvents {
    }
}