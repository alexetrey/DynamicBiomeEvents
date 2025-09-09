package com.dynamicbiomeevents.managers;

import com.dynamicbiomeevents.DynamicBiomeEvents;
import com.dynamicbiomeevents.models.BiomeEvent;
import com.dynamicbiomeevents.models.EventTrigger;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class TriggerManager implements Listener {
    
    private final DynamicBiomeEvents plugin;
    private BukkitTask triggerTask;
    private final Set<String> triggeredBossKills;
    
    public TriggerManager(DynamicBiomeEvents plugin) {
        this.plugin = plugin;
        this.triggeredBossKills = new HashSet<>();
        
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }
    
    public void startTriggerChecker() {
        if (triggerTask != null) {
            triggerTask.cancel();
        }
        
        triggerTask = new BukkitRunnable() {
            @Override
            public void run() {
                checkTriggers();
            }
        }.runTaskTimer(plugin, 0L, plugin.getConfigManager().getCheckInterval());
        
        if (plugin.getConfigManager().isDebug()) {
            plugin.getLogger().info("Started trigger checker with interval: " + 
                plugin.getConfigManager().getCheckInterval() + " ticks");
        }
    }
    
    public void stopTriggerChecker() {
        if (triggerTask != null) {
            triggerTask.cancel();
            triggerTask = null;
        }
    }
    
    private void checkTriggers() {
        for (BiomeEvent event : plugin.getConfigManager().getEvents().values()) {
            if (!event.isActive()) {
                checkEventTrigger(event);
            }
        }
    }
    
    private void checkEventTrigger(BiomeEvent event) {
        EventTrigger trigger = event.getTrigger();
        if (trigger == null || !trigger.hasConditions()) {
            return;
        }
        
        boolean shouldTrigger = true;
        
        if (trigger.requiresDayCount() && shouldTrigger) {
            shouldTrigger = checkDayCountTrigger(trigger.getDayCount());
        }
        
        if (trigger.requiresTimeOfDay() && shouldTrigger) {
            shouldTrigger = checkTimeOfDayTrigger(trigger.getTimeOfDay());
        }
        
        if (trigger.requiresWeather() && shouldTrigger) {
            shouldTrigger = checkWeatherTrigger(trigger.getWeather());
        }
        
        if (trigger.requiresDayOfMonth() && shouldTrigger) {
            shouldTrigger = checkDayOfMonthTrigger(trigger.getDayOfMonth());
        }
        
        if (trigger.requiresBossKill() && shouldTrigger) {
            shouldTrigger = checkBossKillTrigger();
        }
        
        if (shouldTrigger) {
            triggerEventForAllBiomes(event);
        }
    }
    
    private boolean checkDayCountTrigger(int requiredDays) {
        for (World world : Bukkit.getWorlds()) {
            long worldTime = world.getFullTime();
            long days = worldTime / 24000L;
            
            if (days > 0 && days % requiredDays == 0) {
                return true;
            }
        }
        return false;
    }
    
    private boolean checkTimeOfDayTrigger(String timeOfDay) {
        for (World world : Bukkit.getWorlds()) {
            long worldTime = world.getTime();
            
            switch (timeOfDay.toLowerCase()) {
                case "day":
                    return worldTime >= 0 && worldTime < 12000;
                case "night":
                    return worldTime >= 12000 && worldTime < 24000;
                case "dawn":
                    return worldTime >= 0 && worldTime < 3000;
                case "dusk":
                    return worldTime >= 18000 && worldTime < 24000;
                default:
                    return false;
            }
        }
        return false;
    }
    
    private boolean checkWeatherTrigger(String weather) {
        for (World world : Bukkit.getWorlds()) {
            switch (weather.toLowerCase()) {
                case "clear":
                    return !world.hasStorm() && !world.isThundering();
                case "rain":
                    return world.hasStorm() && !world.isThundering();
                case "thunder":
                    return world.isThundering();
                default:
                    return false;
            }
        }
        return false;
    }
    
    private boolean checkDayOfMonthTrigger(int dayOfMonth) {
        Calendar calendar = Calendar.getInstance();
        int currentDay = calendar.get(Calendar.DAY_OF_MONTH);
        return currentDay == dayOfMonth;
    }
    
    private boolean checkBossKillTrigger() {
        return !triggeredBossKills.isEmpty();
    }
    
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        EntityType entityType = entity.getType();
        
        if (isBoss(entityType)) {
            String bossName = entityType.name();
            triggeredBossKills.add(bossName);
            
            if (plugin.getConfigManager().isDebug()) {
                plugin.getLogger().info("Boss killed: " + bossName);
            }
            
            new BukkitRunnable() {
                @Override
                public void run() {
                    triggeredBossKills.remove(bossName);
                }
            }.runTaskLater(plugin, 100L);
        }
    }
    
    private boolean isBoss(EntityType entityType) {
        return entityType == EntityType.ENDER_DRAGON ||
               entityType == EntityType.WITHER ||
               entityType == EntityType.ELDER_GUARDIAN ||
               entityType == EntityType.WARDEN;
    }
    
    private void triggerEventForAllBiomes(BiomeEvent event) {
        for (String biomeName : event.getBiomes()) {
            if (hasPlayersInBiome(biomeName)) {
                plugin.getBiomeEventManager().triggerEvent(event.getName(), biomeName);
            }
        }
    }
    
    private boolean hasPlayersInBiome(String biomeName) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (isPlayerInBiome(player, biomeName)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean isPlayerInBiome(Player player, String biomeName) {
        return player.getLocation().getBlock().getBiome().getKey().getKey().toUpperCase().equalsIgnoreCase(biomeName);
    }
}