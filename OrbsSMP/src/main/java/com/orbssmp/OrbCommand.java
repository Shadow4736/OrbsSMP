package com.orbssmp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class OrbCommand implements CommandExecutor {

    private final OrbsSMP plugin;
    public OrbCommand(OrbsSMP plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("Players only.");
            return true;
        }
        if (!p.hasPermission("orbssmp.command.orb")) {
            p.sendMessage(plugin.msg().get("no_perm"));
            return true;
        }
        PlayerData pd = plugin.getOrbManager().getOrLoad(p.getUniqueId());
        if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
            p.sendMessage(plugin.msg().get("info_header")
                .replace("{orb}", pd.getOrb().displayName())
                .replace("{energy}", String.valueOf(pd.getEnergy())));
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "use" -> {
                long now = System.currentTimeMillis();
                long cdMs = plugin.getConfig().getInt("cooldowns.orb-use", 20) * 1000L;
                if (now - pd.getLastUseAt() < cdMs) {
                    long left = (cdMs - (now - pd.getLastUseAt())) / 1000L;
                    p.sendMessage(ChatColor.RED + "On cooldown: " + left + "s");
                    return true;
                }
                pd.setLastUseAt(now);
                plugin.getDataManager().savePlayer(pd);
                p.sendMessage(ChatColor.GRAY + "Active abilities will be added in next build.");
                return true;
            }
            case "repair" -> {
                Material mat = Material.matchMaterial(plugin.getConfig().getString("repair.item", "NETHER_STAR"));
                int restore = plugin.getConfig().getInt("repair.energy-restore", 1);
                boolean consume = plugin.getConfig().getBoolean("repair.consume", true);
                if (mat == null) mat = Material.NETHER_STAR;
                if (consume && !plugin.getOrbManager().takeItem(p, mat)) {
                    p.sendMessage(plugin.msg().get("repair_no_item").replace("{item}", mat.name()));
                    return true;
                }
                int max = plugin.getConfig().getInt("max-energy", 10);
                pd.setEnergy(Math.min(max, pd.getEnergy() + restore));
                plugin.getDataManager().savePlayer(pd);
                p.sendMessage(plugin.msg().get("repair_success").replace("{energy}", String.valueOf(pd.getEnergy())));
                return true;
            }
            case "trade" -> {
                Material mat = Material.matchMaterial(plugin.getConfig().getString("trader.item", "ENDER_EYE"));
                boolean consume = plugin.getConfig().getBoolean("trader.consume", true);
                if (mat == null) mat = Material.ENDER_EYE;
                long now = System.currentTimeMillis();
                long cd = plugin.getConfig().getInt("cooldowns.trade", 86400) * 1000L;
                if (now - pd.getLastTradeAt() < cd) {
                    long left = (cd - (now - pd.getLastTradeAt())) / 1000L;
                    p.sendMessage(plugin.msg().get("trade_on_cooldown").replace("{time}", left + "s"));
                    return true;
                }
                if (consume && !plugin.getOrbManager().takeItem(p, mat)) {
                    p.sendMessage(plugin.msg().get("trade_no_item").replace("{item}", mat.name()));
                    return true;
                }
                OrbType old = pd.getOrb();
                OrbType next = OrbType.random();
                if (plugin.getConfig().getBoolean("trader.reroll-different", true)) {
                    int tries = 10;
                    while (next == old && tries-- > 0) next = OrbType.random();
                }
                pd.setOrb(next);
                pd.setLastTradeAt(now);
                plugin.getDataManager().savePlayer(pd);
                p.sendMessage(plugin.msg().get("trade_success").replace("{orb}", next.displayName()));
                return true;
            }
            case "admin" -> {
                if (!p.hasPermission("orbssmp.admin")) {
                    p.sendMessage(plugin.msg().get("no_perm"));
                    return true;
                }
                if (args.length < 2) {
                    p.sendMessage(plugin.msg().get("admin_usage"));
                    return true;
                }
                String sub = args[1].toLowerCase();
                switch (sub) {
                    case "reload" -> {
                        plugin.reloadConfig();
                        plugin.msg().reload();
                        p.sendMessage(plugin.msg().get("reloaded"));
                        return true;
                    }
                    case "give", "set" -> {
                        if (args.length < 4) { p.sendMessage(ChatColor.RED + "/orb admin give <player> <ORB>"); return true; }
                        Player t = Bukkit.getPlayerExact(args[2]);
                        if (t == null) { p.sendMessage(ChatColor.RED + "Player not found"); return true; }
                        try {
                            OrbType type = OrbType.valueOf(args[3].toUpperCase());
                            PlayerData tpd = plugin.getOrbManager().getOrLoad(t.getUniqueId());
                            tpd.setOrb(type);
                            plugin.getDataManager().savePlayer(tpd);
                            p.sendMessage(ChatColor.GREEN + "Set " + t.getName() + " orb to " + type.displayName());
                        } catch (IllegalArgumentException ex) {
                            p.sendMessage(ChatColor.RED + "Unknown orb. Use: FLAME, ASTRA, LIFE, SPEED, STRENGTH, WEALTH, FROST, STORM, EARTH, SHADOW, WIND, VOID");
                        }
                        return true;
                    }
                    case "addenergy" -> {
                        if (args.length < 4) { p.sendMessage(ChatColor.RED + "/orb admin addenergy <player> <amount>"); return true; }
                        Player t = Bukkit.getPlayerExact(args[2]);
                        if (t == null) { p.sendMessage(ChatColor.RED + "Player not found"); return true; }
                        int amt = Integer.parseInt(args[3]);
                        PlayerData tpd = plugin.getOrbManager().getOrLoad(t.getUniqueId());
                        tpd.addEnergy(amt);
                        plugin.getDataManager().savePlayer(tpd);
                        p.sendMessage(ChatColor.GREEN + "Added energy. Now: " + tpd.getEnergy());
                        return true;
                    }
                    case "setenergy" -> {
                        if (args.length < 4) { p.sendMessage(ChatColor.RED + "/orb admin setenergy <player> <amount>"); return true; }
                        Player t = Bukkit.getPlayerExact(args[2]);
                        if (t == null) { p.sendMessage(ChatColor.RED + "Player not found"); return true; }
                        int amt = Integer.parseInt(args[3]);
                        PlayerData tpd = plugin.getOrbManager().getOrLoad(t.getUniqueId());
                        tpd.setEnergy(amt);
                        plugin.getDataManager().savePlayer(tpd);
                        p.sendMessage(ChatColor.GREEN + "Set energy. Now: " + tpd.getEnergy());
                        return true;
                    }
                    default -> p.sendMessage(plugin.msg().get("admin_usage"));
                }
                return true;
            }
            default -> {
                p.sendMessage(plugin.msg().get("usage"));
                return true;
            }
        }
    }
}
