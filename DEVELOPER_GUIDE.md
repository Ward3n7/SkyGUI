# SkyGUI V2 Developer Guide

SkyGUI swaps Hypixel SkyBlock's chest menus for custom screens. A vanilla `ContainerScreen` is intercepted via `ScreenRegistry`, wrapped in a `SkyGuiScreen` that **still talks to the exact same server menu**, and rendered with resource-pack-aware primitives.

For the interactive searchable reference site, open [docs/index.html](docs/index.html).

This guide has three parts:

* **[Part 1 — Tutorials](#part-1--tutorials)**: register declarative template routes or build new custom screens.
* **[Part 2 — API Reference](#part-2--api-reference)**: reference for core classes, templates, widgets, routing, data, and mixins.
* **[Part 3 — Resource packs, commands, testing & compatibility](#part-3--resource-packs-commands-testing--compatibility)**

All Java source paths below are relative to `src/client/java/mc/warden/client/` unless prefixed with `src/`.

```text
ContainerScreen (Minecraft / ChestMenu)
└── SkyGuiScreen                              (gui.core)            unified base: SlotLayout, SlotRole, utility bar, SearchPopup
    ├── SimpleGridScreen                      (gui.templates)       Spec.trimmed() / Spec.originalGrid() + inputSlots
    ├── CardScreen                            (gui.templates)       2-column scrollable 74x20 cards + progress bar
    ├── SearchGridScreen                      (gui.templates)       TRIMMED / ORIGINAL_GRID / PETS_GRID + SearchPopup
    ├── PerkTreeScreen                        (gui.templates)       204px scissored HOTM/HOTF tree + tier rail + chime
    ├── BrowserScreen                         (gui.templates)       SideTabs + 4x6 grid + ItemCatalog (Bazaar, Auction)
    ├── UniversalScreen                       (gui.templates)       lowest-priority FALLBACK (original layout + air inputs)
    ├── SkyblockMenuScreen                    (gui.skyblockmenu)    trimmed rows on raised buttons + utility bar
    ├── BankScreen                            (gui.economy)         original-pos raised buttons + utility bar
    ├── ForgeScreen                           (gui.mining)          212px scrollable forge cards + duration bars
    ├── StatsEquipmentScreen                  (gui.profile)         paper-doll gear/pet + 3x3 stats + ProfileCache sync
    ├── LoadoutsScreen & LoadoutEditScreen    (gui.profile)         344px 4-card LoadoutStorage switcher & 14-slot editor
    ├── ArmorSetsScreen                       (gui.profile)         Wardrobe real gear slots + toggle switches
    ├── LevelingScreen & SkillDetailScreen    (gui.progression)     NodeTrack milestone tracks + enchanted white outlines
    └── Utility & Island Screens              (skyblockmenu.utility) CraftItem, Anvil, BrewingStand, EnchantItem,
                                                                    Experimentation, RecipeView, StorageBag, Minion,
                                                                    MinionSub, Calendar
```

---

# Part 1 — Tutorials

Every screen in SkyGUI V2 follows a single declarative contract:

1. Extend `SkyGuiScreen` (or configure one of the 6 `gui/templates/*Screen` classes via a `Spec` record).
2. Map visible container slots inside `buildLayout(SlotLayout.Builder)` using explicit `SlotRole` values (`HIDDEN`, `BUTTON`, `DISPLAY`, `INPUT`, `UTILITY`).
3. Add a `SkyGuiConfig.ScreenOption` if the screen needs its own toggle in `/skygui`.
4. Register the route in `ScreenDefinitions.registerAll(ScreenRegistry)`.

## Tutorial A: Declarative Screen via Templates (Zero New Subclasses)

If the menu fits trimmed rows, a fixed grid with optional inputs, 2-column progress cards, or a searchable grid, register a `Spec` directly in `gui/ScreenDefinitions.java`:

```java
// 1) Plain trimmed sub-menu:
SimpleGridScreen.Spec achievementsSpec = SimpleGridScreen.Spec.trimmed();
registry.pattern(
    "achievements",
    lower -> lower.equals("skyblock achievements"),
    (m, inv, t) -> new SimpleGridScreen(m, inv, t, achievementsSpec),
    () -> SkyGuiConfig.isStyled(ScreenOption.SIMPLE_MENUS)
);

// 2) Original 9xN grid with an editable server slot (e.g. Offer Pets slot 13):
SimpleGridScreen.Spec offerPetsSpec = SimpleGridScreen.Spec.originalGrid().withInputSlots(13);
registry.exact(
    "offer_pets",
    "offer pets",
    (m, inv, t) -> new SimpleGridScreen(m, inv, t, offerPetsSpec),
    () -> SkyGuiConfig.isStyled(ScreenOption.NPC_SHOPS)
);

// 3) 2-column CardScreen with lore percentage bars:
CardScreen.Spec skillsCardSpec = CardScreen.Spec.defaults()
    .withTopRowUtility(true)
    .withTextSplitter(CardScreen::splitLastWord)
    .withProgress(SlotItemHelper::parseLorePercent);
```

## Tutorial B: Custom `SkyGuiScreen` Subclass

Create a subclass under `mc.warden.client.gui.<domain>` when a menu needs custom card layouts, toggle switches, or multi-panel frames:

```java
package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class ExampleCustomScreen extends SkyGuiScreen {
    private static final int INPUT_SLOT = 13;
    private static final int ACTION_SLOT = 22;

    public ExampleCustomScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 3, UTILITY_BAR_EXTRA_HEIGHT);
    }

    @Override
    protected void buildLayout(SlotLayout.Builder builder) {
        int total = getContainerSlotCount();
        if (INPUT_SLOT < total) {
            builder.placeGrid(INPUT_SLOT, SlotRole.INPUT, INPUT_SLOT % GRID_COLS, INPUT_SLOT / GRID_COLS,
                    CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
        }
        if (ACTION_SLOT < total && !SlotItemHelper.isGlassPane(this.menu.getSlot(ACTION_SLOT).getItem())) {
            builder.set(ACTION_SLOT, SlotRole.BUTTON,
                    CONTENT_X_OFFSET + 4 * SLOT_SIZE + SLOT_PADDING,
                    CONTENT_Y_OFFSET + 2 * SLOT_SIZE + SLOT_PADDING,
                    false);
        }
        placeBottomUtilityBar(builder);
    }

    @Override
    protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        drawRaisedButtonForSlot(graphics, mouseX, mouseY, ACTION_SLOT);
    }
}
```

Then register it in `ScreenDefinitions.registerAll(registry)` and build:

```bash
./gradlew build --rerun-tasks
```

## Routing Precedence & `ScopeBehavior`

`ScreenRegistry` resolves every menu in strict order:
1. **Exclusions** (`exclude(...)`): default exclusions match `"chocolate"`, `"fast travel"`, `"travel"`, and `"warp"`.
2. **Exact matches** (`exact(...)`): normalized exact lower-case title.
3. **Pattern matches** (`pattern(...)`): checked in registration order (`offer_pets` before `pets`, `bestiary_milestones` before `bestiary`, `loadout_edit` before `loadouts`, `minion_sub` before `minion`).
4. **Scoped flows** (`scopedFlow(...)`): checked when `currentScopeId` is active (`ENTER` -> stays open via `PRESERVE` across child pages).
5. **Fallback** (`fallback(...)`): checked **only** if no registered route matched (disabled routes stay vanilla instead of leaking to `UniversalScreen`).

---

# Part 2 — API Reference

## Core GUI (`gui/core/`)

* **`SkyGuiScreen`**: Unified `ContainerScreen` base (`PANEL_WIDTH = 176`, `CONTENT_X_OFFSET = 7`, `CONTENT_Y_OFFSET = 14`, `SLOT_SIZE = 18`, `UTILITY_BTN_SIZE = 18`, `UTILITY_BAR_EXTRA_HEIGHT = 18`). Key hooks: `buildLayout(SlotLayout.Builder)`, `drawUpperFrame(...)`, `drawContentTray()`, `drawContentExtras(...)`, `handleCustomClick(...)`. Helpers: `placeUtilitySlots(...)` (corner-pinning Prev/Next page arrows while centering middle controls), `placeBottomUtilityBar(...)`, `layoutTrimmedRows(...)`, `attachSearchPopup(...)`, `submitSignSearch(...)`, `clickHiddenButtonSlot(...)`.
* **`SlotLayout`**: Pure-Java layout snapshot (`HIDDEN_COORD = -10000`, `record SlotEntry(int index, SlotRole role, int x, int y, boolean drawFrame)`), `SlotLayout.builder(int)`, `set(...)`, `hide(...)`, `placeGrid(...)`, `placeUtilityBar(...)`.
* **`SlotRole`**: `HIDDEN`, `BUTTON`, `DISPLAY`, `INPUT`, `UTILITY` with `isVisible()`, `allowsItemPickup()`, `blocksCursorGrab()`, `isClickable()`.
* **`SlotSelectors`**: Pure-Java index helpers (`slots(...)`, `range(...)`, `region(...)`, `row(...)`, `col(...)`, `bottomRow(...)`, `upperSlots(...)`).
* **`SignSearchBridge`**: Bridges `AbstractSignEditScreen` to `SearchPopup` queries and `NumberInputScreen` modals.
* **`SoundSuppressor`**: Timed click sound mute helper for `PerkTreeScreen` scrolling (`SoundManagerMixin`).

## Templates (`gui/templates/`)

* **`SimpleGridScreen`**: `Spec.trimmed()` / `Spec.originalGrid()`, `.withUtilityBar(...)`, `.withKeepInteriorPanes(...)`, `.withInputSlots(...)`, `.withButtonSlots(...)`.
* **`CardScreen`**: 2-column scrollable `74×20` cards with `SlimScrollbar`, `Spec.defaults()`, `.withTopRowUtility(...)`, `.withGrid(...)`, `.withTextSplitter(...)`, `.withProgress(...)`.
* **`SearchGridScreen`**: `LayoutMode` (`TRIMMED`, `ORIGINAL_GRID`, `PETS_GRID`) + docked `SearchPopup` + `SignSearchBridge`.
* **`PerkTreeScreen`**: `Spec.hotm()` / `Spec.hotf()` — 204px scissored 10-tier tree with tier rail, edges, amethyst chime scroll, and `SoundSuppressor`.
* **`BrowserScreen`**: `Spec.bazaar(BazaarCatalog.INSTANCE)` / `Spec.auction(AuctionCatalog.INSTANCE)` — category `SideTab`s, `4×6` grid, `ItemCatalog` search popup, and child sub-menus.
* **`UniversalScreen`**: Lowest-priority structural `FALLBACK` keeping original slot positions, hiding blank glass panes (`isGuiFillerGlass`), and treating empty interior air slots as `SlotRole.INPUT`.

## Drawing, Widgets, Config, Data & Mixins

* **Drawing & Helpers (`gui/base/draw/`)**: `GuiDrawer` (`drawPanelBackground`, `drawHorizontalDivider` sampled from `generic_54.png` bevel rows `v=17`/`34`, `drawRecessedBox`, `drawRaisedButton`, `drawToggleSwitch`, `drawSlimScrollbar`, `drawColoredNode`, `drawSideTab`, `COLOR_ENCHANTED_OUTLINE = 0xFFFFFFFF`), `SlotItemHelper` (`isGlassPane`, `isFillerPane`, `isExplicitlyEnchanted`, `parseLorePercent`, `extractLevel`, `stripLevelPrefix`).
* **Widgets (`gui/base/widgets/`)**: `SlimScrollbar`, `SearchPopup`, `NumberInputScreen`, `SideTab`.
* **Routing & Config**: `ScreenRegistry`, `ScreenDefinitions`, `SkyGuiConfig` (`config/skygui/config.json`, `debugMode`, 7 `Category` tabs, 31 `ScreenOption`s), `SkyGuiConfigScreen`, `ConfigEntry`.
* **Data (`data/`)**: `MenuTextParsers` (pure-Java regex/timer/Roman/loadout parsers), `ItemCatalog`, `BazaarCatalog`, `AuctionCatalog`, `SkyblockApiClient`, `LoadoutStorage` (`config/skygui/loadouts/`, `SLOT_COUNT = 13`, `formatVersion = 3`), `ProfileCache` (`config/skygui/profile-cache.json`), `ItemJsonCodec`, `MathEvaluator`, `UpdateChecker` (`Ward3n7/SkyGUI` GitHub Releases).
* **Debug (`debug/`)**: `MenuFixtureDumper` (`config/skygui/dumps/`), `MenuGalleryManager`.
* **Mixins (`mixin/`)**: `ContainerScreenMixin`, `GuiGraphicsExtractorMixin` (priority `2000`), `InventoryScreenMixin`, `AbstractRecipeBookScreenMixin`, `AbstractSignEditScreenMixin`, `SoundManagerMixin`.

---

# Part 3 — Resource Packs, Commands, Testing & Compatibility

## Resource Packs

See [RESOURCE_PACK_GUIDE.md](RESOURCE_PACK_GUIDE.md) for sprite paths under `assets/skygui/textures/gui/sprites/`. All panel backgrounds, recessed boxes, buttons, scrollbars, and bottom utility dividers sample Minecraft textures so dark-mode packs apply automatically. `GuiGraphicsExtractorMixin` keeps Catharsis slot-context textures intact while pinning SkyGUI slot coordinates.

## Client Commands

* `/skygui` — Open `SkyGuiConfigScreen`.
* `/skygui debug` — Toggle `[D]` debug buttons on/off with a colored `SystemToast` pop-up notification.
* `/skygui debug <true|false>` — Explicitly enable or disable debug mode.
* `/skygui dump` — Save the last opened chest menu as a scrubbed JSON fixture.
* `/skygui gallery` — Browse saved fixtures offline (`←`/`→` or `P`/`N`).

## Build & JUnit Tests

Requires **JDK 25** (`options.release = 25`):

```bash
./gradlew build --rerun-tasks
```

Test suites in `src/test/java/mc/warden/`:
* `ScreenRegistryTest`, `ScreenDefinitionsTest`, `UniversalScreenTest`
* `MenuTextParsersTest`, `MenuTextParsersFuzzTest`
* `ProfileCacheTest`, `SlotItemHelperTest`, `SkyGuiConfigDebugTest`, `UpdateCheckerTest`
