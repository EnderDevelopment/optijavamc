package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Samples TPS each second using Paper's own metrics and warns
 * online ops when the server crosses the configured threshold.
 */
public final class TickMonitor implements Listener {

    private final Main plugin;
    private final PerformanceManager manager;
    private boolean alertActive;

    public TickMonitor(Main plugin, PerformanceManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    /** Called every 20 ticks by the scheduler set up in Main. */
    public void sample() {
        double[] recent = Bukkit.getTPS();
        double tps = recent.length > 0 ? recent[0] : 20.0;
        if (tps < manager.getLagThresholdTps() && !alertActive) {
            alertActive = true;
            Component alert = Component.text(
                    "[PerfMod] Low TPS detected: " + String.format("%.1f", tps)
                            + ". Consider running /perf entities to clear excess mobs.",
                    NamedTextColor.RED);
            Bukkit.getScheduler().runTask(plugin, () -> {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.hasPermission("perfmod.admin")) {
                        player.sendMessage(alert);
                    }
                }
            });
        } else if (tps >= manager.getLagThresholdTps()) {
            alertActive = false;
        }
    }

    @EventHandler
    public void onJoin(org.bukkit.event.player.PlayerJoinEvent event) {
        // Do nothing special; listener registered so Paper's event system is exercised.
    }
}
