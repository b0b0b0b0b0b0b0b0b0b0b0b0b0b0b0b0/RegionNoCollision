# RegionNoCollision

> [Русская версия](../../README.md)

Turns off player pushing in the **WorldGuard** regions you choose. Nobody gets shoved at spawn, and the rest of the server stays vanilla.

## Features

- **Its own WorldGuard flag**, `player-collision`: one command per region
- **No delay**: entering and leaving a region applies instantly, a flag change takes about a second
- **Prefixes stay**: if a player is already in a scoreboard team, its prefix, suffix and color are kept
- **Works with TAB** and with plugins that give each player their own scoreboard
- **Languages**: Russian and English included, you can add more
- **Notifications** on entering and leaving: chat or action bar, off by default

## Requirements

- Paper **1.18.2** or newer (Spigot and Folia are not supported)
- Java **17** or newer, unless your server version needs a later one
- WorldGuard **7.0.7** or newer, and WorldEdit
- TAB is optional

Tested on Paper 1.18.2, including with TAB 6.2.1. On Paper 26.3, startup and commands were tested.

## Installation

1. Put `RegionNoCollision-1.0.jar` into the `plugins` folder.
2. Restart the server. The first start needs internet access: the server downloads the Elytrium Serializer library itself.
3. Turn off pushing in a region:

```
/rg flag spawn player-collision deny
```

Return to vanilla behavior:

```
/rg flag spawn player-collision
```

Use the `__global__` region for a whole world.

## Commands

| Command | What it does |
|---|---|
| `/rnc help` | lists the commands |
| `/rnc status [player]` | shows whether pushing is off for a player |
| `/rnc reload` | reloads settings and languages |

The full command name is `/regionnocollision`.

## Permissions

| Permission | What it gives | Default |
|---|---|---|
| `regionnocollision.admin` | all commands | op |
| `regionnocollision.command.reload` | `/rnc reload` | op |
| `regionnocollision.command.status` | `/rnc status` | op |
| `regionnocollision.bypass` | keeps pushing even in a protected region | nobody |

`regionnocollision.bypass` only works with `bypass-enabled: true`. The `*` permission includes it too.

## Settings

`plugins/RegionNoCollision/config.yml`

| Setting | Value | Default |
|---|---|---|
| `locale.mode` | `CLIENT`: the player's client language, `SERVER`: one language for everyone | `CLIENT` |
| `locale.server-locale` | language for `SERVER` mode, the console, and players whose language has no file | `ru` |
| `notifications` | `NONE`, `CHAT` or `ACTION_BAR` | `NONE` |
| `bypass-enabled` | whether the bypass permission is used | `false` |
| `sync-interval-ticks` | how often scoreboard teams are checked, 20 ticks = 1 second | `20` |

Texts are in `lang/ru.yml` and `lang/en.yml`. To add a language, copy `en.yml` to `lang/<code>.yml` and run `/rnc reload`. Colors: `&a` and `&#D8B4FE`.

If the config has an error, `/rnc reload` reports it and the plugin keeps running with the previous settings.

## How it works

A player inside the region is put into a scoreboard team with `collisionRule: never`. If they already have a team, the plugin creates a copy of it ending in `~rnc` and returns them to the original when they leave.

## Good to know

- Mobs still push each other; only pushing that involves players is turned off.
- Knockback from hits is not changed.
- If a scoreboard team has friendly fire disabled, a player inside the region and a teammate outside are temporarily in different teams and can hit each other where PvP is allowed.

## Building

Requires JDK 17 or newer.

```
./gradlew build
```

The jar appears in `build/libs`.

Author: b0b0b0
