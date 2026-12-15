<!--suppress HtmlDeprecatedAttribute -->
<p align="center">
  <!--suppress CheckImageSize -->
  <img src=".idea/icon.png" alt="Logo" width="200">
</p>

[![CurseForge](https://img.shields.io/curseforge/dt/1866968?logo=curseforge&label=&suffix=%20&style=flat&color=242629&labelColor=e04e14&logoColor=1c1c1c)](https://www.curseforge.com/minecraft/mc-mods/create-memoize)
[![License](https://img.shields.io/github/license/ForgeStove/CreateMemoize?style=flat&color=900c3f)](https://github.com/ForgeStove/CreateMemoize?tab=readme-ov-file#MIT-1-ov-file)
[![Afdian](https://afdian.moeci.com/17/badge.svg)](https://ifdian.net/a/ForgeStove)

[English](README.md) | [简体中文](README.zh-CN.md)

Create: Memoize is a free and open-source Minecraft mod that makes more optimizations to Create's server-side performance without changing
vanilla mechanics, and fixes memory leaks and POI errors related to contraptions. The core optimizations only need to be installed on the
server, and clients can join without it. The contraption memory leak fix takes effect only when the mod is also installed on the client.

## Installation

Create: Memoize requires NeoForge and Create. Place the jar in the `mods` folder of your server. In single-player, install it on the client
as usual; the integrated server loads it there. To fix contraption-related client memory leaks in multiplayer, install the mod on the client
as well.

### Why Choose Create: Memoize?

Create: Memoize is a drop-in mod for players who want better performance from Create without changing gameplay. It does not alter recipes,
mechanics, or visuals. It caches repeated ingredient and recipe lookups, tightens belt and fan processing hot paths, skips particle work
the server never needs, and fixes contraption POI synchronization and client-side rendering resource leaks.

Every optimization has its own toggle in the config, so you can disable any of them if another mod conflicts.

## Configuration

The config is split into server-side and client-side files.

### Server

| Category | Option                     | Description                                                                                                                 |
|----------|----------------------------|-----------------------------------------------------------------------------------------------------------------------------|
| Vanilla  | Ingredient cache           | Caches and reuses resolved ingredients                                                                                      |
| Create   | Saw recipe cache           | Caches saw recipe lookups                                                                                                   |
| Create   | Deployer recipe cache      | Caches deployer recipe lookups                                                                                              |
| Create   | Emptying recipe cache      | Caches the emptying recipe for the current item                                                                             |
| Create   | Belt optimization          | Checks processing blocks above belt segments first, skips lookups for empty segments, and processes only items within range |
| Create   | Fan processing timer       | Times fan processing in memory                                                                                              |
| Create   | Server particles           | Skips ineffective particle generation on the server                                                                         |
| Create   | Factory gauge summary      | Reuses a network's stock summary until the linked inventories change                                                        |
| Create   | Inactive panel skip        | Skips stock checks and requests for unused factory gauge slots                                                              |
| Create   | Contraption POI sync fix   | Updates POI data synchronously when contraptions remove blocks to avoid POI mismatch errors and desync                      |

### Client

| Category | Option                        | Description                                                                                                                        |
|----------|-------------------------------|------------------------------------------------------------------------------------------------------------------------------------|
| Create   | Contraption memory leak fix  | Stops Flywheel from creating managers for client-side virtual render worlds and releases resources when contraption entities are removed |

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.x
- Create 6.0.10
- Java 21

## License

Create: Memoize is licensed under the [MIT License](LICENSE).
