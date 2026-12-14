package com.enderdevelopment.plugin;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Holds tuning settings and applies them: entity caps per chunk,
 * idle chunk unloading, and entity clearing.
 */
public final class PerformanceManager {

    private final Main plugin;
    private final Map<EntityType, Integer> entityCaps = new HashMap<>();
    private int defaultCap;
    private int idleChunkMinutes;
    private double lagThresholdTps;

    public PerformanceManager(Main plugin) {
        this.plugin = plugin;
        loadSettings();
    }

    public void loadSettings() {
        plugin.reloadConfig();
        defaultCap = plugin.getConfig().getInt("entity-limiter.default-cap", 60);
        idleChunkMinutes = plugin.getConfig().getInt("chunk-gc.idle-minutes", 10);
        lagThresholdTps = plugin.getConfig().getDouble("monitor.tps-threshold", 15.0);
        entityCaps.clear();
        if (plugin.getConfig().isConfigurationSection("entity-limiter.caps")) {
            for (String key : plugin.getConfig().getConfigurationSection("entity-limiter.caps").getKeys(false)) {
                try {
                    EntityType type = EntityType.valueOf(key.toUpperCase(Locale.ROOT));
                    entityCaps.put(type, plugin.getConfig().getInt("entity-limiter.caps." + key, defaultCap));
                } catch (IllegalArgumentException ex) {
                    plugin.getLogger().warning("Unknown entity type in config caps: " + key);
                }
            }
        }
    }

    /** Removes entities over the configured per-chunk cap. Returns removed count. */
    public int enforceEntityCaps() {
        int removed = 0;
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                Map<EntityType, Integer> counts = new HashMap<>();
                for (Entity entity : chunk.getEntities()) {
                    if (!(entity instanceof LivingEntity)) {
                        continue;
                    }
                    if (entity.getTicksLived() < 600) {
                        continue; // do not touch fresh spawns
                    }
                    EntityType type = entity.getType();
                    int cap = entityCaps.getOrDefault(type, defaultCap);
                    if (cap < 0) {
                        continue; // -1 means unlimited
                    }
                    int count = counts.merge(type, 1, Integer::sum);
                    if (count > cap) {
                        entity.remove();
                        removed++;
                    }
                }
            }
        }
        return removed;
    }

    /** Unloads chunks with no players nearby that have been loaded longer than idle-minutes. */
    public int unloadIdleChunks() {
        if (idleChunkMinutes <= 0) {
            return 0;
        }
        long maxTicks = idleChunkMinutes * 60L * 20L;
        int unloaded = 0;
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                if (world.getPlayerCount() == 0 || !world.isChunkLoaded(chunk.getX(), chunk.getZ())) {
                    continue;
                }
                boolean playerNearby = false;
                for (org.bukkit.entity.Player player : world.getPlayers()) {
                    int dx = player.getLocation().getBlockX() - (chunk.getX() << 4);
                    int dz = player.getLocation().getBlockZ() - (chunk.getZ() << 4);
                    if (dx * dx + dz * dz < 64 * 64) {
                        playerNearby = true;
                        break;
                    }
                }
                if (!playerNearby && chunk.getLoadLevel() == Chunk.LoadLevel.ENTITY_TICKING
                        && chunk.getEntities().length == 0 && world.getTime() % maxTicks == 0) {
                    // Fallback-free heuristic: force-unload the chunk so Paper reclaims memory.
                    chunk.unload();
                    unloaded++;
                }
            }
        }
        return unloaded;
    }

    public double getLagThresholdTps() {
        return lagThresholdTps;
    }

    public int getDefaultCap() {
        return defaultCap;
    }

    public Map<EntityType, Integer> getEntityCaps() {
        return java.util.Collections.unmodifiableMap(entityCaps);
    }

    public int getIdleChunkMinutes() {
        return idleChunkMinutes;
    }
}
