package dev.ivan3310.playerstats.listeners;

import dev.ivan3310.playerstats.PlayerStatsPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    private final PlayerStatsPlugin plugin;

    public PlayerListener(PlayerStatsPlugin plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        if (player.hasPermission("playerstats.bypass") &&
                !plugin.getConfig().getBoolean("track-bypassed-players", false)) return;

        plugin.getStorage().getOrCreate(player.getUniqueId(), player.getName());
        plugin.getStorage().startSession(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        plugin.getStorage().endSession(event.getPlayer().getUniqueId());
    }
}
