# RegionNoCollision

> [Русская версия](../../README.md)

Adds a `player-collision` flag to **WorldGuard** that turns off player pushing in a region. No config, no commands, no permissions: install it and set the flag.

## Usage

Turn off pushing at spawn:

```
/rg flag spawn player-collision deny
```

Return to vanilla behavior:

```
/rg flag spawn player-collision
```

| Value | Result |
|---|---|
| `deny` | players do not push each other |
| `allow` or flag not set | vanilla pushing |

The flag applies in about a second, no relog needed. Use the `__global__` region for a whole world. WorldGuard itself controls who may change flags.

## Requirements

- Paper **1.18.2** or newer (Spigot and Folia are not supported)
- WorldGuard **7.0.7** or newer, and WorldEdit

Tested on Paper 1.21.10 with real players and on Paper 1.18.2 with bots, including with TAB 6.2.1. On Paper 26.3, only startup was tested.

## How it works

A player inside the region is put into a scoreboard team with `collisionRule: never`. If they already have a team, the plugin creates a copy of it ending in `~rnc` with the same prefix, suffix and color, and returns them to the original when they leave. If TAB is installed, the rule is also set through its API.

## Good to know

- Mobs still push each other; only pushing that involves players is turned off.
- Knockback from hits is not changed.
- If a scoreboard team has friendly fire disabled, a player inside the region and a teammate outside are temporarily in different teams and can hit each other where PvP is allowed.

## Building

```
./gradlew build
```

Requires JDK 17 or newer. The jar appears in `build/libs`.
