package com.orbssmp;

import java.util.UUID;

public class PlayerData {
    private final UUID uuid;
    private OrbType orb;
    private int energy;
    private long lastTradeAt;
    private long lastUseAt;

    public PlayerData(UUID uuid, OrbType orb, int energy) {
        this.uuid = uuid;
        this.orb = orb;
        this.energy = energy;
    }

    public UUID getUuid() { return uuid; }
    public OrbType getOrb() { return orb; }
    public void setOrb(OrbType orb) { this.orb = orb; }
    public int getEnergy() { return energy; }
    public void setEnergy(int energy) { this.energy = energy; }
    public void addEnergy(int amount) { this.energy += amount; }
    public void removeEnergy(int amount) { this.energy -= amount; }

    public long getLastTradeAt() { return lastTradeAt; }
    public void setLastTradeAt(long ts) { this.lastTradeAt = ts; }

    public long getLastUseAt() { return lastUseAt; }
    public void setLastUseAt(long ts) { this.lastUseAt = ts; }
}
