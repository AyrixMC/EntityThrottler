package cc.entitythrottler.entityThrottler.command.subcommands;

import cc.entitythrottler.entityThrottler.command.SubCommand;
import cc.entitythrottler.entityThrottler.config.ConfigurationManager;
import cc.entitythrottler.entityThrottler.manager.ChunkMonitoringManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.List;

public class ReloadCommand implements SubCommand {

    private final ConfigurationManager configManager;
    private final ChunkMonitoringManager monitoringManager;

    public ReloadCommand(ConfigurationManager configManager, ChunkMonitoringManager monitoringManager) {
        this.configManager = configManager;
        this.monitoringManager = monitoringManager;
    }

    @Override
    public String getName() {
        return "reload";
    }

    @Override
    public String getPermission() {
        return "entitythrottler.admin";
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        try {
            configManager.loadConfiguration();
            monitoringManager.stopMonitoring();
            monitoringManager.startMonitoring();
            sender.sendMessage(ChatColor.GREEN + "EntityThrottler reloaded successfully.");
        } catch (Exception e) {
            sender.sendMessage(ChatColor.RED + "Reload failed! Check console for errors.");
            e.printStackTrace();
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }
}