package com.bedrockskeleton.platform;

import java.nio.file.Path;

public class PlatformInit {
    private static PlatformConfig config;
    private static boolean initialized = false;

    public static void init(PlatformConfig configData) {
        if (initialized) return;
        config = configData;
        initialized = true;
    }

    public static PlatformConfig getConfig() {
        if (config == null) {
            config = new PlatformConfig();
        }
        return config;
    }

    public static void load(Path configPath) {
        try {
            config = PlatformConfig.load(configPath);
        } catch (Exception e) {
            config = new PlatformConfig();
        }
        init(config);
    }

    public static boolean isInitialized() {
        return initialized;
    }
}