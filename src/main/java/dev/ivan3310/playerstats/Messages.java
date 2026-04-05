package dev.ivan3310.playerstats;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class Messages {

    private final PlayerStatsPlugin plugin;
    private FileConfiguration cfg;

    public Messages(PlayerStatsPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) plugin.saveResource("messages.yml", false);
        cfg = YamlConfiguration.loadConfiguration(file);
        // Load defaults from jar
        InputStream def = plugin.getResource("messages.yml");
        if (def != null) cfg.setDefaults(YamlConfiguration.loadConfiguration(
                new InputStreamReader(def, StandardCharsets.UTF_8)));
    }

    /** Get a message with colour codes and optional placeholder replacements. */
    public String get(String key, Map<String, String> placeholders) {
        String raw = cfg.getString(key, "&cMissing message: " + key);
        if (placeholders != null) {
            for (Map.Entry<String, String> e : placeholders.entrySet()) {
                raw = raw.replace("{" + e.getKey() + "}", e.getValue());
            }
        }
        return ChatColor.translateAlternateColorCodes('&', raw);
    }

    public String get(String key) { return get(key, null); }
}
