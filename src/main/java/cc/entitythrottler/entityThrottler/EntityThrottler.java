package cc.entitythrottler.entityThrottler;

import cc.entitythrottler.entityThrottler.command.EntityThrottlerCommand;
import cc.entitythrottler.entityThrottler.config.ConfigurationManager;
import cc.entitythrottler.entityThrottler.manager.ChunkMonitoringManager;
import cc.entitythrottler.entityThrottler.manager.PacketThrottleManager;
import org.bukkit.plugin.java.JavaPlugin;

public class EntityThrottler extends JavaPlugin {

    private ConfigurationManager configurationManager;
    private ChunkMonitoringManager chunkMonitoringManager;
    private PacketThrottleManager packetThrottleManager;

    @Override
    public void onEnable() {
        this.configurationManager = new ConfigurationManager(this);
        this.configurationManager.loadConfiguration();

        this.chunkMonitoringManager = new ChunkMonitoringManager(this, configurationManager);
        this.chunkMonitoringManager.startMonitoring();

        this.packetThrottleManager = new PacketThrottleManager(this, chunkMonitoringManager, configurationManager);
        this.packetThrottleManager.registerListeners();

        EntityThrottlerCommand commandHandler = new EntityThrottlerCommand(this, configurationManager, chunkMonitoringManager);
        getCommand("cemanager").setExecutor(commandHandler);
        getCommand("cemanager").setTabCompleter(commandHandler);

        getLogger().info("EntityThrottler enabled successfully.");
    }

    @Override
    public void onDisable() {
        if (packetThrottleManager != null) packetThrottleManager.unregisterListeners();
        if (chunkMonitoringManager != null) chunkMonitoringManager.stopMonitoring();

        getLogger().info("EntityThrottler disabled.");
    }

    public ConfigurationManager getConfigurationManager() { return configurationManager; }
    public ChunkMonitoringManager getChunkMonitoringManager() { return chunkMonitoringManager; }
    public PacketThrottleManager getPacketThrottleManager() { return packetThrottleManager; }
}