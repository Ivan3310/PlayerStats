package dev.ivan3310.playerstats.listeners;

import dev.ivan3310.playerstats.PlayerData;
import dev.ivan3310.playerstats.PlayerStatsPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class BlockListener implements Listener {

    private final PlayerStatsPlugin plugin;

    public BlockListener(PlayerStatsPlugin plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        var player = event.getPlayer();
        if (player.hasPermission("playerstats.bypass") &&
                !plugin.getConfig().getBoolean("track-bypassed-players", false)) return;

        plugin.getStorage().get(player.getUniqueId())
                .ifPresent(PlayerData::incrementBlocksPlaced);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        var player = event.getPlayer();
        if (player.hasPermission("playerstats.bypass") &&
                !plugin.getConfig().getBoolean("track-bypassed-players", false)) return;

        plugin.getStorage().get(player.getUniqueId())
                .ifPresent(PlayerData::incrementBlocksBroken);
    }
}
