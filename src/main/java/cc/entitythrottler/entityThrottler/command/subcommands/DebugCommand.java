package cc.entitythrottler.entityThrottler.command.subcommands;

import cc.entitythrottler.entityThrottler.command.SubCommand;
import cc.entitythrottler.entityThrottler.manager.ChunkMonitoringManager;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.List;

public class DebugCommand implements SubCommand {

    private final ChunkMonitoringManager monitoringManager;

    public DebugCommand(ChunkMonitoringManager monitoringManager) {
        this.monitoringManager = monitoringManager;
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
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
            sender.sendMessage(ChatColor.GRAY + "Status: " + (isOverloaded ? ChatColor.RED + "Overloaded" : ChatColor.GREEN + "Normal"));
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid chunk key. Must be a valid numerical long.");
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }

    @Override
    public String getName() {
        return "debug";
    }

    @Override
    public String getPermission() {
        return "entitythrottler.admin";
    }
}