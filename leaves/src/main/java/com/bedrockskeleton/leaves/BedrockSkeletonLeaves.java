package com.bedrockskeleton.leaves;

import com.bedrockskeleton.BedrockSkeletonCore;
import com.bedrockskeleton.config.AccuracyConfig;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BedrockSkeletonLeaves extends JavaPlugin {

    private static BedrockSkeletonLeaves instance;
    private Path configPath;
    private AccuracyConfig config;

    @Override
    public void onEnable() {
        instance = this;
        configPath = getDataFolder().toPath().resolve("config.json");
        loadConfig();

        getCommand("brsk").setExecutor(new BrskCommandHandler());
        getCommand("brsk").setTabCompleter(new BrskTabCompleter());

        getServer().getPluginManager().registerEvents(new BrskEventListener(this), this);
        getLogger().info("BedrockSkeleton-Leaves enabled for " + getServer().getMinecraftVersion());
    }

    @Override
    public void onDisable() {
        saveConfig();
    }

    public void loadConfig() {
        try {
            config = AccuracyConfig.load(configPath);
        } catch (IOException e) {
            config = new AccuracyConfig();
            saveConfig();
        }
        BedrockSkeletonCore.init(config);
    }

    public void saveConfig() {
        try {
            Files.createDirectories(getDataFolder().toPath());
            config.save(configPath);
        } catch (IOException e) {
            getLogger().warning("Failed to save config: " + e.getMessage());
        }
    }

    public AccuracyConfig getAccuracyConfig() {
        return config;
    }

    public void reloadAccuracyConfig() {
        loadConfig();
        getLogger().info("Config reloaded - accuracy: " + config.accuracyLevel);
    }

    public static BedrockSkeletonLeaves getInstance() {
        return instance;
    }
}
