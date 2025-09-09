package com.dynamicbiomeevents.managers;

import com.dynamicbiomeevents.DynamicBiomeEvents;
import com.dynamicbiomeevents.models.BiomeEvent;
import com.dynamicbiomeevents.models.EventTrigger;
import com.dynamicbiomeevents.models.MobSpawnChange;
import com.dynamicbiomeevents.models.WeatherChange;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.*;

public class ConfigManager {
    
    private final DynamicBiomeEvents plugin;
    private FileConfiguration config;
    private Map<String, BiomeEvent> events;
    private int eventDuration;
    private boolean debug;
    private int checkInterval;
    
    public ConfigManager(DynamicBiomeEvents plugin) {
        this.plugin = plugin;
        this.events = new HashMap<>();
    }
    
    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        config = plugin.getConfig();
        
        eventDuration = config.getInt("general.event-duration", 30);
        debug = config.getBoolean("general.debug", false);
        checkInterval = config.getInt("general.check-interval", 200);
        
        loadEvents();
        
        if (debug) {
            plugin.getLogger().info("Loaded " + events.size() + " biome events from configuration");
        }
    }
    
    private void loadEvents() {
        events.clear();
        ConfigurationSection eventsSection = config.getConfigurationSection("events");
        
        if (eventsSection == null) {
            plugin.getLogger().warning("No events found in configuration!");
            return;
        }
        
        for (String eventName : eventsSection.getKeys(false)) {
            ConfigurationSection eventSection = eventsSection.getConfigurationSection(eventName);
            if (eventSection == null) continue;
            
            try {
                BiomeEvent event = loadBiomeEvent(eventName, eventSection);
                if (event != null) {
                    events.put(eventName, event);
                    if (debug) {
                        plugin.getLogger().info("Loaded event: " + eventName);
                    }
                }
            } catch (Exception e) {
                plugin.getLogger().severe("Failed to load event " + eventName + ": " + e.getMessage());
            }
        }
    }
    
    private BiomeEvent loadBiomeEvent(String name, ConfigurationSection section) {
        if (!section.getBoolean("enabled", false)) {
            return null;
        }
        
        List<String> biomeNames = section.getStringList("biomes");
        if (biomeNames.isEmpty()) {
            plugin.getLogger().warning("Event " + name + " has no biomes defined!");
            return null;
        }
        
        EventTrigger trigger = loadEventTrigger(section.getConfigurationSection("triggers"));
        if (trigger == null) {
            plugin.getLogger().warning("Event " + name + " has no valid triggers!");
            return null;
        }
        
        WeatherChange weatherChange = loadWeatherChange(section.getConfigurationSection("changes.weather"));
        MobSpawnChange mobSpawnChange = loadMobSpawnChange(section.getConfigurationSection("changes.mob-spawns"));
        
        return new BiomeEvent(name, biomeNames, trigger, weatherChange, mobSpawnChange);
    }
    
    private EventTrigger loadEventTrigger(ConfigurationSection section) {
        if (section == null) return null;
        
        int dayCount = section.getInt("day-count", 0);
        String timeOfDay = section.getString("time-of-day", "");
        String weather = section.getString("weather", "");
        int dayOfMonth = section.getInt("day-of-month", 0);
        boolean bossKill = section.getBoolean("boss-kill", false);
        
        return new EventTrigger(dayCount, timeOfDay, weather, dayOfMonth, bossKill);
    }
    
    private WeatherChange loadWeatherChange(ConfigurationSection section) {
        if (section == null || !section.getBoolean("enabled", false)) {
            return null;
        }
        
        String type = section.getString("type", "clear");
        int duration = section.getInt("duration", 1200);
        
        return new WeatherChange(type, duration);
    }
    
    private MobSpawnChange loadMobSpawnChange(ConfigurationSection section) {
        if (section == null || !section.getBoolean("enabled", false)) {
            return null;
        }
        
        double spawnRateMultiplier = section.getDouble("spawn-rate-multiplier", 1.0);
        
        List<MobSpawnChange.AdditionalMob> additionalMobs = new ArrayList<>();
        List<String> additionalMobsList = section.getStringList("additional-mobs");
        for (String mobString : additionalMobsList) {
            try {
                String[] parts = mobString.split(":");
                if (parts.length >= 4) {
                    String type = parts[0];
                    int weight = Integer.parseInt(parts[1]);
                    int minLevel = Integer.parseInt(parts[2]);
                    int maxLevel = Integer.parseInt(parts[3]);
                    additionalMobs.add(new MobSpawnChange.AdditionalMob(type, weight, minLevel, maxLevel));
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Invalid mob spawn configuration: " + mobString);
            }
        }
        
        List<String> disabledMobs = section.getStringList("disabled-mobs");
        
        return new MobSpawnChange(spawnRateMultiplier, additionalMobs, disabledMobs);
    }
    
    public Map<String, BiomeEvent> getEvents() {
        return events;
    }
    
    public BiomeEvent getEvent(String name) {
        return events.get(name);
    }
    
    public int getEventDuration() {
        return eventDuration;
    }
    
    public boolean isDebug() {
        return debug;
    }
    
    public int getCheckInterval() {
        return checkInterval;
    }
    
    public String getMessage(String key, Map<String, String> placeholders) {
        String message = config.getString("messages." + key, "&cMessage not found: " + key);
        
        if (placeholders != null) {
            for (Map.Entry<String, String> entry : placeholders.entrySet()) {
                message = message.replace("{" + entry.getKey() + "}", entry.getValue());
            }
        }
        
        return message.replace("&", "§");
    }
    
    public void reload() {
        loadConfig();
    }
}
