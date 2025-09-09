package com.dynamicbiomeevents.models;

public class WeatherChange {
    
    private final String type;
    private final int duration;
    
    public WeatherChange(String type, int duration) {
        this.type = type;
        this.duration = duration;
    }
    
    public String getType() {
        return type;
    }
    
    public int getDuration() {
        return duration;
    }
    
    public boolean isClear() {
        return "clear".equalsIgnoreCase(type);
    }
    
    public boolean isRain() {
        return "rain".equalsIgnoreCase(type);
    }
    
    public boolean isThunder() {
        return "thunder".equalsIgnoreCase(type);
    }
}