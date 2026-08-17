package com.mcp.plugin.metrics;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class MetricsCollector {
    private final JavaPlugin plugin;
    private final long startTimeMillis;

    public MetricsCollector(JavaPlugin plugin) {
        this.plugin = plugin;
        this.startTimeMillis = System.currentTimeMillis();
    }

    public ServerMetrics collect() {
        int online = Bukkit.getOnlinePlayers().size();
        int max = Bukkit.getMaxPlayers();
        int version = Bukkit.getBukkitVersion().hashCode(); // Using hash code for simplicity
        long uptimeMillis = System.currentTimeMillis() - startTimeMillis;
        long memoryUsedMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
        long memoryMaxMb = Runtime.getRuntime().maxMemory() / (1024 * 1024);
        double tps = readTps();

        return new ServerMetrics(online, max, String.valueOf(version), 
        uptimeMillis, memoryUsedMb, memoryMaxMb, tps);
    }

    private double readTps() {
        try {
            return Bukkit.getTPS()[0]; // Get the 1-minute average TPS
        } catch (Exception e) {
            plugin.getLogger().warning("Bukkit.getTPS() unavailable — is this really running on Paper?");
            return -1;
        }
    }
}
