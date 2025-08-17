package com.orbssmp;

import org.bukkit.plugin.java.JavaPlugin;

public class OrbsSMP extends JavaPlugin {

    private DataManager dataManager;
    private OrbManager orbManager;
    private MessageManager messageManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.dataManager = new DataManager(this);
        this.orbManager = new OrbManager(this, dataManager);
        this.messageManager = new MessageManager(this);
        getServer().getPluginManager().registerEvents(new SMPListener(this), this);
        getCommand("orb").setExecutor(new OrbCommand(this));
        orbManager.startPassiveApplier();
        getLogger().info("OrbsSMP enabled!");
    }

    @Override
    public void onDisable() { orbManager.saveAll(); }

    public DataManager getDataManager() { return dataManager; }
    public OrbManager getOrbManager() { return orbManager; }
    public MessageManager msg() { return messageManager; }
}
