package com.dynamicbiomeevents.managers;

import com.dynamicbiomeevents.DynamicBiomeEvents;
import com.dynamicbiomeevents.models.BiomeEvent;
import com.dynamicbiomeevents.models.WeatherChange;
import com.dynamicbiomeevents.models.MobSpawnChange;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WeatherType;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class BiomeEventManager {
    
    private final DynamicBiomeEvents plugin;
    private final Map<String, BiomeEvent> activeEvents;
    private final Map<String, BossBar> eventBossBars;
    private final Map<String, BukkitTask> eventTasks;
    
    public BiomeEventManager(DynamicBiomeEvents plugin) {
        this.plugin = plugin;
        this.activeEvents = new HashMap<>();
        this.eventBossBars = new HashMap<>();
        this.eventTasks = new HashMap<>();
    }
    
    public boolean triggerEvent(String eventName, String biomeName) {
        BiomeEvent event = plugin.getConfigManager().getEvent(eventName);
        if (event == null) {
            return false;
        }
        
        if (!event.affectsBiome(biomeName)) {
            return false;
        }
        
        stopEventForBiome(biomeName);
        
        event.activate();
        activeEvents.put(biomeName, event);
        
        if (event.hasWeatherChange()) {
            applyWeatherChange(biomeName, event.getWeatherChange());
        }
        
        createEventBossBar(eventName, biomeName);
        
        startEventTask(eventName, biomeName);
        
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("event", eventName);
        placeholders.put("biome", biomeName);
        String message = plugin.getConfigManager().getMessage("event-triggered", placeholders);
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isPlayerInBiome(player, biomeName)) {
                player.sendMessage(message);
            }
        }
        
        if (plugin.getConfigManager().isDebug()) {
            plugin.getLogger().info("Triggered event " + eventName + " for biome " + biomeName);
        }
        
        return true;
    }
    
    public void stopEventForBiome(String biomeName) {
        BiomeEvent event = activeEvents.remove(biomeName);
        if (event != null) {
            event.deactivate();
            
            BossBar bossBar = eventBossBars.remove(biomeName);
            if (bossBar != null) {
                bossBar.removeAll();
            }
            
            BukkitTask task = eventTasks.remove(biomeName);
            if (task != null) {
                task.cancel();
            }
            
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("event", event.getName());
            placeholders.put("biome", biomeName);
            String message = plugin.getConfigManager().getMessage("event-ended", placeholders);
            
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (isPlayerInBiome(player, biomeName)) {
                    player.sendMessage(message);
                }
            }
            
            if (plugin.getConfigManager().isDebug()) {
                plugin.getLogger().info("Stopped event " + event.getName() + " for biome " + biomeName);
            }
        }
    }
    
    public void stopAllEvents() {
        for (String biomeName : new ArrayList<>(activeEvents.keySet())) {
            stopEventForBiome(biomeName);
        }
    }
    
    public BiomeEvent getActiveEvent(String biomeName) {
        return activeEvents.get(biomeName);
    }
    
    public boolean hasActiveEvent(String biomeName) {
        return activeEvents.containsKey(biomeName);
    }
    
    public Map<String, BiomeEvent> getActiveEvents() {
        return new HashMap<>(activeEvents);
    }
    
    private void applyWeatherChange(String biomeName, WeatherChange weatherChange) {
        for (World world : Bukkit.getWorlds()) {
            for (Player player : world.getPlayers()) {
                if (isPlayerInBiome(player, biomeName)) {
                    if (weatherChange.isClear()) {
                        player.setPlayerWeather(WeatherType.CLEAR);
                    } else if (weatherChange.isRain()) {
                        player.setPlayerWeather(WeatherType.DOWNFALL);
                    } else if (weatherChange.isThunder()) {
                        player.setPlayerWeather(WeatherType.DOWNFALL);
                        world.setThundering(true);
                    }
                }
            }
        }
    }
    
    private void createEventBossBar(String eventName, String biomeName) {
        BossBar bossBar = Bukkit.createBossBar(
            "§6" + eventName + " §7in §b" + biomeName,
            BarColor.RED,
            BarStyle.SOLID
        );
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isPlayerInBiome(player, biomeName)) {
                bossBar.addPlayer(player);
            }
        }
        
        eventBossBars.put(biomeName, bossBar);
    }
    
    private void startEventTask(String eventName, String biomeName) {
        int duration = plugin.getConfigManager().getEventDuration();
        if (duration <= 0) {
            return;
        }
        
        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                stopEventForBiome(biomeName);
            }
        }.runTaskLater(plugin, duration * 60 * 20L);
        
        eventTasks.put(biomeName, task);
    }
    
    private boolean isPlayerInBiome(Player player, String biomeName) {
        Location location = player.getLocation();
        String playerBiome = location.getBlock().getBiome().getKey().getKey().toUpperCase();
        return playerBiome.equalsIgnoreCase(biomeName);
    }
    
    public double getMobSpawnMultiplier(String biomeName) {
        BiomeEvent event = activeEvents.get(biomeName);
        if (event != null && event.hasMobSpawnChange()) {
            return event.getMobSpawnChange().getSpawnRateMultiplier();
        }
        return 1.0;
    }
    
    public boolean isMobDisabled(String biomeName, String mobType) {
        BiomeEvent event = activeEvents.get(biomeName);
        if (event != null && event.hasMobSpawnChange()) {
            return event.getMobSpawnChange().isMobDisabled(mobType);
        }
        return false;
    }
    
    public List<MobSpawnChange.AdditionalMob> getAdditionalMobs(String biomeName) {
        BiomeEvent event = activeEvents.get(biomeName);
        if (event != null && event.hasMobSpawnChange()) {
            return event.getMobSpawnChange().getAdditionalMobs();
        }
        return new ArrayList<>();
    }
    
    public void addPlayerToBossBar(Player player, String biomeName) {
        BossBar bossBar = eventBossBars.get(biomeName);
        if (bossBar != null) {
            bossBar.addPlayer(player);
        }
    }
    
    public void removePlayerFromBossBar(Player player, String biomeName) {
        BossBar bossBar = eventBossBars.get(biomeName);
        if (bossBar != null) {
            bossBar.removePlayer(player);
        }
    }
}