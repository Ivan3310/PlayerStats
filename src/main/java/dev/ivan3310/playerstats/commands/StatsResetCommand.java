package dev.ivan3310.playerstats.commands;

import dev.ivan3310.playerstats.PlayerStatsPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class StatsResetCommand implements CommandExecutor {

    private final PlayerStatsPlugin plugin;

    public StatsResetCommand(PlayerStatsPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("playerstats.reset")) {
            sender.sendMessage(plugin.getMessages().get("no-permission"));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage("/statsreset <player>");
            return true;
        }

        String targetName = args[0];
        Player online = plugin.getServer().getPlayerExact(targetName);

        var opt = online != null
                ? plugin.getStorage().get(online.getUniqueId())
                : plugin.getStorage().getByName(targetName);

        if (opt.isEmpty()) {
            sender.sendMessage(plugin.getMessages().get("player-not-found", Map.of("player", targetName)));
            return true;
        }

        opt.get().reset();
        // Also reset the running session so time doesn't keep accumulating from before the reset
        if (online != null) {
            plugin.getStorage().startSession(online.getUniqueId());
        }

        sender.sendMessage(plugin.getMessages().get("stats-reset", Map.of("player", opt.get().getLastName())));
        return true;
    }
}
