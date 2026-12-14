package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.World;

import java.util.List;
import java.util.Locale;

public final class PerfCommand implements CommandExecutor, TabCompleter {

    private final Main plugin;
    private final PerformanceManager manager;

    public PerfCommand(Main plugin, PerformanceManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("perfmod.admin")) {
            sender.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
            return true;
        }
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "lag" -> {
                double[] tps = Bukkit.getTPS();
                sender.sendMessage(Component.text(String.format(
                        "TPS 1m/5m/15m: %.2f / %.2f / %.2f  |  MSPT: %.2f  |  Loaded chunks: %d  |  Entities: %d",
                        tps[0], tps.length > 1 ? tps[1] : tps[0], tps.length > 2 ? tps[2] : tps[0],
                        Bukkit.getAverageTickTime(),
                        Bukkit.getWorlds().stream().mapToInt(w -> w.getLoadedChunks().length).sum(),
                        Bukkit.getWorlds().stream().mapToInt(w -> w.getEntities().size()).sum()),
                        NamedTextColor.GOLD));
            }
            case "entities" -> {
                int removed = manager.enforceEntityCaps();
                sender.sendMessage(Component.text("Entity limiter run: removed " + removed + " entities over cap.",
                        NamedTextColor.GREEN));
            }
            case "chunks" -> {
                int unloaded = manager.unloadIdleChunks();
                sender.sendMessage(Component.text("Chunk GC run: unloaded " + unloaded + " idle chunks.",
                        NamedTextColor.GREEN));
            }
            case "reload" -> {
                manager.loadSettings();
                sender.sendMessage(Component.text("PerfMod configuration reloaded.", NamedTextColor.GREEN));
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Component.text("PerfMod commands:", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/perf lag - show TPS, MSPT, chunks and entity counts", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/perf entities - enforce per-chunk entity caps", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/perf chunks - unload idle chunks", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text("/perf reload - reload config.yml", NamedTextColor.YELLOW));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return List.of("lag", "entities", "chunks", "reload").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT)))
                    .toList();
        }
        return List.of();
    }
}
