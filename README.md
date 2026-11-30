# TabMod (NeoForge 1.21.1)

A **100% server-side** configurable TAB list mod for Minecraft `1.21.1` (NeoForge). Players do **not** need to install anything on their client.

## Features
- **Custom Header & Footer:** Supports `&` color codes and live placeholders.
- **Per-Player Ping Display:** Shows color-coded ping (`ms`) next to every player in the TAB list.
- **Live Server Metrics:** Displays real-time **TPS**, **MSPT**, and **Online/Max** player count.
- **Hot Reload:** Edit `/config/tabmod.json` and apply changes without restarting the server.

## Installation
1. Place `tabmod-1.0.0.jar` into the server's `/mods` directory.
2. Start the server once to generate `/config/tabmod.json`.

## Configuration (`/config/tabmod.json`)
```json
{
  "updateIntervalTicks": 40,
  "header": [
    "&6&lXZSMP &7| &fCreate + VoiceChat",
    "&7-----------------------------"
  ],
  "footer": [
    "&7-----------------------------",
    "&7TPS: %tps_color%%tps% &8| &7MSPT: &f%mspt%ms &8| &7Online: &b%online%&7/&f%max%"
  ],
  "playerFormat": "%player% &7[%ping_color%%ping%ms&7]"
}
```

### Placeholders
- `%tps%`, `%tps_color%` — Current TPS and color (`§a` ≥ 18, `§e` ≥ 15, `§c` < 15)
- `%mspt%` — Average milliseconds per tick
- `%online%`, `%max%` — Online and max player counts
- `%player%`, `%ping%`, `%ping_color%` — Player name, ping in ms, and color (`§a` < 80ms, `§e` < 150ms, `§c` ≥ 150ms)

## Admin Commands (OP / Level 2+)
| Command | Description |
|---|---|
| `/tabmod reload` | Reloads `/config/tabmod.json` and refreshes TAB for all players. |

## Building
```bash
gradle build
```
Output JAR: `build/libs/tabmod-1.0.0.jar`
