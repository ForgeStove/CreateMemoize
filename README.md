<!--suppress HtmlDeprecatedAttribute -->
<p align="center">
  <!--suppress CheckImageSize -->
  <img src=".idea/icon.png" alt="Logo" width="200">
</p>

[![CurseForge](https://img.shields.io/curseforge/dt/1866968?logo=curseforge&label=&suffix=%20&style=flat&color=242629&labelColor=e04e14&logoColor=1c1c1c)](https://www.curseforge.com/minecraft/mc-mods/create-memoize)
[![License](https://img.shields.io/github/license/ForgeStove/CreateMemoize?style=flat&color=900c3f)](https://github.com/ForgeStove/CreateMemoize?tab=readme-ov-file#MIT-1-ov-file)
[![Afdian](https://afdian.moeci.com/17/badge.svg)](https://ifdian.net/a/ForgeStove)

[English](README.md) | [简体中文](README.zh-CN.md)

## Overview

Create: Memoize is a Create addon mod that makes more optimizations to Create's server-side performance without changing mechanics.

## Installation

Create: Memoize requires Create. It must be installed on both the server and the client. The core optimizations only need to be installed
on the server, and clients can join without the mod. The contraption memory leak fix takes effect only when the mod is also installed on
the client.

### Why Choose Create: Memoize?

Create: Memoize is for players who want better Create performance without changing gameplay. It does not alter recipes, mechanics, or
visuals. Instead, it reduces unnecessary overhead by caching repeated ingredient and recipe lookups, optimizing the high-frequency belt and
fan processing paths, skipping ineffective particle generation on the server, and fixing contraption POI synchronization and client-side
rendering resource leaks.

Every optimization has its own toggle in the config, so you can disable only the affected feature if another mod conflicts.

## Configuration

### Server

| Category     | Option                      | Description                                                                                                                 |
|--------------|-----------------------------|-----------------------------------------------------------------------------------------------------------------------------|
| Recipes      | Ingredient cache            | Indexes large vanilla ingredient lists and leaves custom ingredient matching to NeoForge                                    |
| Recipes      | Saw recipe cache            | Caches saw input candidates and rechecks filters and add-on recipes                                                         |
| Recipes      | Deployer recipe cache       | Caches standard lookups while preserving recipe search events and sequenced assembly                                        |
| Recipes      | Emptying recipe cache       | Caches matching standard emptying recipes and preserves custom fluid handling                                               |
| Kinetics     | Belt optimization           | Checks processing blocks above belt segments first, skips lookups for empty segments, and processes only items within range |
| Kinetics     | Fan processing timer        | Records fan processing time in memory                                                                                       |
| Kinetics     | Skip server particles       | Skips ineffective particle generation on the server                                                                         |
| Logistics    | Factory gauge summary cache | Reuses stock summaries only when all links use standard packagers with versioned inventories                                |
| Logistics    | Skip inactive panels        | Skips stock checks for inactive panels while keeping request timers and promises running                                    |
| Contraptions | Contraption POI sync fix    | Prevents contraptions from restoring stale points of interest when a removed block is replaced                              |

### Client

| Category     | Option                      | Description                                                                                                                              |
|--------------|-----------------------------|------------------------------------------------------------------------------------------------------------------------------------------|
| Contraptions | Contraption memory leak fix | Stops Flywheel from creating managers for client-side virtual render worlds and releases resources when contraption entities are removed |
