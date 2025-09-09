package com.dynamicbiomeevents.models;

public class EventTrigger {
    
    private final int dayCount;
    private final String timeOfDay;
    private final String weather;
    private final int dayOfMonth;
    private final boolean bossKill;
    
    public EventTrigger(int dayCount, String timeOfDay, String weather, 
                       int dayOfMonth, boolean bossKill) {
        this.dayCount = dayCount;
        this.timeOfDay = timeOfDay;
        this.weather = weather;
        this.dayOfMonth = dayOfMonth;
        this.bossKill = bossKill;
    }
    
    public boolean requiresDayCount() {
        return dayCount > 0;
    }
    
    public int getDayCount() {
        return dayCount;
    }
    
    public boolean requiresTimeOfDay() {
        return timeOfDay != null && !timeOfDay.isEmpty();
    }
    
    public String getTimeOfDay() {
        return timeOfDay;
    }
    
    public boolean requiresWeather() {
        return weather != null && !weather.isEmpty();
    }
    
    public String getWeather() {
        return weather;
    }
    
    public boolean requiresDayOfMonth() {
        return dayOfMonth > 0;
    }
    
    public int getDayOfMonth() {
        return dayOfMonth;
    }
    
    public boolean requiresBossKill() {
        return bossKill;
    }
    
    public boolean hasConditions() {
        return requiresDayCount() || requiresTimeOfDay() || 
               requiresWeather() || requiresDayOfMonth() || requiresBossKill();
    }
}