package cc.entitythrottler.entityThrottler.command.subcommands;

import cc.entitythrottler.entityThrottler.command.SubCommand;
import cc.entitythrottler.entityThrottler.manager.ChunkMonitoringManager;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.List;

public class StatusCommand implements SubCommand {

    private final ChunkMonitoringManager chunkMonitoringManager;

    public StatusCommand(ChunkMonitoringManager chunkMonitoringManager) {
        this.chunkMonitoringManager = chunkMonitoringManager;
    }

    @Override
    public String getName() {
        return "status";
    }

    @Override
    public String getPermission() {
        return "entitythrottler.admin";
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        int overloadedChunks = chunkMonitoringManager.getOverloadedChunkCount();
        sender.sendMessage("§aEntityThrottler Status:");
        sender.sendMessage("§7Overloaded Chunks: §e" + overloadedChunks);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }
}