package com.bedrockskeleton.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AccuracyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public float accuracyLevel = 1.0f;
    public boolean showDebugMessages = false;
    public boolean enableLeadPrediction = true;
    public float predictionStrength = 0.8f;
    public boolean enableGravityCompensation = true;
    public float arrowGravity = 0.03f;
    public float arrowDrag = 0.99f;
    public Map<String, Float> mobTypeAccuracy = new HashMap<>();

    public AccuracyConfig() {
        initMobDefaults();
    }

    private void initMobDefaults() {
        mobTypeAccuracy.putIfAbsent("skeleton", 2.0f);
        mobTypeAccuracy.putIfAbsent("stray", 2.0f);
        mobTypeAccuracy.putIfAbsent("pillager", 1.5f);
        mobTypeAccuracy.putIfAbsent("illusioner", 2.0f);
        mobTypeAccuracy.putIfAbsent("bogged", 2.0f);
    }

    public void setAccuracy(float level) {
        this.accuracyLevel = Math.max(0f, Math.min(2f, level));
    }

    public void setMobAccuracy(String mobType, float level) {
        mobTypeAccuracy.put(mobType.toLowerCase(Locale.ROOT), Math.max(0f, Math.min(2f, level)));
    }

    public float getAccuracy(String mobType) {
        Float specific = mobTypeAccuracy.get(mobType.toLowerCase(Locale.ROOT));
        if (specific != null) return specific;
        return accuracyLevel;
    }

    public void save(Path configPath) throws IOException {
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
            if (loaded.mobTypeAccuracy == null) {
                loaded.mobTypeAccuracy = new HashMap<>();
            }
            loaded.initMobDefaults();
            if (loaded.arrowGravity <= 0f) loaded.arrowGravity = 0.03f;
            if (loaded.arrowDrag <= 0f) loaded.arrowDrag = 0.99f;
            return loaded;
        }
    }
}
