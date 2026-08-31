package com.bedrockskeleton.bukkit;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public class BedrockSkeletonPlugin extends JavaPlugin {

    private static BedrockSkeletonPlugin instance;
    private Path configPath;
    private AccuracyConfig config;

    @Override
    public void onEnable() {
        instance = this;
        configPath = getDataFolder().toPath().resolve("config.json");
        loadAccuracyConfig();

        var command = Objects.requireNonNull(getCommand("brsk"));
        CommandHandler handler = new CommandHandler(this);
        command.setExecutor(handler);
        command.setTabCompleter(handler);

        getServer().getPluginManager().registerEvents(new EventListener(this), this);
        getLogger().info("BedrockSkeleton enabled (accuracy=" + config.accuracyLevel + ")");
    }

    @Override
    public void onDisable() {
        saveAccuracyConfig();
        instance = null;
    }

    public void loadAccuracyConfig() {
        try {
            config = AccuracyConfig.load(configPath);
        } catch (IOException e) {
            getLogger().warning("Failed to load config, using defaults: " + e.getMessage());
            config = new AccuracyConfig();
            saveAccuracyConfig();
        }
        BedrockSkeletonCore.init(config);
    }

    public void saveAccuracyConfig() {
        try {
            config.save(configPath);
        } catch (IOException e) {
            getLogger().warning("Failed to save config: " + e.getMessage());
        }
    }

    public AccuracyConfig getAccuracyConfig() {
        return config;
    }

    public static BedrockSkeletonPlugin getInstance() {
        return instance;
    }
}
