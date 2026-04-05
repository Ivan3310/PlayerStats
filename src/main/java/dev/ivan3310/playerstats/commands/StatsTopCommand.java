package dev.ivan3310.playerstats.commands;

import dev.ivan3310.playerstats.PlayerData;
import dev.ivan3310.playerstats.PlayerStatsPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class StatsTopCommand implements CommandExecutor {

    private final PlayerStatsPlugin plugin;

    public StatsTopCommand(PlayerStatsPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("playerstats.top")) {
            sender.sendMessage(plugin.getMessages().get("no-permission"));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(plugin.getMessages().get("top-usage"));
            return true;
        }

        String category = args[0].toLowerCase();
        Function<PlayerData, Long> valueExtractor;
        String categoryKey;

        switch (category) {
            case "online" -> {
                valueExtractor = d -> plugin.getStorage().getLiveOnlineSeconds(d.getUuid());
                categoryKey = "top-category-online";
            }
            case "mobs" -> {
                valueExtractor = PlayerData::getMobsKilled;
                categoryKey = "top-category-mobs";
            }
            case "placed" -> {
                valueExtractor = PlayerData::getBlocksPlaced;
                categoryKey = "top-category-placed";
            }
            case "broken" -> {
                valueExtractor = PlayerData::getBlocksBroken;
                categoryKey = "top-category-broken";
            }
            default -> {
                sender.sendMessage(plugin.getMessages().get("top-usage"));
                return true;
            }
        }

        int topSize = plugin.getConfig().getInt("top-size", 10);
        List<PlayerData> sorted = plugin.getStorage().getAll().stream()
                .sorted(Comparator.comparingLong(valueExtractor::apply).reversed())
                .limit(topSize)
                .toList();

        String categoryLabel = plugin.getMessages().get(categoryKey);
        sender.sendMessage(plugin.getMessages().get("top-header",
                Map.of("size", String.valueOf(topSize), "category", categoryLabel)));

        int rank = 1;
        for (PlayerData d : sorted) {
            long val = valueExtractor.apply(d);
            String displayVal = category.equals("online")
                    ? formatTime(val)
                    : String.valueOf(val);
            sender.sendMessage(plugin.getMessages().get("top-entry",
                    Map.of("rank", String.valueOf(rank++),
                            "player", d.getLastName(),
                            "value", displayVal)));
        }
        return true;
    }

    private String formatTime(long seconds) {
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        return h + "h " + m + "m " + s + "s";
    }
}
