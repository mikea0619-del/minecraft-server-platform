package com.mcp.plugin.metrics;

public record ServerMetrics (
    int onlinePlayers,
    int maxPlayers,
    String version,
    long uptimeMillis,
    long memoryUsedMb,
    long memoryMaxMb,
    double tps
) {
    public String formattedUptime() {
        long totalSeconds = uptimeMillis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%dh %dm %ds", hours, minutes, seconds);
    }
}
