package dev.ivan3310.playerstats.storage;

import dev.ivan3310.playerstats.PlayerData;
import dev.ivan3310.playerstats.PlayerStatsPlugin;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * YAML-based storage.
 * One file per player: plugins/PlayerStats/data/{uuid}.yml
 */
public class StatsStorage {

    private final PlayerStatsPlugin plugin;
    private final File dataFolder;

    /** In-memory cache: uuid -> PlayerData */
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();

    /** Session start timestamps for online players (epoch millis). */
    private final Map<UUID, Long> sessionStart = new ConcurrentHashMap<>();

    public StatsStorage(PlayerStatsPlugin plugin) {
        this.plugin = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "data");
        if (!dataFolder.exists()) dataFolder.mkdirs();
    }

    // -------- Session tracking --------

    public void startSession(UUID uuid) {
        sessionStart.put(uuid, System.currentTimeMillis());
    }

    public void endSession(UUID uuid) {
        Long start = sessionStart.remove(uuid);
        if (start == null) return;
        long elapsed = (System.currentTimeMillis() - start) / 1000;
        PlayerData data = cache.get(uuid);
        if (data != null) data.addOnlineSeconds(elapsed);
    }

    /** Called on server shutdown: flush all active sessions before saving. */
    public void flushOnlineSessions() {
        new HashSet<>(sessionStart.keySet()).forEach(this::endSession);
    }

    /** Returns live total (saved + current session delta) in seconds. */
    public long getLiveOnlineSeconds(UUID uuid) {
        PlayerData data = cache.get(uuid);
        if (data == null) return 0;
        Long start = sessionStart.get(uuid);
        long sessionDelta = (start != null) ? (System.currentTimeMillis() - start) / 1000 : 0;
        return data.getOnlineSeconds() + sessionDelta;
    }

    // -------- CRUD --------

    public PlayerData getOrCreate(UUID uuid, String name) {
        return cache.computeIfAbsent(uuid, id -> {
            PlayerData loaded = load(id);
            if (loaded == null) loaded = new PlayerData(id, name);
            else loaded.setLastName(name);
            return loaded;
        });
    }

    public Optional<PlayerData> get(UUID uuid) {
        return Optional.ofNullable(cache.get(uuid));
    }

    /** Look up by last-known name (case-insensitive). Loads from disk if needed. */
    public Optional<PlayerData> getByName(String name) {
        // Check cache first
        for (PlayerData d : cache.values()) {
            if (d.getLastName().equalsIgnoreCase(name)) return Optional.of(d);
        }
        // Scan disk
        File[] files = dataFolder.listFiles((dir, n) -> n.endsWith(".yml"));
        if (files == null) return Optional.empty();
        for (File f : files) {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(f);
            if (name.equalsIgnoreCase(cfg.getString("last-name"))) {
                UUID uuid = UUID.fromString(f.getName().replace(".yml", ""));
                PlayerData d = fromYaml(uuid, cfg);
                cache.put(uuid, d);
                return Optional.of(d);
            }
        }
        return Optional.empty();
    }

    // -------- Persistence --------

    private PlayerData load(UUID uuid) {
        File file = new File(dataFolder, uuid + ".yml");
        if (!file.exists()) return null;
        return fromYaml(uuid, YamlConfiguration.loadConfiguration(file));
    }

    private PlayerData fromYaml(UUID uuid, YamlConfiguration cfg) {
        PlayerData d = new PlayerData(uuid, cfg.getString("last-name", uuid.toString()));
        d.setOnlineSeconds(cfg.getLong("online-seconds", 0));
        d.setMobsKilled(cfg.getLong("mobs-killed", 0));
        d.setBlocksPlaced(cfg.getLong("blocks-placed", 0));
        d.setBlocksBroken(cfg.getLong("blocks-broken", 0));
        return d;
    }

    private void save(PlayerData d) {
        File file = new File(dataFolder, d.getUuid() + ".yml");
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("last-name", d.getLastName());
        cfg.set("online-seconds", d.getOnlineSeconds());
        cfg.set("mobs-killed", d.getMobsKilled());
        cfg.set("blocks-placed", d.getBlocksPlaced());
        cfg.set("blocks-broken", d.getBlocksBroken());
        try { cfg.save(file); } catch (IOException e) {
            plugin.getLogger().severe("Could not save stats for " + d.getUuid() + ": " + e.getMessage());
        }
    }

    public void loadAll() {
        File[] files = dataFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;
        for (File f : files) {
            try {
                UUID uuid = UUID.fromString(f.getName().replace(".yml", ""));
                if (!cache.containsKey(uuid)) {
                    PlayerData d = load(uuid);
                    if (d != null) cache.put(uuid, d);
                }
            } catch (IllegalArgumentException ignored) {}
        }
    }

    public void saveAll() {
        cache.values().forEach(this::save);
    }

    /** Returns all loaded PlayerData entries sorted by a comparator. */
    public List<PlayerData> getAll() {
        return new ArrayList<>(cache.values());
    }
}
