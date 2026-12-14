package com.enderdevelopment.plugin;

import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    private PerformanceManager performanceManager;
    private TickMonitor tickMonitor;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        performanceManager = new PerformanceManager(this);
        tickMonitor = new TickMonitor(this, performanceManager);

        getServer().getPluginManager().registerEvents(tickMonitor, this);
        getServer().getScheduler().runTaskTimer(this, tickMonitor::sample, 20L, 20L);

        PerfCommand perfCommand = new PerfCommand(this, performanceManager);
        if (getCommand("perf") != null) {
            getCommand("perf").setExecutor(perfCommand);
            getCommand("perf").setTabCompleter(perfCommand);
        }

        getLogger().info("PerfMod enabled: entity limiter, chunk GC and tick monitor active.");
    }

    @Override
    public void onDisable() {
        getServer().getScheduler().cancelTasks(this);
        if (performanceManager != null) {
            performanceManager.unloadIdleChunks();
        }
        getLogger().info("PerfMod disabled.");
    }
}
