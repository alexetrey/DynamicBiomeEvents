package com.dynamicbiomeevents;

import com.dynamicbiomeevents.commands.DBECommand;
import com.dynamicbiomeevents.listeners.BiomeEventListener;
import com.dynamicbiomeevents.managers.BiomeEventManager;
import com.dynamicbiomeevents.managers.ConfigManager;
import com.dynamicbiomeevents.managers.TriggerManager;
import org.bukkit.plugin.java.JavaPlugin;

public class DynamicBiomeEvents extends JavaPlugin {
    
    private static DynamicBiomeEvents instance;
    private ConfigManager configManager;
    private BiomeEventManager biomeEventManager;
    private TriggerManager triggerManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        configManager = new ConfigManager(this);
        configManager.loadConfig();
        
        biomeEventManager = new BiomeEventManager(this);
        triggerManager = new TriggerManager(this);
        
        getServer().getPluginManager().registerEvents(new BiomeEventListener(this), this);
        
        getCommand("dbe").setExecutor(new DBECommand(this));
        
        triggerManager.startTriggerChecker();
        
        getLogger().info("DynamicBiomeEvents has been enabled!");
        getLogger().info("Version: " + getDescription().getVersion());
        getLogger().info("API Version: " + getDescription().getAPIVersion());
    }
    
    @Override
    public void onDisable() {
        if (biomeEventManager != null) {
            biomeEventManager.stopAllEvents();
        }
        
        if (triggerManager != null) {
            triggerManager.stopTriggerChecker();
        }
        
        getLogger().info("DynamicBiomeEvents has been disabled!");
    }
    
    public static DynamicBiomeEvents getInstance() {
        return instance;
    }
    
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    public BiomeEventManager getBiomeEventManager() {
        return biomeEventManager;
    }
    
    public TriggerManager getTriggerManager() {
        return triggerManager;
    }
}
