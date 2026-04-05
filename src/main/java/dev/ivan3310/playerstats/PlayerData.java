package dev.ivan3310.playerstats;

import java.util.UUID;

/**
 * Holds all tracked statistics for a single player.
 * onlineSeconds stores the *saved* total; a running session delta is
 * held in StatsStorage and merged on logout / server-stop.
 */
public class PlayerData {

    private final UUID uuid;
    private String lastName;

    // Persistent counters
    private long onlineSeconds;
    private long mobsKilled;
    private long blocksPlaced;
    private long blocksBroken;

    public PlayerData(UUID uuid, String lastName) {
        this.uuid = uuid;
        this.lastName = lastName;
    }

    // ---- Getters / setters ----

    public UUID getUuid() { return uuid; }

    public String getLastName() { return lastName; }
    public void setLastName(String n) { this.lastName = n; }

    public long getOnlineSeconds() { return onlineSeconds; }
    public void setOnlineSeconds(long v) { this.onlineSeconds = v; }
    public void addOnlineSeconds(long v) { this.onlineSeconds += v; }

    public long getMobsKilled() { return mobsKilled; }
    public void setMobsKilled(long v) { this.mobsKilled = v; }
    public void incrementMobsKilled() { this.mobsKilled++; }

    public long getBlocksPlaced() { return blocksPlaced; }
    public void setBlocksPlaced(long v) { this.blocksPlaced = v; }
    public void incrementBlocksPlaced() { this.blocksPlaced++; }

    public long getBlocksBroken() { return blocksBroken; }
    public void setBlocksBroken(long v) { this.blocksBroken = v; }
    public void incrementBlocksBroken() { this.blocksBroken++; }

    /** Convenience: total online time broken into h/m/s. */
    public long[] getHMS() {
        long total = onlineSeconds;
        long h = total / 3600;
        long m = (total % 3600) / 60;
        long s = total % 60;
        return new long[]{h, m, s};
    }

    public void reset() {
        onlineSeconds = 0;
        mobsKilled = 0;
        blocksPlaced = 0;
        blocksBroken = 0;
    }
}
