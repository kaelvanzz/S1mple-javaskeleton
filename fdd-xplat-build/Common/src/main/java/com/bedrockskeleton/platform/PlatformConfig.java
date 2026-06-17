package com.bedrockskeleton.platform;

import java.util.HashMap;
import java.util.Map;

public class PlatformConfig {
    public float accuracyLevel = 0f;
    public boolean showDebugMessages = false;
    public boolean enableLeadPrediction = true;
    public float predictionStrength = 0.8f;
    public Map<String, Float> mobTypeAccuracy = new HashMap<>();

    public PlatformConfig() {
        setAccuracy(0f);
    }

    public void setAccuracy(float level) {
        this.accuracyLevel = Math.max(0f, Math.min(2f, level));
        for (Map.Entry<String, Float> entry : mobTypeAccuracy.entrySet()) {
            entry.setValue(this.accuracyLevel);
        }
    }

    public float getAccuracy(String mobType) {
        return mobTypeAccuracy.getOrDefault(mobType.toLowerCase(), accuracyLevel);
    }
}