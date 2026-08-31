package com.bedrockskeleton.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AccuracyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enabled = true;
    public boolean showDebugMessages = false;
    public float accuracyLevel = 2.0f;
    public boolean enableGravityCompensation = true;
    public boolean enableLeadPrediction = true;
    public float predictionStrength = 1.0f;
    public Map<String, Float> mobAccuracy = new ConcurrentHashMap<>();

    public AccuracyConfig() {
        mobAccuracy.put("skeleton", 2.0f);
        mobAccuracy.put("stray", 2.0f);
        mobAccuracy.put("bogged", 2.0f);
        mobAccuracy.put("wither_skeleton", 2.0f);
        mobAccuracy.put("illusioner", 2.0f);
        mobAccuracy.put("pillager", 1.6f);
    }

    public float getAccuracy(String entityType) {
        if (entityType != null) {
            Float mobLevel = mobAccuracy.get(entityType.toLowerCase());
            if (mobLevel != null) return clamp(mobLevel);
        }
        return clamp(accuracyLevel);
    }

    public void setAccuracy(float level) {
        this.accuracyLevel = clamp(level);
        for (String key : mobAccuracy.keySet()) {
            mobAccuracy.put(key, this.accuracyLevel);
        }
    }

    public void setMobAccuracy(String entityType, float level) {
        mobAccuracy.put(entityType.toLowerCase(), clamp(level));
    }

    public static float clamp(float level) {
        return Math.max(0f, Math.min(2f, level));
    }

    public void save(Path configPath) throws IOException {
        Files.createDirectories(configPath.getParent());
        try (Writer writer = Files.newBufferedWriter(configPath)) {
            GSON.toJson(this, writer);
        }
    }

    public static AccuracyConfig load(Path configPath) throws IOException {
        if (!Files.exists(configPath)) {
            AccuracyConfig config = new AccuracyConfig();
            config.save(configPath);
            return config;
        }
        try (Reader reader = Files.newBufferedReader(configPath)) {
            AccuracyConfig loaded = GSON.fromJson(reader, AccuracyConfig.class);
            if (loaded == null) return new AccuracyConfig();
            if (loaded.mobAccuracy == null) {
                loaded.mobAccuracy = new ConcurrentHashMap<>();
            } else {
                loaded.mobAccuracy = new ConcurrentHashMap<>(loaded.mobAccuracy);
            }
            loaded.accuracyLevel = clamp(loaded.accuracyLevel);
            loaded.predictionStrength = Math.max(0f, Math.min(2f, loaded.predictionStrength));
            return loaded;
        }
    }
}
