package com.bedrockskeleton.fabric;

import com.bedrockskeleton.Common;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BedrockSkeletonFabric implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("bedrockskeleton");

    @Override
    public void onInitialize() {
        Common.init();
        LOGGER.info("BedrockSkeleton initialized on Fabric.");
    }
}