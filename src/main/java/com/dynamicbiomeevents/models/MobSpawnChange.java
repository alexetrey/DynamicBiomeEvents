package com.dynamicbiomeevents.models;

import java.util.List;

public class MobSpawnChange {
    
    private final double spawnRateMultiplier;
    private final List<AdditionalMob> additionalMobs;
    private final List<String> disabledMobs;
    
    public MobSpawnChange(double spawnRateMultiplier, List<AdditionalMob> additionalMobs, 
                         List<String> disabledMobs) {
        this.spawnRateMultiplier = spawnRateMultiplier;
        this.additionalMobs = additionalMobs;
        this.disabledMobs = disabledMobs;
    }
    
    public double getSpawnRateMultiplier() {
        return spawnRateMultiplier;
    }
    
    public List<AdditionalMob> getAdditionalMobs() {
        return additionalMobs;
    }
    
    public List<String> getDisabledMobs() {
        return disabledMobs;
    }
    
    public boolean isMobDisabled(String mobType) {
        return disabledMobs.contains(mobType.toUpperCase());
    }
    
    public boolean areHostileMobsDisabled() {
        return disabledMobs.contains("HOSTILE");
    }
    
    public static class AdditionalMob {
        private final String type;
        private final int weight;
        private final int minLevel;
        private final int maxLevel;
        
        public AdditionalMob(String type, int weight, int minLevel, int maxLevel) {
            this.type = type;
            this.weight = weight;
            this.minLevel = minLevel;
            this.maxLevel = maxLevel;
        }
        
        public String getType() {
            return type;
        }
        
        public int getWeight() {
            return weight;
        }
        
        public int getMinLevel() {
            return minLevel;
        }
        
        public int getMaxLevel() {
            return maxLevel;
        }
    }
}