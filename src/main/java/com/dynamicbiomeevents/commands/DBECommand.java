package com.dynamicbiomeevents.commands;

import com.dynamicbiomeevents.DynamicBiomeEvents;
import com.dynamicbiomeevents.models.BiomeEvent;
import com.dynamicbiomeevents.models.MobSpawnChange;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;

public class DBECommand implements CommandExecutor, TabCompleter {
    
    private final DynamicBiomeEvents plugin;
    
    public DBECommand(DynamicBiomeEvents plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelpMessage(sender);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "trigger":
                return handleTriggerCommand(sender, args);
            case "reset":
                return handleResetCommand(sender, args);
            case "list":
                return handleListCommand(sender, args);
            case "status":
                return handleStatusCommand(sender, args);
            case "reload":
                return handleReloadCommand(sender, args);
            default:
                sendHelpMessage(sender);
                return true;
        }
    }
    
    private boolean handleTriggerCommand(CommandSender sender, String[] args) {
        if (!sender.hasPermission("dbe.trigger")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission", null));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /dbe trigger <event> [biome]");
            return true;
        }
        
        String eventName = args[1];
        BiomeEvent event = plugin.getConfigManager().getEvent(eventName);
        
        if (event == null) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("event", eventName);
            sender.sendMessage(plugin.getConfigManager().getMessage("event-not-found", placeholders));
            return true;
        }
        
        String biomeName;
        if (args.length >= 3) {
            biomeName = args[2].toUpperCase();
            } else {
                if (sender instanceof Player) {
                    Player player = (Player) sender;
                    biomeName = player.getLocation().getBlock().getBiome().getKey().getKey().toUpperCase();
                } else {
                    sender.sendMessage("§cYou must specify a biome when using this command from console!");
                    return true;
                }
            }
        
        if (!event.affectsBiome(biomeName)) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("biome", biomeName);
            sender.sendMessage(plugin.getConfigManager().getMessage("biome-not-affected", placeholders));
            return true;
        }
        
        boolean success = plugin.getBiomeEventManager().triggerEvent(eventName, biomeName);
        if (success) {
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("event", eventName);
            placeholders.put("biome", biomeName);
            sender.sendMessage(plugin.getConfigManager().getMessage("event-triggered", placeholders));
        } else {
            sender.sendMessage("§cFailed to trigger event!");
        }
        
        return true;
    }
    
    private boolean handleResetCommand(CommandSender sender, String[] args) {
        if (!sender.hasPermission("dbe.reset")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission", null));
            return true;
        }
        
        if (args.length >= 2) {
            String biomeName = args[1].toUpperCase();
            if (plugin.getBiomeEventManager().hasActiveEvent(biomeName)) {
                plugin.getBiomeEventManager().stopEventForBiome(biomeName);
                sender.sendMessage("§aReset biome event for " + biomeName);
            } else {
                sender.sendMessage("§cNo active event found for biome " + biomeName);
            }
        } else {
            plugin.getBiomeEventManager().stopAllEvents();
            sender.sendMessage(plugin.getConfigManager().getMessage("event-reset", null));
        }
        
        return true;
    }
    
    private boolean handleListCommand(CommandSender sender, String[] args) {
        if (!sender.hasPermission("dbe.admin")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission", null));
            return true;
        }
        
        sender.sendMessage("§6=== DynamicBiomeEvents ===");
        sender.sendMessage("§eAvailable Events:");
        
        for (BiomeEvent event : plugin.getConfigManager().getEvents().values()) {
            String status = event.isActive() ? "§aActive" : "§7Inactive";
            sender.sendMessage("§f- §b" + event.getName() + " §f(" + status + "§f)");
            sender.sendMessage("  §7Biomes: §f" + String.join(", ", event.getBiomes()));
        }
        
        sender.sendMessage("§eActive Events:");
        Map<String, BiomeEvent> activeEvents = plugin.getBiomeEventManager().getActiveEvents();
        if (activeEvents.isEmpty()) {
            sender.sendMessage("§7None");
        } else {
            for (Map.Entry<String, BiomeEvent> entry : activeEvents.entrySet()) {
                sender.sendMessage("§f- §b" + entry.getValue().getName() + " §7in §f" + entry.getKey());
            }
        }
        
        return true;
    }
    
    private boolean handleStatusCommand(CommandSender sender, String[] args) {
        if (!sender.hasPermission("dbe.admin")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission", null));
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /dbe status <biome>");
            return true;
        }
        
        String biomeName = args[1].toUpperCase();
        BiomeEvent activeEvent = plugin.getBiomeEventManager().getActiveEvent(biomeName);
        
        sender.sendMessage("§6=== Biome Status: " + biomeName + " ===");
        
        if (activeEvent != null) {
            sender.sendMessage("§aActive Event: §f" + activeEvent.getName());
            sender.sendMessage("§aDuration: §f" + ((System.currentTimeMillis() - activeEvent.getStartTime()) / 1000) + "s");
            
            if (activeEvent.hasWeatherChange()) {
                sender.sendMessage("§aWeather Change: §f" + activeEvent.getWeatherChange().getType());
            }
            
            if (activeEvent.hasMobSpawnChange()) {
                MobSpawnChange mobChange = activeEvent.getMobSpawnChange();
                sender.sendMessage("§aMob Spawn Multiplier: §f" + mobChange.getSpawnRateMultiplier());
                sender.sendMessage("§aAdditional Mobs: §f" + mobChange.getAdditionalMobs().size());
                sender.sendMessage("§aDisabled Mobs: §f" + mobChange.getDisabledMobs().size());
            }
        } else {
            sender.sendMessage("§7No active events");
        }
        
        return true;
    }
    
    private boolean handleReloadCommand(CommandSender sender, String[] args) {
        if (!sender.hasPermission("dbe.admin")) {
            sender.sendMessage(plugin.getConfigManager().getMessage("no-permission", null));
            return true;
        }
        
        try {
            plugin.getConfigManager().reload();
            sender.sendMessage("§aConfiguration reloaded successfully!");
        } catch (Exception e) {
            sender.sendMessage("§cFailed to reload configuration: " + e.getMessage());
            plugin.getLogger().severe("Failed to reload configuration: " + e.getMessage());
        }
        
        return true;
    }
    
    private void sendHelpMessage(CommandSender sender) {
        sender.sendMessage("§6=== DynamicBiomeEvents Commands ===");
        sender.sendMessage("§e/dbe trigger <event> [biome] §7- Trigger a biome event");
        sender.sendMessage("§e/dbe reset [biome] §7- Reset biome events");
        sender.sendMessage("§e/dbe list §7- List all events");
        sender.sendMessage("§e/dbe status <biome> §7- Check biome status");
        sender.sendMessage("§e/dbe reload §7- Reload configuration");
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            completions.addAll(Arrays.asList("trigger", "reset", "list", "status", "reload"));
        } else if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            
            switch (subCommand) {
                case "trigger":
                    for (BiomeEvent event : plugin.getConfigManager().getEvents().values()) {
                        completions.add(event.getName());
                    }
                    break;
                case "reset":
                    completions.addAll(plugin.getBiomeEventManager().getActiveEvents().keySet());
                    break;
                case "status":
                    for (BiomeEvent event : plugin.getConfigManager().getEvents().values()) {
                        completions.addAll(event.getBiomes());
                    }
                    break;
            }
        } else if (args.length == 3 && "trigger".equals(args[0].toLowerCase())) {
            String eventName = args[1];
            BiomeEvent event = plugin.getConfigManager().getEvent(eventName);
            if (event != null) {
                completions.addAll(event.getBiomes());
            }
        }
        
        return completions;
    }
}
