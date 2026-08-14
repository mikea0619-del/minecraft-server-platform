package com.mcp.plugin;

import com.mcp.plugin.commands.McpCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Entry point for the plugin. Paper instantiates this class once and calls
 * onEnable() when the server starts (or the plugin is loaded), and onDisable()
 * when the server stops (or the plugin is unloaded).
 */
public class McpPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        // Wire up the /mcp command to its handler.
        // getCommand() reads the name from plugin.yml, so they must match exactly.
        McpCommand mcpCommand = new McpCommand(this);
        getCommand("mcp").setExecutor(mcpCommand);
        getCommand("mcp").setTabCompleter(mcpCommand);

        getLogger().info("Minecraft Control Plane agent enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("Minecraft Control Plane agent disabled.");
    }
}
