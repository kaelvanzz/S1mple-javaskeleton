package com.bedrockskeleton.fabric;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

public class BedrockSkeletonFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AccuracyConfig config = BedrockSkeletonFabric.getConfig();
        BedrockSkeletonCore.init(config);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            BedrockSkeletonFabric.AccuracyCommand.register(dispatcher);
        });
    }
}