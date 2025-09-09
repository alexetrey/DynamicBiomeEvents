# DynamicBiomeEvents

A Minecraft plugin that dynamically alters biome behavior based on real-time in-game events.

## Features

- **Automatic Event Detection** - Detects server milestones like day count, boss kills, and festival times
- **Dynamic Biome Changes** - Modifies weather patterns, mob spawn rates, and mob types
- **Configurable Events** - Full configuration support via `config.yml`
- **Admin Commands** - Manual event triggering and management
- **Boss Bar Integration** - Visual feedback for active events
- **1.21+ Support** - Optimized for Minecraft 1.21+ and JDK 21+

## Commands

- `/dbe trigger <event> [biome]` - Manually trigger a biome event
- `/dbe reset [biome]` - Reset biome events
- `/dbe list` - List all events
- `/dbe status <biome>` - Check biome status
- `/dbe reload` - Reload configuration

## Permissions

- `dbe.admin` - Access to all commands (default: op)
- `dbe.trigger` - Trigger events (default: op)
- `dbe.reset` - Reset events (default: op)

## Installation

1. Download the latest JAR from releases
2. Place it in your server's `plugins` folder
3. Restart your server
4. Configure the plugin via `config.yml`

## Building

```bash
./gradlew clean jar
```

## Requirements

- **Minecraft**: 1.21+
- **Server Software**: Spigot/Paper
- **Java**: JDK 21+

## License

MIT License
