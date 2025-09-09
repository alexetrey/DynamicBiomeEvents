package com.dynamicbiomeevents.listeners;

import com.dynamicbiomeevents.DynamicBiomeEvents;
import com.dynamicbiomeevents.models.MobSpawnChange;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;
import java.util.Random;

public class BiomeEventListener implements Listener {
    
    private final DynamicBiomeEvents plugin;
    private final Random random;
    
    public BiomeEventListener(DynamicBiomeEvents plugin) {
        this.plugin = plugin;
        this.random = new Random();
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (event.isCancelled()) {
            return;
        }
        
        Location location = event.getLocation();
        String biomeName = location.getBlock().getBiome().getKey().getKey().toUpperCase();
        
        if (!plugin.getBiomeEventManager().hasActiveEvent(biomeName)) {
            return;
        }
        
        LivingEntity entity = event.getEntity();
        EntityType entityType = entity.getType();
        String mobType = entityType.name();
        
        if (plugin.getBiomeEventManager().isMobDisabled(biomeName, mobType)) {
            event.setCancelled(true);
            return;
        }
        
        if (plugin.getBiomeEventManager().isMobDisabled(biomeName, "HOSTILE") && 
            isHostileMob(entityType)) {
            event.setCancelled(true);
            return;
        }
        
        double multiplier = plugin.getBiomeEventManager().getMobSpawnMultiplier(biomeName);
        if (multiplier < 1.0 && random.nextDouble() > multiplier) {
            event.setCancelled(true);
            return;
        }
        
        List<MobSpawnChange.AdditionalMob> additionalMobs = 
            plugin.getBiomeEventManager().getAdditionalMobs(biomeName);
        
        if (!additionalMobs.isEmpty()) {
            spawnAdditionalMobs(location, additionalMobs);
        }
    }
    
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location from = event.getFrom();
        Location to = event.getTo();
        
        if (to == null) return;
        
        String fromBiome = from.getBlock().getBiome().getKey().getKey().toUpperCase();
        String toBiome = to.getBlock().getBiome().getKey().getKey().toUpperCase();
        
        if (!fromBiome.equals(toBiome)) {
            if (plugin.getBiomeEventManager().hasActiveEvent(fromBiome)) {
                plugin.getBiomeEventManager().removePlayerFromBossBar(player, fromBiome);
            }
            
            if (plugin.getBiomeEventManager().hasActiveEvent(toBiome)) {
                plugin.getBiomeEventManager().addPlayerToBossBar(player, toBiome);
            }
        }
    }
    
    private void spawnAdditionalMobs(Location location, List<MobSpawnChange.AdditionalMob> additionalMobs) {
        World world = location.getWorld();
        if (world == null) return;
        
        for (MobSpawnChange.AdditionalMob additionalMob : additionalMobs) {
            if (random.nextInt(100) < additionalMob.getWeight()) {
                try {
                    EntityType entityType = EntityType.valueOf(additionalMob.getType());
                    
                    Location spawnLocation = findSpawnLocation(location, 10);
                    if (spawnLocation != null) {
                        LivingEntity entity = (LivingEntity) world.spawnEntity(spawnLocation, entityType);
                        
                        if (entity instanceof org.bukkit.entity.Mob) {
                            org.bukkit.entity.Mob mob = (org.bukkit.entity.Mob) entity;
                            int level = random.nextInt(additionalMob.getMaxLevel() - additionalMob.getMinLevel() + 1) 
                                      + additionalMob.getMinLevel();
                            
                            applyMobLevel(mob, level);
                        }
                        
                        if (plugin.getConfigManager().isDebug()) {
                            plugin.getLogger().info("Spawned additional mob: " + additionalMob.getType() + 
                                " at " + spawnLocation);
                        }
                    }
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid mob type in configuration: " + additionalMob.getType());
                }
            }
        }
    }
    
    private Location findSpawnLocation(Location center, int radius) {
        World world = center.getWorld();
        if (world == null) return null;
        
        for (int attempts = 0; attempts < 10; attempts++) {
            double x = center.getX() + (random.nextDouble() - 0.5) * radius * 2;
            double z = center.getZ() + (random.nextDouble() - 0.5) * radius * 2;
            double y = world.getHighestBlockYAt((int) x, (int) z) + 1;
            
            Location spawnLocation = new Location(world, x, y, z);
            
            if (isSafeSpawnLocation(spawnLocation)) {
                return spawnLocation;
            }
        }
        
        return center;
    }
    
    private boolean isSafeSpawnLocation(Location location) {
        World world = location.getWorld();
        if (world == null) return false;
        
        Location below = location.clone().subtract(0, 1, 0);
        if (below.getBlock().getType().isAir()) {
            return false;
        }
        
        if (!location.getBlock().getType().isAir()) {
            return false;
        }
        
        Location above = location.clone().add(0, 1, 0);
        if (!above.getBlock().getType().isAir()) {
            return false;
        }
        
        return true;
    }
    
    private void applyMobLevel(org.bukkit.entity.Mob mob, int level) {
        if (level > 1) {
            mob.setHealth(mob.getHealth() * level);
            
            if (mob instanceof org.bukkit.entity.Zombie || 
                mob instanceof org.bukkit.entity.Skeleton) {
                var speedAttribute = mob.getAttribute(org.bukkit.attribute.Attribute.MOVEMENT_SPEED);
                if (speedAttribute != null) {
                    speedAttribute.setBaseValue(speedAttribute.getBaseValue() * (1 + level * 0.1));
                }
            }
        }
    }
    
    private boolean isHostileMob(EntityType entityType) {
        return entityType == EntityType.ZOMBIE ||
               entityType == EntityType.SKELETON ||
               entityType == EntityType.SPIDER ||
               entityType == EntityType.CREEPER ||
               entityType == EntityType.ENDERMAN ||
               entityType == EntityType.WITCH ||
               entityType == EntityType.PILLAGER ||
               entityType == EntityType.VINDICATOR ||
               entityType == EntityType.EVOKER ||
               entityType == EntityType.VEX ||
               entityType == EntityType.HUSK ||
               entityType == EntityType.STRAY ||
               entityType == EntityType.DROWNED ||
               entityType == EntityType.PHANTOM ||
               entityType == EntityType.WARDEN;
    }
}