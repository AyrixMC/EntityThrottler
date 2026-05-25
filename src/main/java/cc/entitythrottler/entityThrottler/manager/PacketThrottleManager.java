package cc.entitythrottler.entityThrottler.manager;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import cc.entitythrottler.entityThrottler.config.ConfigurationManager;
import it.unimi.dsi.fastutil.ints.Int2LongMap;
import it.unimi.dsi.fastutil.ints.Int2LongMaps;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import org.bukkit.plugin.java.JavaPlugin;

public class PacketThrottleManager {

    private final JavaPlugin plugin;
    private final ChunkMonitoringManager chunkMonitoringManager;
    private final ConfigurationManager configurationManager;
    private final ProtocolManager protocolManager;

    private final Int2LongMap lastPacketTransmission;

    public PacketThrottleManager(JavaPlugin plugin, ChunkMonitoringManager chunkMonitoringManager, ConfigurationManager configurationManager) {
        this.plugin = plugin;
        this.chunkMonitoringManager = chunkMonitoringManager;
        this.configurationManager = configurationManager;
        this.protocolManager = ProtocolLibrary.getProtocolManager();

        Int2LongOpenHashMap baseMap = new Int2LongOpenHashMap();
        baseMap.defaultReturnValue(0L);
        this.lastPacketTransmission = Int2LongMaps.synchronize(baseMap);
    }

    public void registerListeners() {
        this.protocolManager.addPacketListener(new PacketAdapter(plugin,
                PacketType.Play.Server.REL_ENTITY_MOVE,
                PacketType.Play.Server.ENTITY_LOOK,
                PacketType.Play.Server.REL_ENTITY_MOVE_LOOK,
                PacketType.Play.Server.ENTITY_TELEPORT,
                PacketType.Play.Server.ENTITY_VELOCITY,
                PacketType.Play.Server.ENTITY_HEAD_ROTATION) {

            @Override
            public void onPacketSending(PacketEvent event) {
                handlePacketThrottling(event);
            }
        });
    }

    public void unregisterListeners() {
        this.protocolManager.removePacketListeners(plugin);
        this.lastPacketTransmission.clear();
    }

    private void handlePacketThrottling(PacketEvent event) {
        int entityId = event.getPacket().getIntegers().read(0);

        long chunkKey = chunkMonitoringManager.getEntityChunkKey(entityId);
        if (chunkKey == -1L) {
            return;
        }

        if (!chunkMonitoringManager.isChunkOverloaded(chunkKey)) {
            return;
        }

        String entityType = chunkMonitoringManager.getEntityType(entityId);
        if (entityType == null || configurationManager.isExempt(entityType)) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        long lastTransmission = lastPacketTransmission.get(entityId);

        if (currentTime - lastTransmission < configurationManager.getThrottleDelayMs()) {
            event.setCancelled(true);
        } else {
            lastPacketTransmission.put(entityId, currentTime);
        }
    }
}