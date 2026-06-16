package com.bedrockskeleton.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class AccuracyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public float accuracyLevel = 0f;
    public boolean showDebugMessages = false;
    public Map<String, Float> mobTypeAccuracy = new HashMap<>();

    public AccuracyConfig() {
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
        JsonObject json = new JsonObject();
        json.addProperty("accuracyLevel", accuracyLevel);
        json.addProperty("showDebugMessages", showDebugMessages);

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
            return GSON.fromJson(reader, AccuracyConfig.class);
        }
    }
}