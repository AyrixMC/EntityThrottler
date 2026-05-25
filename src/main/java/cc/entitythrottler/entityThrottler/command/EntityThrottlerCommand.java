package cc.entitythrottler.entityThrottler.command;

import cc.entitythrottler.entityThrottler.EntityThrottler;
import cc.entitythrottler.entityThrottler.config.ConfigurationManager;
import cc.entitythrottler.entityThrottler.manager.ChunkMonitoringManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EntityThrottlerCommand implements CommandExecutor, TabCompleter {

    private final EntityThrottler plugin;
    private final ConfigurationManager configManager;
    private final ChunkMonitoringManager monitoringManager;

    public EntityThrottlerCommand(EntityThrottler plugin, ConfigurationManager configManager, ChunkMonitoringManager monitoringManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.monitoringManager = monitoringManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("entitythrottler.admin")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + "Usage: /cemanager <reload|status|debug>");
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload":
                handleReload(sender);
                break;
            case "status":
                handleStatus(sender);
                break;
            case "debug":
                handleDebug(sender, args);
                break;
            default:
                sender.sendMessage(ChatColor.RED + "Unknown subcommand. Usage: /cemanager <reload|status|debug>");
                break;
        }

        return true;
    }

    private void handleReload(CommandSender sender) {
        configManager.loadConfiguration();
        monitoringManager.startMonitoring();
        sender.sendMessage(ChatColor.GREEN + "EntityThrottler configuration reloaded successfully.");
    }

    private void handleStatus(CommandSender sender) {
        int overloadedCount = monitoringManager.getOverloadedChunkCount();
        int threshold = configManager.getChunkEntityThreshold();

        sender.sendMessage(ChatColor.AQUA + "" + ChatColor.BOLD + "EntityThrottler Status");
        sender.sendMessage("");
        sender.sendMessage(ChatColor.GRAY + "System Status: " + ChatColor.GREEN + "Active");
        sender.sendMessage(ChatColor.GRAY + "Entity Threshold: " + ChatColor.YELLOW + threshold);
        sender.sendMessage(ChatColor.GRAY + "Overloaded Chunks: " + (overloadedCount > 0 ? ChatColor.RED : ChatColor.GREEN) + overloadedCount);
    }

    private void handleDebug(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /cemanager debug <chunk-key>");
            return;
        }

        try {
            long chunkKey = Long.parseLong(args[1]);
            int entityCount = monitoringManager.getEntityCount(chunkKey);
            boolean isOverloaded = monitoringManager.isChunkOverloaded(chunkKey);

            sender.sendMessage(ChatColor.AQUA + "Chunk Debug: " + ChatColor.WHITE + chunkKey);
            sender.sendMessage(ChatColor.GRAY + "Entity Count: " + ChatColor.YELLOW + entityCount);
            sender.sendMessage(ChatColor.GRAY + "Status: " + (isOverloaded ? ChatColor.RED + "OVERLOADED" : ChatColor.GREEN + "NORMAL"));
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid chunk key. Must be a valid numerical long.");
        }
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("entitythrottler.admin")) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
            List<String> suggestions = new ArrayList<>();
            String[] subCommands = {"reload", "status", "debug"};
            for (String sub : subCommands) {
                if (sub.startsWith(args[0].toLowerCase())) {
                    suggestions.add(sub);
                }
            }
            return suggestions;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("debug")) {
            return Collections.emptyList();
        }

        return Collections.emptyList();
    }
}