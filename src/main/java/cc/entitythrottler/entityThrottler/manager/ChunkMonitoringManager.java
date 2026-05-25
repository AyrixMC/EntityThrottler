package cc.entitythrottler.entityThrottler.manager;

import cc.entitythrottler.entityThrottler.config.ConfigurationManager;
import it.unimi.dsi.fastutil.ints.Int2LongMap;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public class ChunkMonitoringManager {

    private final JavaPlugin plugin;
    private final ConfigurationManager configurationManager;
    private BukkitTask monitoringTask;

    private volatile MonitoringState activeState;
    private MonitoringState bufferState;

    public ChunkMonitoringManager(JavaPlugin plugin, ConfigurationManager configurationManager) {
        this.plugin = plugin;
        this.configurationManager = configurationManager;
        this.activeState = new MonitoringState();
        this.bufferState = new MonitoringState();
    }

    public void startMonitoring() {
        stopMonitoring();
        long interval = configurationManager.getMonitoringIntervalTicks();
        this.monitoringTask = Bukkit.getScheduler().runTaskTimer(plugin, this::refreshEntityCounts, interval, interval);
    }

    public void stopMonitoring() {
        if (this.monitoringTask != null && !this.monitoringTask.isCancelled()) {
            this.monitoringTask.cancel();
        }
        this.activeState.clear();
        this.bufferState.clear();
    }

    private void refreshEntityCounts() {
        this.bufferState.clear();

        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                Entity[] entities = chunk.getEntities();
                if (entities.length == 0) {
                    continue;
                }

                long chunkKey = chunk.getChunkKey();
                this.bufferState.chunkEntityCounts.put(chunkKey, entities.length);

                for (Entity entity : entities) {
                    int entityId = entity.getEntityId();
                    this.bufferState.entityChunkMap.put(entityId, chunkKey);
                    this.bufferState.entityTypeMap.put(entityId, entity.getType().name());
                }
            }
        }

        swapStates();
    }

    private void swapStates() {
        MonitoringState previousActive = this.activeState;
        this.activeState = this.bufferState;
        this.bufferState = previousActive;
    }

    public boolean isChunkOverloaded(long chunkKey) {
        return this.activeState.chunkEntityCounts.get(chunkKey) >= configurationManager.getChunkEntityThreshold();
    }

    public int getEntityCount(long chunkKey) {
        return this.activeState.chunkEntityCounts.get(chunkKey);
    }

    public long getEntityChunkKey(int entityId) {
        return this.activeState.entityChunkMap.getOrDefault(entityId, -1L);
    }

    public String getEntityType(int entityId) {
        return this.activeState.entityTypeMap.get(entityId);
    }

    public int getOverloadedChunkCount() {
        int count = 0;
        int threshold = configurationManager.getChunkEntityThreshold();

        for (int entityCount : this.activeState.chunkEntityCounts.values()) {
            if (entityCount >= threshold) {
                count++;
            }
        }
        return count;
    }

    public long getCalculatedChunkKey(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
    }

    private static class MonitoringState {
        public final Long2IntMap chunkEntityCounts;
        public final Int2LongMap entityChunkMap;
        public final Int2ObjectMap<String> entityTypeMap;

        public MonitoringState() {
            this.chunkEntityCounts = new Long2IntOpenHashMap();
            this.chunkEntityCounts.defaultReturnValue(0);

            this.entityChunkMap = new Int2LongOpenHashMap();
            this.entityChunkMap.defaultReturnValue(-1L);

            this.entityTypeMap = new Int2ObjectOpenHashMap<>();
        }

        public void clear() {
            this.chunkEntityCounts.clear();
            this.entityChunkMap.clear();
            this.entityTypeMap.clear();
        }
    }
}