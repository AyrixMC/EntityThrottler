package cc.entitythrottler.entityThrottler.command;

import cc.entitythrottler.entityThrottler.command.subcommands.DebugCommand;
import cc.entitythrottler.entityThrottler.command.subcommands.ReloadCommand;
import cc.entitythrottler.entityThrottler.command.subcommands.StatusCommand;
import cc.entitythrottler.entityThrottler.config.ConfigurationManager;
import cc.entitythrottler.entityThrottler.manager.ChunkMonitoringManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CommandManager implements CommandExecutor, TabCompleter {

    private final Map<String, SubCommand> subCommands = new ConcurrentHashMap<>();

    public CommandManager(org.bukkit.plugin.java.JavaPlugin plugin, ConfigurationManager configurationManager, ChunkMonitoringManager chunkMonitoringManager) {
        registerSubCommand(new ReloadCommand(configurationManager, chunkMonitoringManager));
        registerSubCommand(new StatusCommand(chunkMonitoringManager));
        registerSubCommand(new DebugCommand(chunkMonitoringManager));
    }

    private void registerSubCommand(SubCommand subCommand) {
        subCommands.put(subCommand.getName().toLowerCase(), subCommand);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§cUsage: /cemanager <reload|status|debug>");
            return true;
        }

        SubCommand subCommand = subCommands.get(args[0].toLowerCase());

        if (subCommand == null) {
            sender.sendMessage("§cUnknown subcommand.");
            return true;
        }

        if (!sender.hasPermission(subCommand.getPermission())) {
            sender.sendMessage("§cYou do not have permission to execute this command.");
            return true;
        }

        subCommand.execute(sender, args);
        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            for (SubCommand subCommand : subCommands.values()) {
                if (sender.hasPermission(subCommand.getPermission()) && subCommand.getName().toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(subCommand.getName());
                }
            }
            return completions;
        }

        SubCommand subCommand = subCommands.get(args[0].toLowerCase());
        if (subCommand != null && sender.hasPermission(subCommand.getPermission())) {
            return subCommand.tabComplete(sender, args);
        }

        return completions;
    }
}