package com.bedrockskeleton;

import com.bedrockskeleton.platform.PlatformConfig;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Common.MOD_ID)
public class BedrockSkeletonNeoForge {
    public static final Logger LOGGER = LoggerFactory.getLogger("bedrockskeleton");

    public BedrockSkeletonNeoForge() {
    }

    @SubscribeEvent
    public void setup(FMLCommonSetupEvent event) {
        Common.config = new PlatformConfig();
        LOGGER.info("BedrockSkeleton initialized on NeoForge.");
    }
}