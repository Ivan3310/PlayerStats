package dev.ivan3310.playerstats;

import dev.ivan3310.playerstats.commands.StatsCommand;
import dev.ivan3310.playerstats.commands.StatsResetCommand;
import dev.ivan3310.playerstats.commands.StatsTopCommand;
import dev.ivan3310.playerstats.listeners.BlockListener;
import dev.ivan3310.playerstats.listeners.EntityListener;
import dev.ivan3310.playerstats.listeners.PlayerListener;
import dev.ivan3310.playerstats.storage.StatsStorage;
import org.bukkit.plugin.java.JavaPlugin;

public final class PlayerStatsPlugin extends JavaPlugin {

    private static PlayerStatsPlugin instance;
    private StatsStorage storage;
    private Messages messages;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        messages = new Messages(this);
        storage = new StatsStorage(this);
        storage.loadAll();

        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockListener(this), this);
        getServer().getPluginManager().registerEvents(new EntityListener(this), this);

        // Register commands
        getCommand("stats").setExecutor(new StatsCommand(this));
        getCommand("statsreset").setExecutor(new StatsResetCommand(this));
        getCommand("statstop").setExecutor(new StatsTopCommand(this));

        // Auto-save task
        long interval = getConfig().getLong("auto-save-interval", 300L) * 20L;
        getServer().getScheduler().runTaskTimerAsynchronously(this, storage::saveAll, interval, interval);

        getLogger().info("PlayerStats v" + getDescription().getVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        if (storage != null) {
            storage.flushOnlineSessions();
            storage.saveAll();
        }
        getLogger().info("PlayerStats disabled. Data saved.");
    }

    public static PlayerStatsPlugin getInstance() { return instance; }
    public StatsStorage getStorage() { return storage; }
    public Messages getMessages() { return messages; }
}
