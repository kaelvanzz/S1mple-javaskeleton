package com.bedrockskeleton.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class PlatformConfig {
    private static final com.google.gson.Gson GSON = new com.google.gson.GsonBuilder().setPrettyPrinting().create();

    public float accuracyLevel = 0f;
    public boolean showDebugMessages = false;
    public boolean enableLeadPrediction = true;
    public boolean enableGravityCompensation = true;
    public float predictionStrength = 0.8f;
    public Map<String, Float> mobTypeAccuracy = new HashMap<>();

    public PlatformConfig() {
        mobTypeAccuracy.put("skeleton", 0f);
        mobTypeAccuracy.put("stray", 0f);
        mobTypeAccuracy.put("pillager", 0f);
        mobTypeAccuracy.put("illusioner", 0f);
        mobTypeAccuracy.put("vex", 0f);
        mobTypeAccuracy.put("evoker", 0f);
        mobTypeAccuracy.put("witch", 0f);
        mobTypeAccuracy.put("ender_mite", 0f);
        mobTypeAccuracy.put("phantom", 0f);
        mobTypeAccuracy.put("hoglin", 0f);
        mobTypeAccuracy.put("zoglin", 0f);
        mobTypeAccuracy.put("piglin", 0f);
        mobTypeAccuracy.put("piglin_brute", 0f);
    }

    public void setAccuracy(float level) {
        this.accuracyLevel = Math.max(0f, Math.min(2f, level));
        for (Map.Entry<String, Float> entry : mobTypeAccuracy.entrySet()) {
            entry.setValue(this.accuracyLevel);
        }
    }

    public void setMobAccuracy(String mobType, float level) {
        mobTypeAccuracy.put(mobType.toLowerCase(), Math.max(0f, Math.min(2f, level)));
    }

    public float getAccuracy(String mobType) {
        return mobTypeAccuracy.getOrDefault(mobType.toLowerCase(), accuracyLevel);
    }

    public void save(Path configPath) throws IOException {
        try (java.io.Writer writer = Files.newBufferedWriter(configPath)) {
            GSON.toJson(this, writer);
        }
    }

    public static PlatformConfig load(Path configPath) throws IOException {
        if (!Files.exists(configPath)) {
            PlatformConfig config = new PlatformConfig();
            config.save(configPath);
            return config;
        }
        try (java.io.Reader reader = Files.newBufferedReader(configPath)) {
            return GSON.fromJson(reader, PlatformConfig.class);
        }
    }
}