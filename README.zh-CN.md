<!--suppress HtmlDeprecatedAttribute -->
<p align="center">
  <!--suppress CheckImageSize -->
  <img src=".idea/icon.png" alt="Logo" width="200">
</p>

[![CurseForge](https://img.shields.io/curseforge/dt/1866968?logo=curseforge&label=&suffix=%20&style=flat&color=242629&labelColor=e04e14&logoColor=1c1c1c)](https://www.curseforge.com/minecraft/mc-mods/create-memoize)
[![License](https://img.shields.io/github/license/ForgeStove/CreateMemoize?style=flat&color=900c3f)](https://github.com/ForgeStove/CreateMemoize?tab=readme-ov-file#MIT-1-ov-file)
[![Afdian](https://afdian.moeci.com/17/badge.svg)](https://ifdian.net/a/ForgeStove)

[English](README.md) | [简体中文](README.zh-CN.md)

## 概述

Create: Memoize 是一个机械动力附属模组，在不修改机制的前提下，为机械动力的服务端性能做出更多优化改进。

## 安装

Create: Memoize 依赖 Create，需要在服务端和客户端中安装。基础优化只需要安装在服务端，客户端即使不安装也能加入服务器。动态结构内存泄露修复需要在客户端也安装本模组才会生效。

### 为什么选择 Create: Memoize？

Create: Memoize 面向希望提升机械动力性能、同时保持玩法不变的玩家。它不会改动配方、机制或画面，而是通过缓存重复的原料与配方查询、优化传送带和鼓风机的高频处理路径、跳过服务端上无效的粒子生成，以及修复动态结构的 POI 同步与客户端渲染资源泄漏，减少不必要的开销。

各项优化在配置中都有独立开关，与其他模组发生冲突时可以只关闭受影响的功能。

## 配置

### 服务端

| 分类     | 选项               | 说明                                                                   |
|----------|--------------------|------------------------------------------------------------------------|
| 配方     | 原料缓存           | 为较大的原版原料列表建立索引，保留 NeoForge 自定义匹配逻辑             |
| 配方     | 动力锯配方缓存     | 缓存动力锯的候选配方，每次重新检查过滤器和附属配方                     |
| 配方     | 机械手配方缓存     | 缓存机械手的常规配方查询，保留配方搜索事件与序列组装                   |
| 配方     | 分液池配方缓存     | 缓存匹配的常规分液配方，保留附属模组的液体处理逻辑                     |
| 动力学   | 传送带优化         | 优先检查传送带上方的工作方块，跳过空段的查询，只处理目标范围内的物品   |
| 动力学   | 鼓风机内存计时     | 在内存中记录鼓风机的处理时间                                           |
| 动力学   | 跳过服务端粒子     | 跳过服务端上无效的粒子生成                                             |
| 物流     | 工厂仪表汇总缓存   | 仅在所有链接均使用原生打包机且库存版本可追踪时复用库存汇总             |
| 物流     | 未激活面板跳过     | 跳过未激活面板的库存检查，保留请求计时与承诺队列                       |
| 动态结构 | 动态结构 POI 同步修复 | 动态结构移除方块后，若原位置已被其他方块占用，避免恢复过期的兴趣点  |

### 客户端

| 分类     | 选项                 | 说明                                                                                   |
|----------|----------------------|----------------------------------------------------------------------------------------|
| 动态结构 | 动态结构内存泄露修复 | 禁止为客户端虚拟渲染世界创建 Flywheel 管理器，并在动态结构实体移除时释放相关资源，防止内存泄露 |
