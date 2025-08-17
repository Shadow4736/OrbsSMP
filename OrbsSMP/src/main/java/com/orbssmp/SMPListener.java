package com.orbssmp;

import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

public class SMPListener implements Listener {

    private final OrbsSMP plugin;
    public SMPListener(OrbsSMP plugin) { this.plugin = plugin; }

    @EventHandler public void onJoin(PlayerJoinEvent e) { plugin.getOrbManager().assignIfNone(e.getPlayer()); }

    @EventHandler public void onQuit(PlayerQuitEvent e) {
        plugin.getOrbManager().saveAll();
        plugin.getOrbManager().clear(e.getPlayer().getUniqueId());
    }

    @EventHandler public void onDeath(PlayerDeathEvent e) {
        Player dead = e.getEntity();
        UUID deadId = dead.getUniqueId();
        Player killer = dead.getKiller();

        PlayerData deadData = plugin.getOrbManager().getOrLoad(deadId);
        deadData.removeEnergy(1);
        if (deadData.getEnergy() <= 0) {
            int hours = plugin.getConfig().getInt("ban-hours", 48);
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.HOUR, hours);
            Date until = cal.getTime();

            String reason = ChatColor.stripColor(plugin.msg().get("banned_reason").replace("{hours}", String.valueOf(hours)));
            Bukkit.getBanList(BanList.Type.NAME).addBan(dead.getName(), reason, until, "OrbsSMP");

            // Reset for next login
            deadData.setEnergy(plugin.getConfig().getInt("starting-energy", 5));
            deadData.setOrb(OrbType.random());
            plugin.getDataManager().savePlayer(deadData);

            Bukkit.getScheduler().runTask(plugin, () -> dead.kickPlayer(plugin.msg().get("banned_reason").replace("{hours}", String.valueOf(hours))));
        } else {
            plugin.getDataManager().savePlayer(deadData);
            dead.sendMessage(plugin.msg().get("energy_lost").replace("{energy}", String.valueOf(deadData.getEnergy())));
        }

        if (killer != null && killer != dead) {
            PlayerData killerData = plugin.getOrbManager().getOrLoad(killer.getUniqueId());
            int max = plugin.getConfig().getInt("max-energy", 10);
            if (killerData.getEnergy() < max) killerData.addEnergy(1);
            plugin.getDataManager().savePlayer(killerData);
            killer.sendMessage(plugin.msg().get("energy_gain").replace("{energy}", String.valueOf(killerData.getEnergy())));
        }
    }
}
