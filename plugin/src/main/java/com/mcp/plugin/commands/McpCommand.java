package com.mcp.plugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Handles everything under /mcp.
 *
 * CommandExecutor.onCommand() is called every time someone runs /mcp ...
 * TabCompleter.onTabComplete() controls what shows up when they press Tab.
 */
public class McpCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList("status", "stats", "ping");

    private final JavaPlugin plugin;

    public McpCommand(JavaPlugin plugin) {
        this.plugin = plugin;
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
        int online = Bukkit.getOnlinePlayers().size();
        int max = Bukkit.getMaxPlayers();

        // Paper exposes recent TPS (ticks per second) samples: [1m, 5m, 15m] averages.
        // 20.0 is a perfectly healthy server; numbers noticeably below that mean it's struggling.
        double tps1m;
        try {
            tps1m = Bukkit.getTPS()[0];
        } catch (NoSuchMethodError e) {
            tps1m = -1; // older API fallback, shouldn't happen on Paper 1.21
        }

        String serverName = Bukkit.getServer().getName();
        String version = Bukkit.getBukkitVersion();

        sender.sendMessage(ChatColor.AQUA + "Minecraft Control Plane");
        sender.sendMessage(ChatColor.GRAY + "------------------------");
        sender.sendMessage(ChatColor.WHITE + "Server:  " + ChatColor.GREEN + serverName);
        sender.sendMessage(ChatColor.WHITE + "Players: " + ChatColor.GREEN + online + "/" + max);
        sender.sendMessage(ChatColor.WHITE + "TPS:     " + tpsColor(tps1m) + String.format("%.2f", tps1m));
        sender.sendMessage(ChatColor.WHITE + "Version: " + ChatColor.GREEN + version);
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
