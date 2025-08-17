package com.orbssmp;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class MessageManager {
    private final OrbsSMP plugin;
    private File file;
    private FileConfiguration cfg;

    public MessageManager(OrbsSMP plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            try {
                plugin.saveResource("messages.yml", false);
            } catch (IllegalArgumentException ignored) {}
        }
        reload();
    }

    public void reload() {
        cfg = YamlConfiguration.loadConfiguration(file);
    }

    public String get(String key) {
        String prefix = color(cfg.getString("prefix", ""));
        String msg = color(cfg.getString(key, key));
        return prefix + msg;
    }

    public String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s == null ? "" : s);
    }
}
