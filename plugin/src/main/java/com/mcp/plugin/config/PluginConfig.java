package com.mcp.plugin.config;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Thin wrapper around Bukkit's built-in config.yml handling.
 *
 * Right now there's nothing to configure. This exists so that when Week 3
 * needs a backend URL and an API key, there's already a clear place for it —
 * callers ask PluginConfig for values instead of reading FileConfiguration
 * directly scattered across the codebase.
 */
public class PluginConfig {

    private final JavaPlugin plugin;

    public PluginConfig(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig(); // copies config.yml from resources/ on first run, no-ops after
    }

    public String getBackendUrl() {
        return plugin.getConfig().getString("backend.url", "http://localhost:8000");
    }

    public String getApiKey() {
        return plugin.getConfig().getString("backend.api-key", "");
    }

    public int getHeartbeatIntervalSeconds() {
        return plugin.getConfig().getInt("backend.heartbeat-interval-seconds", 10);
    }
}