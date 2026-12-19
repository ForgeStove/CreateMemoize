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

| Category | Option                      | Description                                                                                                                 |
|----------|-----------------------------|-----------------------------------------------------------------------------------------------------------------------------|
| Vanilla  | Ingredient cache            | Caches and reuses resolved ingredients                                                                                      |
| Create   | Saw recipe cache            | Caches saw recipe lookups                                                                                                   |
| Create   | Deployer recipe cache       | Caches deployer recipe lookups                                                                                              |
| Create   | Emptying recipe cache       | Caches the emptying recipe for the current item                                                                             |
| Create   | Belt optimization           | Checks processing blocks above belt segments first, skips lookups for empty segments, and processes only items within range |
| Create   | Fan processing timer        | Records fan processing time in memory                                                                                       |
| Create   | Skip server particles       | Skips ineffective particle generation on the server                                                                         |
| Create   | Factory gauge summary cache | Reuses a network's stock summary while linked inventories stay unchanged                                                    |
| Create   | Skip inactive panels        | Skips stock checks and request logic for unused factory gauge slots                                                         |
| Create   | Contraption POI sync fix    | Updates POI data synchronously when contraptions remove blocks to avoid POI mismatch errors and desync                      |

### Client

| Category | Option                      | Description                                                                                                                              |
|----------|-----------------------------|------------------------------------------------------------------------------------------------------------------------------------------|
| Create   | Contraption memory leak fix | Stops Flywheel from creating managers for client-side virtual render worlds and releases resources when contraption entities are removed |
