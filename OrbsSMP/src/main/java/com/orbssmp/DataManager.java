package com.orbssmp;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class DataManager {
    private final OrbsSMP plugin;
    private final File dataFile;
    private FileConfiguration data;

    public DataManager(OrbsSMP plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!this.dataFile.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                this.dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        reload();
    }

    public void reload() { this.data = YamlConfiguration.loadConfiguration(dataFile); }

    public void save() {
        try { this.data.save(dataFile); } catch (IOException e) { e.printStackTrace(); }
    }

    public PlayerData loadPlayer(UUID uuid) {
        String path = "players." + uuid;
        if (!data.contains(path)) return null;
        String orbName = data.getString(path + ".orb", "FLAME");
        int energy = data.getInt(path + ".energy", plugin.getConfig().getInt("starting-energy", 5));
        long lastTradeAt = data.getLong(path + ".lastTradeAt", 0L);
        long lastUseAt = data.getLong(path + ".lastUseAt", 0L);
        PlayerData pd = new PlayerData(uuid, OrbType.valueOf(orbName), energy);
        pd.setLastTradeAt(lastTradeAt);
        pd.setLastUseAt(lastUseAt);
        return pd;
    }

    public void savePlayer(PlayerData pd) {
        String path = "players." + pd.getUuid();
        data.set(path + ".orb", pd.getOrb().name());
        data.set(path + ".energy", pd.getEnergy());
        data.set(path + ".lastTradeAt", pd.getLastTradeAt());
        data.set(path + ".lastUseAt", pd.getLastUseAt());
        save();
    }
}
