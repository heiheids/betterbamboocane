# 更好的竹子和甘蔗收割 / Better Bamboo & Sugarcane Harvesting

解决收割竹子与甘蔗时的痛点：

1. **竹子最底一格无碰撞** —— 竹子列最底一格（无论竹笋还是竹子状态）碰撞箱置空，
   进竹林拾取掉落物不再被一格高的竹子挡住。
2. **甘蔗最底一格保护** —— 最底一格甘蔗（下方不是甘蔗的那格）玩家无法破坏，
   避免误拆留作生长根基的一格。
3. **竹子最底一格保护（仅 26.4.1 起）** —— 最底一格竹子玩家无法破坏，
   用剑也不能一下打掉。

每个功能都带「启用」与「锁定」开关，可在设置页修改，也可用快捷键直接切换。

## 支持的版本（各版本在独立分支）

| 分支 | 游戏版本 | 加载器 | 说明 |
|---|---|---|---|
| [`26.3-fabric`](../../tree/26.3-fabric) | Minecraft 26.3 | Fabric | 需要 Fabric API |
| [`26.4-fabric`](../../tree/26.4-fabric) | Minecraft 26.4 | Fabric | 需要 Fabric API |
| [`26.4.1-fabric`](../../tree/26.4.1-fabric) | Minecraft 26.4.1 | Fabric | 需要 Fabric API |
| [`26.3-neoforge`](../../tree/26.3-neoforge) | Minecraft 26.3 | NeoForge | 无额外前置 |
| [`26.4-neoforge`](../../tree/26.4-neoforge) | Minecraft 26.4 | NeoForge | 无额外前置 |
| [`26.4.1-neoforge`](../../tree/26.4.1-neoforge) | Minecraft 26.4.1 | NeoForge | 无额外前置 |
| [`1.21.1-neoforge`](../../tree/1.21.1-neoforge) | Minecraft 1.21.1 | NeoForge | 无额外前置 |

切换分支即可查看对应版本的完整源码与构建方式，每个分支根目录都有该版本的 README。

## 使用

- **L 键**（默认）：打开模组设置界面。
- **K 键**（默认）：同时切换各功能的开关；被「锁定」的功能不受快捷键影响。
- 连续 5 次以上试图破坏底格甘蔗被挡下时，聊天栏会提示模组名与当前切换快捷键。
- 快捷键可在「选项 → 控制 → 按键绑定」的自定义分类里修改。

## 配置文件

`config/betterbamboocane.json`

```json
{
  "bambooNoCollision":  { "enabled": true, "locked": false },
  "sugarcaneProtected": { "enabled": true, "locked": false },
  "bambooProtected":    { "enabled": true, "locked": false }
}
```

> `bambooProtected`（竹子最底一格保护，剑也打不掉）自 Minecraft 26.4.1 起提供，
> 仅 26.4.1 分支拥有该功能；旧版本分支读取时忽略此字段。

## 多语言

内置简体中文与英文，跟随游戏语言自动切换。

## 许可

MIT License，见 [LICENSE](LICENSE)。

## 作者

黑山大叔

- 主页：https://space.bilibili.com/19428259
- GitHub：https://github.com/heiheids

---

## English

Fixes two pain points of harvesting bamboo and sugarcane:

1. **Bottom bamboo block has no collision** — the lowest block of a bamboo column
   (sapling or stalk) gets an empty collision box, so you can walk into bamboo
   patches to pick up drops.
2. **Bottom sugarcane block is protected** — the lowest sugarcane block (the one
   whose below-block is not sugarcane) cannot be broken by players, preventing
   accidental removal of the regrowth base.
3. **Bottom bamboo block is protected (26.4.1 only)** — the lowest bamboo block
   cannot be broken by players, so a sword cannot knock it out in one hit.

Each feature has its own "Enabled" and "Locked" switches, editable in the
settings screen and togglable with a hotkey.

Each Minecraft version lives on its own branch (see the table above).

Default hotkeys: **L** opens the settings screen, **K** toggles the features.
Both are rebindable under Options → Controls → Key Binds.

Licensed under MIT.
