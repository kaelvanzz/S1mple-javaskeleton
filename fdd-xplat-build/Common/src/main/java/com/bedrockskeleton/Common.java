package com.bedrockskeleton;

import com.bedrockskeleton.platform.PlatformConfig;

public class Common {
    public static final String MOD_ID = "bedrockskeleton";
    public static final String MOD_NAME = "Bedrock Skeleton";

    public static PlatformConfig config;

    public static void init() {
        config = new PlatformConfig();
    }

    public static PlatformConfig getConfig() {
        return config;
    }
}