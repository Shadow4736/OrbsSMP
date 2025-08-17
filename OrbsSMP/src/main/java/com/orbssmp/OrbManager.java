package com.orbssmp;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class OrbManager {
    private final OrbsSMP plugin;
    private final DataManager dataManager;
    private final Map<UUID, PlayerData> cache = new HashMap<>();
    private BukkitTask passiveTask;

    public OrbManager(OrbsSMP plugin, DataManager dataManager) {
        this.plugin = plugin;
        this.dataManager = dataManager;
    }

    public void startPassiveApplier() {
        int interval = plugin.getConfig().getInt("passive-tick-interval", 100);
        if (passiveTask != null) passiveTask.cancel();
        passiveTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                PlayerData pd = getOrLoad(p.getUniqueId());
                pd.getOrb().passiveEffects().forEach(effect -> p.addPotionEffect(effect, true));
            }
        }, 20L, interval);
    }

    public PlayerData get(UUID uuid) { return cache.get(uuid); }

    public PlayerData getOrLoad(UUID uuid) {
        return cache.computeIfAbsent(uuid, id -> {
            PlayerData pd = dataManager.loadPlayer(id);
            if (pd == null) {
                pd = new PlayerData(id, OrbType.random(), plugin.getConfig().getInt("starting-energy", 5));
                dataManager.savePlayer(pd);
            }
            return pd;
        });
    }

    public void assignIfNone(Player p) {
        PlayerData existing = dataManager.loadPlayer(p.getUniqueId());
        if (existing == null) {
            PlayerData pd = new PlayerData(p.getUniqueId(), OrbType.random(), plugin.getConfig().getInt("starting-energy", 5));
            cache.put(p.getUniqueId(), pd);
            dataManager.savePlayer(pd);
            p.sendMessage(plugin.msg().get("assigned").replace("{orb}", pd.getOrb().displayName()));
        } else {
            cache.put(p.getUniqueId(), existing);
        }
    }

    public boolean takeItem(Player p, Material mat) {
        if (mat == Material.AIR) return false;
        for (int i = 0; i < p.getInventory().getSize(); i++) {
            ItemStack it = p.getInventory().getItem(i);
            if (it != null && it.getType() == mat) {
                it.setAmount(it.getAmount() - 1);
                if (it.getAmount() <= 0) p.getInventory().setItem(i, null);
                return true;
            }
        }
        return false;
    }

    public void saveAll() { for (PlayerData pd : cache.values()) dataManager.savePlayer(pd); }
    public void clear(UUID uuid) { cache.remove(uuid); }
}
