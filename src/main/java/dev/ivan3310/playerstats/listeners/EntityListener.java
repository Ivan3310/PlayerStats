package dev.ivan3310.playerstats.listeners;

import dev.ivan3310.playerstats.PlayerData;
import dev.ivan3310.playerstats.PlayerStatsPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public class EntityListener implements Listener {

    private final PlayerStatsPlugin plugin;

    public EntityListener(PlayerStatsPlugin plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        // Only track mobs killed by a player
        if (!(event.getEntity().getKiller() instanceof Player killer)) return;
        if (killer.hasPermission("playerstats.bypass") &&
                !plugin.getConfig().getBoolean("track-bypassed-players", false)) return;

        plugin.getStorage().get(killer.getUniqueId())
                .ifPresent(PlayerData::incrementMobsKilled);
    }
}
