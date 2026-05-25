package cc.entitythrottler.entityThrottler.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;

public class ConfigurationManager {

    private final JavaPlugin plugin;
    private int chunkEntityThreshold;
    private long throttleDelayMs;
    private long monitoringIntervalTicks;
    private final Set<String> exemptEntityTypes = new HashSet<>();

    public ConfigurationManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadConfiguration() {
        try {
            plugin.saveDefaultConfig();
            plugin.reloadConfig();
            FileConfiguration config = plugin.getConfig();

            this.chunkEntityThreshold = config.getInt("chunk-entity-threshold", 50);
            this.throttleDelayMs = config.getLong("throttle-delay-ms", 100L);
            this.monitoringIntervalTicks = config.getLong("monitoring-interval-ticks", 20L);

            this.exemptEntityTypes.clear();
            this.exemptEntityTypes.addAll(config.getStringList("exempt-entity-types").stream()
                    .map(String::toUpperCase)
                    .toList());
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to load configuration: " + e.getMessage());
        }
    }

    public int getChunkEntityThreshold() {
        return chunkEntityThreshold;
    }

    public long getThrottleDelayMs() {
        return throttleDelayMs;
    }

    public long getMonitoringIntervalTicks() {
        return monitoringIntervalTicks;
    }

    public boolean isExempt(String entityType) {
        return exemptEntityTypes.contains(entityType.toUpperCase());
    }
}