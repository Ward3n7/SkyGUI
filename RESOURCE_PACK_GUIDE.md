# SkyGUI Custom Resource Pack Guide

SkyGUI uses Minecraft's standard GUI sprite atlas under the `skygui` namespace (`assets/skygui/textures/gui/sprites/...`), plus vanilla `minecraft` GUI textures/sprites and `extractSlot` hooks for CIT / `item_model` packs (such as FurfSky Reborn + Catharsis).

---

## 1. Resource Pack Folder Structure

```text
MySkyGUIPack/
├── pack.mcmeta
└── assets/
    └── skygui/
        └── textures/
            └── gui/
                └── sprites/
                    ├── hotm/          # Overrides for Heart of the Mountain
                    ├── hotf/          # Overrides for Heart of the Forest
                    ├── tree/          # Shared fallback for all tree screens
                    ├── node/          # Milestone/track nodes (Skills, Leveling)
                    └── container/
                        └── slot/      # Empty slot placeholder icons
```

---

## 2. Perk Tree Screens (`HOTM`, `HOTF`, `AdvancementTreeScreen`)

Tree screens look up sprites in this order:
1. `assets/skygui/textures/gui/sprites/<prefix>/<name>.png` (`hotm` or `hotf`)
2. Fallback: `assets/skygui/textures/gui/sprites/tree/<name>.png`
3. Built-in solid-color rendering if neither PNG exists.

| Sprite Name | Purpose |
| :--- | :--- |
| `background.png` | Viewport background behind the perk tree |
| `node_unlocked.png` | Unlocked perk node frame |
| `node_in_progress.png` | Partially leveled / in-progress perk node frame |
| `node_locked.png` | Locked perk node frame |
| `node_hovered.png` | Hover highlight overlay drawn over a perk node |
| `tier_1.png`, `tier_2.png`, ... | Per-tier badge override (takes priority over state badges) |
| `tier_unlocked.png` | Generic unlocked tier badge |
| `tier_in_progress.png` | Generic in-progress tier badge |
| `tier_locked.png` | Generic locked tier badge |
| `tier_hovered.png` | Hover highlight overlay drawn over a tier badge |

> **Tip:** If a sprite has a `.png.mcmeta` (for example, 9-slice scaling for `background.png`), Minecraft's GUI sprite loader applies it automatically.

---

## 3. Level & Milestone Track Nodes (`NodeTrackScreen`)

Used by `SkillDetailScreen` and `LevelingScreen` (falls back to built-in colored boxes if omitted):

- `assets/skygui/textures/gui/sprites/node/unlocked.png`
- `assets/skygui/textures/gui/sprites/node/in_progress.png`
- `assets/skygui/textures/gui/sprites/node/locked.png`
- `assets/skygui/textures/gui/sprites/node/hovered.png`

---

## 4. Empty Slot Placeholder Icons (16×16)

Used in `StatsEquipmentScreen`, `ArmorSetsScreen`, `InventoryOverlayHelper`, and `MinionScreen`:

### Equipment Slots
- `assets/skygui/textures/gui/sprites/container/slot/necklace.png`
- `assets/skygui/textures/gui/sprites/container/slot/cloak.png`
- `assets/skygui/textures/gui/sprites/container/slot/belt.png`
- `assets/skygui/textures/gui/sprites/container/slot/gloves.png`

### Minion Slots
- `assets/skygui/textures/gui/sprites/container/slot/minion_skin.png`
- `assets/skygui/textures/gui/sprites/container/slot/minion_fuel.png`
- `assets/skygui/textures/gui/sprites/container/slot/minion_shipping.png`
- `assets/skygui/textures/gui/sprites/container/slot/minion_upgrade.png`

---

## 5. Vanilla UI & CIT / `item_model` Packs

- **Dark-mode / Vanilla GUI packs**: SkyGUI panels, recessed boxes, buttons, scrollbars, crafting/anvil/brewing backgrounds, and empty armor outlines (`container/slot/helmet`, `chestplate`, `leggings`, `boots`) all pull from the `minecraft` namespace, so standard GUI resource packs theme SkyGUI automatically.
- **Custom Item Packs (FurfSky Reborn + Catharsis)**: All container items render through Minecraft's `AbstractContainerScreen#extractSlot`, so custom `item_model` and CIT textures apply across menus, cards, and perk icons without extra configuration.
