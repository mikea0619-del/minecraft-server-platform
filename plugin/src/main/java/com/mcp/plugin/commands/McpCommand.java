package com.mcp.plugin.commands;

import com.mcp.plugin.metrics.MetricsCollector;
import com.mcp.plugin.metrics.ServerMetrics;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Handles everything under /mcp.
 *
 * This class's only job is: parse the subcommand, ask a service for data,
 * format a response. It does NOT talk to the Bukkit/Paper API directly for
 * metrics anymore — that's MetricsCollector's job. This separation is what
 * lets the same MetricsCollector be reused later by a scheduled task that
 * POSTs to the backend, without duplicating any Bukkit calls.
 */
public class McpCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList("status", "stats", "ping");

    private final MetricsCollector metricsCollector;

    public McpCommand(MetricsCollector metricsCollector) {
        this.metricsCollector = metricsCollector;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "Usage: /mcp <status|stats|ping>");
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "status" -> handleStatus(sender);
            case "ping" -> sender.sendMessage(ChatColor.GREEN + "pong");
            case "stats" -> sender.sendMessage(ChatColor.YELLOW + "Player stats aren't wired up yet — that's a later phase.");
            default -> sender.sendMessage(ChatColor.RED + "Unknown subcommand. Try /mcp status");
        }

        return true;
    }

    private void handleStatus(CommandSender sender) {
        ServerMetrics metrics = metricsCollector.collect();

        sender.sendMessage(ChatColor.AQUA + "Minecraft Control Plane");
        sender.sendMessage(ChatColor.GRAY + "------------------------");
        sender.sendMessage(ChatColor.WHITE + "Players: " + ChatColor.GREEN + metrics.onlinePlayers() + "/" + metrics.maxPlayers());
        sender.sendMessage(ChatColor.WHITE + "TPS:     " + tpsColor(metrics.tps()) + String.format("%.2f", metrics.tps()));
        sender.sendMessage(ChatColor.WHITE + "Memory:  " + ChatColor.GREEN + metrics.memoryUsedMb() + "MB / " + metrics.memoryMaxMb() + "MB");
        sender.sendMessage(ChatColor.WHITE + "Uptime:  " + ChatColor.GREEN + metrics.formattedUptime());
        sender.sendMessage(ChatColor.WHITE + "Version: " + ChatColor.GREEN + metrics.version());
    }

    private ChatColor tpsColor(double tps) {
        if (tps >= 19.0) return ChatColor.GREEN;
        if (tps >= 15.0) return ChatColor.YELLOW;
        return ChatColor.RED;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> matches = new ArrayList<>();
            for (String sub : SUBCOMMANDS) {
                if (sub.startsWith(args[0].toLowerCase())) {
                    matches.add(sub);
                }
            }
            return matches;
        }
        return new ArrayList<>();
    }
}