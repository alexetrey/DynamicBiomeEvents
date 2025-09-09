package com.dynamicbiomeevents.models;

import java.util.List;

public class BiomeEvent {
    
    private final String name;
    private final List<String> biomes;
    private final EventTrigger trigger;
    private final WeatherChange weatherChange;
    private final MobSpawnChange mobSpawnChange;
    private boolean active;
    private long startTime;
    
    public BiomeEvent(String name, List<String> biomes, EventTrigger trigger, 
                     WeatherChange weatherChange, MobSpawnChange mobSpawnChange) {
        this.name = name;
        this.biomes = biomes;
        this.trigger = trigger;
        this.weatherChange = weatherChange;
        this.mobSpawnChange = mobSpawnChange;
        this.active = false;
        this.startTime = 0;
    }
    
    public boolean affectsBiome(String biomeName) {
        return biomes.contains(biomeName.toUpperCase());
    }
    
    public void activate() {
        this.active = true;
        this.startTime = System.currentTimeMillis();
    }
    
    public void deactivate() {
        this.active = false;
        this.startTime = 0;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public String getName() {
        return name;
    }
    
    public List<String> getBiomes() {
        return biomes;
    }
    
    public EventTrigger getTrigger() {
        return trigger;
    }
    
    public WeatherChange getWeatherChange() {
        return weatherChange;
    }
    
    public MobSpawnChange getMobSpawnChange() {
        return mobSpawnChange;
    }
    
    public boolean hasWeatherChange() {
        return weatherChange != null;
    }
    
    public boolean hasMobSpawnChange() {
        return mobSpawnChange != null;
    }
}
