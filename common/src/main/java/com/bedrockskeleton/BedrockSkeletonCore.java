package com.bedrockskeleton;

import com.bedrockskeleton.config.AccuracyConfig;

public class BedrockSkeletonCore {
    public static final String MOD_ID = "bedrockskeleton";
    public static final String MOD_NAME = "Bedrock Skeleton";

    private static AccuracyConfig config;
    private static boolean initialized = false;

    public static void init(AccuracyConfig configData) {
        if (initialized) return;
        config = configData;
        initialized = true;
    }

    public static AccuracyConfig getConfig() {
        if (config == null) {
            config = new AccuracyConfig();
        }
        return config;
    }

    public static float getAimYawOffset(float currentYaw, double targetX, double targetY, double targetZ, float currentPitch) {
        if (!initialized || getConfig().accuracyLevel <= 0f) {
            return currentYaw;
        }

        double multiplier = getConfig().accuracyLevel / 2.0;
        double reductionFactor = 1.0 - (multiplier * 0.5);

        double offsetX = targetX * reductionFactor;
        double offsetZ = targetZ * reductionFactor;

        double d0 = targetX - offsetX;
        double d1 = targetZ - offsetZ;
        double angle = Math.atan2(d1, d0);

        float baseAccuracy = 0.017453292F;
        float maxOffset = baseAccuracy * (float)(2.0 - getConfig().accuracyLevel) * 1.5f;

        double sin = Math.sin(angle);
        double cos = Math.cos(angle);
        double dx = d0 * cos - d1 * sin;
        double dz = d0 * sin + d1 * cos;

        return currentYaw + (float)(Math.atan2(dz, dx) * maxOffset);
    }

    public static float getAimPitchOffset(float currentPitch, double targetX, double targetY, double targetZ, float entityHeight) {
        if (!initialized || getConfig().accuracyLevel <= 0f) {
            return currentPitch;
        }

        double multiplier = getConfig().accuracyLevel / 2.0;
        double reductionFactor = 1.0 - (multiplier * 0.5);

        double adjustedY = targetY + entityHeight * 0.5;
        double dx = (targetX * reductionFactor);
        double dy = (adjustedY * reductionFactor);
        double dz = (targetZ * reductionFactor);

        double distH = Math.sqrt(dx * dx + dz * dz);
        float pitchOffset = (float)(Math.atan2(dy, distH));

        float baseAccuracy = 0.017453292F;
        float maxPitchOffset = baseAccuracy * (float)(2.0 - getConfig().accuracyLevel) * 1.0f;

        return currentPitch + (pitchOffset * maxPitchOffset);
    }
}