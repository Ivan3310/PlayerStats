package dev.ivan3310.playerstats.commands;

import dev.ivan3310.playerstats.PlayerData;
import dev.ivan3310.playerstats.PlayerStatsPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class StatsCommand implements CommandExecutor {

    private final PlayerStatsPlugin plugin;

    public StatsCommand(PlayerStatsPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("playerstats.stats")) {
            sender.sendMessage(plugin.getMessages().get("no-permission"));
            return true;
        }

        String targetName;
        UUID targetUuid = null;

        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("/stats <player>");
                return true;
            }
            targetName = player.getName();
            targetUuid = player.getUniqueId();
        } else {
            targetName = args[0];
        }

        // Resolve data
        Optional<PlayerData> opt;
        if (targetUuid != null) {
            opt = plugin.getStorage().get(targetUuid);
        } else {
            // Try online player first
            Player online = plugin.getServer().getPlayerExact(targetName);
            if (online != null) {
                opt = plugin.getStorage().get(online.getUniqueId());
            } else {
                opt = plugin.getStorage().getByName(targetName);
            }
        }

        if (opt.isEmpty()) {
            sender.sendMessage(plugin.getMessages().get("player-not-found",
                    Map.of("player", targetName)));
            return true;
        }

        PlayerData data = opt.get();

        // Use live online seconds for the target if they are currently online
        long totalSeconds;
        Player onlineTarget = plugin.getServer().getPlayer(data.getUuid());
        if (onlineTarget != null && onlineTarget.isOnline()) {
            totalSeconds = plugin.getStorage().getLiveOnlineSeconds(data.getUuid());
        } else {
            totalSeconds = data.getOnlineSeconds();
        }

        long h = totalSeconds / 3600;
        long m = (totalSeconds % 3600) / 60;
        long s = totalSeconds % 60;

        sender.sendMessage(plugin.getMessages().get("stats-header", Map.of("player", data.getLastName())));
        sender.sendMessage(plugin.getMessages().get("stats-online",
                Map.of("hours", String.valueOf(h), "minutes", String.valueOf(m), "seconds", String.valueOf(s))));
        sender.sendMessage(plugin.getMessages().get("stats-mobs",
                Map.of("mobs", String.valueOf(data.getMobsKilled()))));
        sender.sendMessage(plugin.getMessages().get("stats-placed",
                Map.of("placed", String.valueOf(data.getBlocksPlaced()))));
        sender.sendMessage(plugin.getMessages().get("stats-broken",
                Map.of("broken", String.valueOf(data.getBlocksBroken()))));

        return true;
    }
}
