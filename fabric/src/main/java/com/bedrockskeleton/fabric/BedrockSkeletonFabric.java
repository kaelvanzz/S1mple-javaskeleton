package com.bedrockskeleton.fabric;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import com.bedrockskeleton.fabric.ai.BedrockBowAttackGoal;
import com.bedrockskeleton.fabric.mixin.MobGoalSelectorAccessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;

import java.nio.file.Path;

public final class BedrockSkeletonFabric implements ModInitializer {
    private static AccuracyConfig config;
    private static Path configPath;

    // Bedrock-style bow goal is installed above the vanilla bow goal (priority 4)
    // so it wins the MOVE/LOOK flags without removing vanilla; toggling off just
    // drops it again.
    private static final int BEDROCK_GOAL_PRIORITY = 3;
    private static final double BEDROCK_MOVE_SPEED = 1.0;
    private static final int BEDROCK_ATTACK_INTERVAL = 20;
    private static final float BEDROCK_ATTACK_RADIUS = 15.0F;

    @Override
    public void onInitialize() {
        configPath = FabricLoader.getInstance().getConfigDir().resolve("bedrock-skeleton.json");
        loadConfig();

        // Fabric API entity-load hook: swap the skeleton's ranged-attack AI based on the toggle.
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof AbstractSkeleton skeleton) {
                refreshSkeletonAi(skeleton);
            }
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("brsk")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .then(Commands.literal("accuracy")
                                .then(Commands.literal("on")
                                        .executes(context -> {
                                            config.enabled = true;
                                            config.setAccuracy(2.0f);
                                            saveConfig();
                                            refreshLoadedSkeletons(context.getSource().getServer());
                                            context.getSource().sendSuccess(() -> Component.literal(
                                                    "[BedrockSkeleton] accuracy = on (Bedrock-like AI)"), true);
                                            return 1;
                                        }))
                                .then(Commands.literal("off")
                                        .executes(context -> {
                                            config.setAccuracy(0.0f);
                                            saveConfig();
                                            refreshLoadedSkeletons(context.getSource().getServer());
                                            context.getSource().sendSuccess(() -> Component.literal(
                                                    "[BedrockSkeleton] accuracy = off (vanilla Java AI)"), true);
                                            return 1;
                                        }))
                                .executes(context -> {
                                    boolean on = config.enabled && config.accuracyLevel > 0f;
                                    context.getSource().sendSuccess(() -> Component.literal(
                                            "[BedrockSkeleton] accuracy = " + (on ? "on (Bedrock-like AI)" : "off (vanilla Java AI)")), false);
                                    return 1;
                                }))
                        .then(Commands.literal("reload").executes(context -> {
                            loadConfig();
                            refreshLoadedSkeletons(context.getSource().getServer());
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "[BedrockSkeleton] config reloaded"), true);
                            return 1;
                        }))));
    }

    /**
     * Install or drop the Bedrock-style bow goal on one skeleton to match the current toggle.
     * Idempotent: always removes our previously-added goal first, then re-adds when "on".
     * The vanilla bow goal is never touched, so "off" cleanly restores vanilla behaviour.
     */
    private static void refreshSkeletonAi(AbstractSkeleton skeleton) {
        if (config == null) {
            return;
        }
        GoalSelector selector = ((MobGoalSelectorAccessor) (Object) skeleton).bedrockSkeleton$getGoalSelector();
        selector.removeAllGoals(goal -> goal instanceof BedrockBowAttackGoal);
        if (isBedrockOn(skeleton)) {
            selector.addGoal(BEDROCK_GOAL_PRIORITY, new BedrockBowAttackGoal(
                    skeleton, BEDROCK_MOVE_SPEED, BEDROCK_ATTACK_INTERVAL, BEDROCK_ATTACK_RADIUS));
        }
    }

    private static boolean isBedrockOn(AbstractSkeleton skeleton) {
        if (config == null || !config.enabled) {
            return false;
        }
        var key = BuiltInRegistries.ENTITY_TYPE.getKey(skeleton.getType());
        String type = key != null ? key.getPath() : "skeleton";
        return BedrockSkeletonCore.isRangedMob(type) && config.getAccuracy(type) > 0f;
    }

    /** Re-apply the toggle to every already-loaded skeleton so /brsk takes effect immediately. */
    private static void refreshLoadedSkeletons(MinecraftServer server) {
        if (server == null) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof AbstractSkeleton skeleton) {
                    refreshSkeletonAi(skeleton);
                }
            }
        }
    }

    private static void loadConfig() {
        try {
            config = AccuracyConfig.load(configPath);
        } catch (Exception e) {
            config = new AccuracyConfig();
            saveConfig();
        }
        BedrockSkeletonCore.init(config);
    }

    private static void saveConfig() {
        try {
            config.save(configPath);
        } catch (Exception e) {
            System.err.println("[BedrockSkeleton] Failed to save config: " + e.getMessage());
        }
    }
}
