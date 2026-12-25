/* SkyGUI V2 Documentation — Guides & Tutorials */
window.SKYGUI_DOCS.registerGroup({
	id: "getting-started",
	title: "Getting Started",
	pages: [
		{
			id: "overview",
			kind: "guide",
			title: "SkyGUI V2 Architecture Overview",
			navLabel: "Overview & Hierarchy",
			summary: "SkyGUI (v0.0.4, Minecraft 26.2 Fabric) intercepts Hypixel SkyBlock chest-based ContainerScreens via ScreenRegistry and replaces them with custom resource-pack-aware SkyGuiScreen screens built on a single SlotLayout + SlotRole contract while keeping server packets, item slots, and external mod hooks intact.",
			sections: [
				{
					heading: "How Screen Interception Works",
					paragraphs: [
						"When the server opens a chest screen, Fabric's `ScreenEvents.BEFORE_INIT` callback runs inside `ScreenRegistry`. Excluded titles (`chocolate`, `fast travel`, `travel`, `warp`) are skipped immediately, then routes are resolved in strict priority order: `EXACT` -> `PATTERN` -> `SCOPED_FLOW` -> `FALLBACK` (`RecipeViewScreen`, `UniversalScreen`).",
						"Disabled registered routes still match during resolution checks and intentionally stay vanilla without falling through to `FALLBACK` (`UniversalScreen`).",
						"`SkyGuiScreen` extends vanilla `ContainerScreen` (`ChestMenu`) directly, with `ContainerScreenMixin` skipping vanilla `generic_54.png` background blits, `GuiGraphicsExtractorMixin` pinning managed slot render coordinates when resource-pack GUI mods reposition slots, and `skygui.accesswidener` keeping `Slot.x`, `Slot.y`, and `imageHeight` synced."
					],
					code:
`ContainerScreen (Minecraft / ChestMenu)
└── SkyGuiScreen                              (gui.core)          unified base: SlotLayout, SlotRole, utility bar, SearchPopup host
    ├── SimpleGridScreen                      (gui.templates)     declarative Spec: trimmed rows or original 9xN grid + inputSlots
    ├── CardScreen                            (gui.templates)     declarative Spec: 2-column scrollable 74x20 cards + progress bar
    ├── SearchGridScreen                      (gui.templates)     declarative Spec: TRIMMED / ORIGINAL_GRID / PETS_GRID + SearchPopup
    ├── PerkTreeScreen                        (gui.templates)     declarative Spec: 204px scissored HOTM/HOTF tree + tier rail + amethyst chime
    ├── BrowserScreen                         (gui.templates)     declarative Spec: SideTabs + 4x6 grid + ItemCatalog (Bazaar, Auction)
    ├── UniversalScreen                       (gui.templates)     lowest-priority FALLBACK preserving original layout & empty air inputs
    ├── SkyblockMenuScreen                    (skyblockmenu)      trimmed feature rows on raised buttons + utility bar
    ├── BankScreen                            (economy)           original-pos raised buttons + utility bar
    ├── ForgeScreen                           (mining)            212px scrollable forge cards + duration parsers + finish!! badge
    ├── StatsEquipmentScreen                  (profile)           paper-doll Armor/Equipment/Pet/Held + 3x3 stats + ProfileCache sync
    ├── LoadoutsScreen & LoadoutEditScreen    (profile)           344px 4-card LoadoutStorage switcher & 14-slot editor
    ├── ArmorSetsScreen                       (profile)           real Wardrobe Armor/Equipment slots + toggle switches
    ├── LevelingScreen & SkillDetailScreen    (progression)       NodeTrack colored milestone tracks + enchanted milestone outlines
    └── Utility & Island Screens              (skyblockmenu.utility) CraftItem, Anvil, BrewingStand, EnchantItem, Experimentation,
                                                                  RecipeView, StorageBag, Minion, MinionSub, Calendar`
				},
				{
					heading: "Quick Navigation by Layer",
					cards: [
						{ target: "SkyGuiScreen", title: "Core GUI Framework", desc: "Unified SkyGuiScreen base, SlotLayout builder, SlotRole permissions, and SlotSelectors." },
						{ target: "SimpleGridScreen", title: "Template Classes", desc: "Config-driven templates declared via ScreenDefinitions without extra subclasses." },
						{ target: "GuiDrawer", title: "Widgets & Drawing", desc: "Resource-pack-aware 9-slice frames, bevel dividers, scrollbars, popups, and text helpers." },
						{ target: "ScreenRegistry", title: "Routing, Config & Testing", desc: "Priority router, ScopeBehavior, SignSearchBridge, /skygui debug, and JUnit fixtures." },
						{ target: "tutorial-existing", title: "Tutorial: Add a Screen", desc: "Declarative route registration in ScreenDefinitions or full SkyGuiScreen subclasses." },
						{ target: "contributors", title: "Contributor Guide", desc: "V2 design invariants, mod compatibility rules, and ./gradlew build verification." }
					]
				}
			]
		},
		{
			id: "contributors",
			kind: "guide",
			title: "Contributor Guide & Conventions",
			navLabel: "Contributors & Rules",
			summary: "Architecture invariants and coding conventions for contributors extending SkyGUI V2 templates, custom screens, parsers, or mixins.",
			sections: [
				{
					heading: "1. Repository Layout",
					table: {
						headers: ["Package", "Responsibility"],
						rows: [
							["`mc.warden`", "Common mod entrypoint (`SkyGUI`), `MOD_ID = \"skygui\"`, `SkyGUI.id(path)` helper."],
							["`mc.warden.client`", "Client setup (`SkyGUIClient`) registering `/skygui` commands, listeners, and `ScreenRegistry`."],
							["`mc.warden.client.config`", "Categorized configuration (`SkyGuiConfig`, `debugMode`) persisted in `config/skygui/config.json`, plus `SkyGuiConfigScreen`."],
							["`mc.warden.client.data`", "Pure-Java `MenuTextParsers`, `ItemCatalog`, `BazaarCatalog`, `AuctionCatalog`, `LoadoutStorage`, `ProfileCache`, `UpdateChecker`, `MathEvaluator`, `ItemJsonCodec`."],
							["`mc.warden.client.debug`", "`MenuFixtureDumper` (`[D]` copy + `/skygui dump`) and `MenuGalleryManager` (`/skygui gallery`)."],
							["`mc.warden.client.gui`", "`ScreenRegistry`, `ScreenDefinitions`, `core/`, `base/draw/`, `base/widgets/`, `templates/`, `hud/`, `economy/`, `mining/`, `profile/`, `progression/`, and `skyblockmenu/`."],
							["`mc.warden.client.mixin`", "Mixins for `ContainerScreen`, `GuiGraphicsExtractor`, `InventoryScreen`, `AbstractRecipeBookScreen`, `AbstractSignEditScreen`, and `SoundManager`."]
						]
					}
				},
				{
					heading: "2. Essential Rules for Every V2 Screen",
					bullets: [
						"**Single source of truth (`SlotLayout`):** Declare every container slot's `SlotRole` (`HIDDEN`, `BUTTON`, `DISPLAY`, `INPUT`, `UTILITY`) and `(x, y)` inside `buildLayout(SlotLayout.Builder)`. Unmapped slots default to `HIDDEN` at `-10000`.",
						"**Protect non-input slots from cursor grabs:** Never mark menu buttons as `SlotRole.INPUT`. `SkyGuiScreen.slotClicked(...)` enforces `blocksCursorGrab()` automatically for `BUTTON`, `DISPLAY`, and `UTILITY`.",
						"**Keep parsers & layout logic pure Java:** Add regex, level, timer, and duration helpers to `MenuTextParsers` and pure predicates to `SlotSelectors`/`SlotItemHelper` so JUnit tests run headlessly without booting Minecraft.",
						"**Let `super.extractSlot` run:** Avoid bypassing `SkyGuiScreen.extractSlot(...)` when drawing `BUTTON`/`UTILITY` slots; `GuiGraphicsExtractorMixin` keeps coordinates pinned to `SlotLayout` while preserving Catharsis / FurfSky slot-context textures.",
						"**Mind route priority & `ScopeBehavior`:** Declare specific routes (`offer_pets`, `tiered_achievements`, `bestiary_milestones`, `loadout_edit`, `minion_sub`) before general patterns, and use `ScopeBehavior.ENTER` / `PRESERVE` only for multi-step child flows."
					]
				},
				{
					heading: "3. Dependencies, Tooling & Release Checklist",
					bullets: [
						"**Toolchain:** Java `>=25`, Minecraft `26.2`, Fabric Loader `>=0.20.1`, Fabric API. JUnit Jupiter `5.11.4` for tests.",
						"**Access Widener:** `src/main/resources/skygui.accesswidener` exposes mutable `Slot.x`, `Slot.y`, and `AbstractContainerScreen.imageHeight`.",
						"**Versioning:** Bump `version=...` in `gradle.properties`. Both `fabric.mod.json` and `SkyGuiConfig.MOD_VERSION` read it automatically.",
						"**Verification:** Run `./gradlew build --rerun-tasks` (compiles mod, validates access widener, and runs all 9 JUnit suites)."
					],
					code:
`# Build mod, validate mixins/access widener, and run all JUnit tests
./gradlew build --rerun-tasks

# Output JAR
build/libs/skygui-0.0.4.jar`
				}
			]
		},
		{
			id: "resource-packs",
			kind: "guide",
			title: "Custom Resource Pack Guide",
			navLabel: "Resource Packs & CIT",
			summary: "How texture packs theme SkyGUI panels, beveled dividers, slot placeholders, milestone nodes, and HOTM/HOTF perk trees while preserving Catharsis slot-context item models.",
			sections: [
				{
					heading: "Sprite Lookup & Namespace",
					paragraphs: [
						"Custom SkyGUI sprites live under `assets/skygui/textures/gui/sprites/<path>.png` and are checked dynamically via `GuiDrawer.hasGuiSprite(Identifier)`."
					],
					table: {
						headers: ["Feature", "Sprite Path (`assets/skygui/textures/gui/sprites/...`)", "Used By"],
						rows: [
							["Equipment Placeholders", "`container/slot/necklace.png`, `cloak.png`, `belt.png`, `gloves.png`", "`StatsEquipmentScreen`, `ArmorSetsScreen`, `InventoryOverlayHelper`"],
							["Minion Placeholders", "`container/slot/minion_skin.png`, `minion_fuel.png`, `minion_shipping.png`, `minion_upgrade.png`", "`MinionScreen`"],
							["Track Milestone Nodes", "`node/unlocked.png`, `node/in_progress.png`, `node/locked.png`, `node/hovered.png`", "`SkillDetailScreen`, `LevelingScreen`"],
							["HOTM / HOTF Perks & Tiers", "`<prefix>/background.png`, `node_unlocked.png`, `node_locked.png`, `node_gold.png`, `node_hovered.png`, `tier_<N>.png`, `tier_unlocked.png`, `tier_in_progress.png`, `tier_locked.png`, `tier_hovered.png` (`prefix` = `hotm` or `hotf`)", "`PerkTreeScreen`"]
						]
					}
				},
				{
					heading: "Vanilla UI, Dark-Mode Packs & Catharsis Compatibility",
					bullets: [
						"**Panels, buttons, dividers & scrollbars:** `GuiDrawer` samples `textures/gui/container/generic_54.png` (including `drawHorizontalDivider` using `v = 17` and `v = 34` bevel rows), `widget/button`, `widget/scroller`, and `widget/scroller_background`, so light, dark-mode, and custom UI packs automatically restyle SkyGUI chrome.",
						"**Slot-context item textures (Catharsis + FurfSky):** `SkyGuiScreen.extractSlot(...)` always delegates through `super.extractSlot(...)`, preserving `catharsis:slot` / CIT item overrides.",
						"**Coordinate pinning:** `GuiGraphicsExtractorMixin` overrides `item(...)` and `itemDecorations(...)` `(x, y)` coordinates back to `SlotLayout` during `super.extractSlot(...)` so pack `gui_modifiers` cannot shift utility buttons onto neighboring slots.",
						"**Unlocked milestone outline:** `SkillDetailScreen` draws a crisp `1px` white outline (`GuiDrawer.COLOR_ENCHANTED_OUTLINE = 0xFFFFFFFF`) around milestone nodes whose `ItemStack` passes `SlotItemHelper.isExplicitlyEnchanted(...)`."
					]
				}
			]
		},
		{
			id: "commands-testing",
			kind: "guide",
			title: "Commands, Debug Mode & Testing Toolkit",
			navLabel: "Commands & Testing",
			summary: "Client commands, debug button toggle, offline fixture gallery, crash-safe vanilla fallback, and headless JUnit test suites built into SkyGUI v0.0.4.",
			sections: [
				{
					heading: "In-Game Client Commands",
					table: {
						headers: ["Command", "Behavior"],
						rows: [
							["`/skygui`", "Opens `SkyGuiConfigScreen` (`config/skygui/config.json`) to toggle individual screens between `Styled` and `Vanilla`."],
							["`/skygui debug`", "Toggles `debugMode` (`true` <-> `false`) and shows a colored `SystemToast` pop-up + overlay message (`ENABLED` green / `DISABLED` red)."],
							["`/skygui debug <true|false>`", "Explicitly sets whether the `[D]` (`Copy Debug Info`) header button is visible in `SkyGuiScreen`s."],
							["`/skygui dump`", "Saves the last opened chest menu as a scrubbed JSON fixture under `config/skygui/dumps/` via `MenuFixtureDumper`."],
							["`/skygui gallery`", "Opens saved fixtures offline via `MenuGalleryManager` (`<-`/`->` or `P`/`N` cycles screens, `ESC` exits)."]
						]
					}
				},
				{
					heading: "Automated JUnit Test Suites (`src/test/java/mc/warden/`)",
					table: {
						headers: ["Test Class", "What It Verifies"],
						rows: [
							["`ScreenRegistryTest`", "Normalization, multi-page titles, exclusions, disabled routes blocking `FALLBACK`, and `ScopeBehavior` transitions."],
							["`ScreenDefinitionsTest`", "Priority routing table across all V2 screens (`Offer Pets` vs `Pets`, `Bestiary Milestones` vs `Bestiary`, `Loadouts` -> `LoadoutEdit`, `Bazaar`, etc.)."],
							["`UniversalScreenTest`", "Universal fallback isolation, blank stained/clear glass detection, and disabled registered menu behavior."],
							["`MenuTextParsersTest` & `MenuTextParsersFuzzTest`", "Roman numerals, pet prefix stripping, lore percentages, timers, durations, loadout key sanitization, and malformed/empty fuzz inputs."],
							["`ProfileCacheTest`", "Pet key normalization across `[Lvl N]`, `§` formatting, cosmetic stars, and own vs inspected/offer Pets title filtering."],
							["`SlotItemHelperTest`", "`isExplicitlyEnchanted(...)` behavior for `ENCHANTMENT_GLINT_OVERRIDE`, enchantments, and natural-foil items (`enchanted_book`, `written_book`, `nether_star`, `experience_bottle`)."],
							["`SkyGuiConfigDebugTest`", "`debugMode` default `false`, `toggleDebugMode()`, and `setDebugMode(...)`."],
							["`UpdateCheckerTest`", "GitHub Releases JSON parsing, `skygui-` / `v` tag normalization, semver comparison, and Hypixel hostname matching."]
						]
					}
				}
			]
		}
	]
});

window.SKYGUI_DOCS.registerGroup({
	id: "tutorials",
	title: "Tutorials",
	pages: [
		{
			id: "tutorial-existing",
			kind: "guide",
			title: "Tutorial 1: Adding a Screen (Declarative or Custom)",
			navLabel: "1. Add a New Screen",
			summary: "How to add new Hypixel SkyBlock menus in SkyGUI V2 — either declaratively in `ScreenDefinitions` with zero new classes, or as a custom `SkyGuiScreen` subclass.",
			sections: [
				{
					heading: "Step 1: Choose the Right Approach",
					table: {
						headers: ["Menu Type", "Recommended Approach", "Examples in Repo"],
						rows: [
							["Trimmed sub-menu or fixed grid with optional inputs", "`SimpleGridScreen` (`Spec.trimmed()` / `Spec.originalGrid()`)", "`Confirm Process`, `Offer Pets`, `Collections`, `SkyBlock Tiered Achievements`"],
							["2-column scrollable stat/progress cards", "`CardScreen` (`Spec.defaults()` + withers)", "`Your Skills`, `Stats Breakdown`, `Active Effects`"],
							["Searchable menu with Sign-backed right popup", "`SearchGridScreen` (`Spec.trimmed()` / `originalGrid()` / `petsGrid()`)", "`Pets`, `Bestiary`, `Recipe Book`, `Enchantment Guide`, `RNG Meter`"],
							["Category SideTabs + 4x6 grid + ItemCatalog search", "`BrowserScreen` (`Spec.bazaar` / `Spec.auction`)", "`Bazaar`, `Auction House` + child order/BIN flows"],
							["Custom coordinates, widgets, or animations", "Subclass `SkyGuiScreen` + implement `buildLayout(...)`", "`ForgeScreen`, `StatsEquipmentScreen`, `LoadoutsScreen`, `CalendarScreen`"]
						]
					}
				},
				{
					heading: "Step 2: Declarative Route in `ScreenDefinitions`",
					paragraphs: [
						"For any menu fitting a template, add a `SkyGuiConfig.ScreenOption` and register its `Spec` inside `ScreenDefinitions.registerAll(ScreenRegistry)`:"
					],
					code:
`SimpleGridScreen.Spec museumSpec = SimpleGridScreen.Spec.trimmed();
registry.pattern(
    "museum",
    lower -> lower.equals("museum") || lower.startsWith("museum "),
    (m, inv, t) -> new SimpleGridScreen(m, inv, t, museumSpec),
    () -> SkyGuiConfig.isStyled(ScreenOption.SIMPLE_MENUS)
);`
				},
				{
					heading: "Step 3: Custom Subclass Extending `SkyGuiScreen`",
					paragraphs: [
						"Create a subclass in `mc.warden.client.gui.<domain>`, define a `(AbstractContainerMenu menu, Inventory playerInventory, Component title)` constructor, declare slots in `buildLayout(SlotLayout.Builder)`, and draw custom chrome in `drawContentExtras(...)`:"
					],
					code:
`package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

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
            builder.placeGrid(INPUT_SLOT, SlotRole.INPUT, INPUT_SLOT % GRID_COLS, INPUT_SLOT / GRID_COLS, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
        }
        if (ACTION_SLOT < total && !SlotItemHelper.isGlassPane(this.menu.getSlot(ACTION_SLOT).getItem())) {
            builder.set(ACTION_SLOT, SlotRole.BUTTON, CONTENT_X_OFFSET + 4 * SLOT_SIZE + SLOT_PADDING, CONTENT_Y_OFFSET + 2 * SLOT_SIZE + SLOT_PADDING, false);
        }
        placeBottomUtilityBar(builder);
    }

    @Override
    protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        drawRaisedButtonForSlot(graphics, mouseX, mouseY, ACTION_SLOT);
    }
}`
				},
				{
					heading: "Step 4: Register Option & Verify",
					code:
`// 1) Add constant in SkyGuiConfig.ScreenOption
// 2) Register in ScreenDefinitions.registerAll(registry)
// 3) Run full build & tests:
./gradlew build --rerun-tasks`
				}
			]
		},
		{
			id: "tutorial-base",
			kind: "guide",
			title: "Tutorial 2: Creating a Reusable Spec Template",
			navLabel: "2. Build a Template",
			summary: "How to build a config-driven `gui/templates/*Screen.java` template powered by an immutable `Spec` record, `SlotLayout`, `SlimScrollbar`, and `SkyGuiScreen` helpers.",
			sections: [
				{
					heading: "V2 Template Anatomy",
					table: {
						headers: ["Part", "Responsibility"],
						rows: [
							["`public record Spec(...)`", "Holds layout flags, slot selectors, extractors, and factory helpers (`defaults()`, `with...()`), keeping `ScreenDefinitions` purely declarative."],
							["`buildLayout(SlotLayout.Builder)`", "Maps visible entries using `builder.set(...)`, `builder.placeGrid(...)`, or `placeBottomUtilityBar(builder)`; hidden/off-viewport slots stay unmapped (`HIDDEN`)."],
							["`drawContentExtras(...)`", "Renders raised card frames (`GuiDrawer.drawRaisedButton`), progress meters, `SlimScrollbar`, and custom hover tooltips."],
							["`handleCustomClick(...)` + scroll/drag", "Captures scrollbar drags, card clicks (forwarding via `slotClicked(..., ContainerInput)`), and wheel scrolling cleanly."]
						]
					}
				},
				{
					heading: "Minimal V2 Template Example (`ChecklistTemplateScreen`)",
					code:
`package mc.warden.client.gui.templates;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ChecklistTemplateScreen extends SkyGuiScreen {
    public record Spec(List<Integer> slots, int visibleRows) {}

    private static final int ROW_W = 148, ROW_H = 20, ROW_GAP = 2, SCROLLBAR_W = 6;
    private final Spec spec;
    private final SlimScrollbar scrollbar = new SlimScrollbar(false);

    public ChecklistTemplateScreen(AbstractContainerMenu menu, Inventory inv, Component title, Spec spec) {
        super(menu, inv, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
        this.spec = spec;
    }

    @Override
    protected void buildLayout(SlotLayout.Builder builder) {
        int maxScroll = Math.max(0, this.spec.slots().size() - this.spec.visibleRows());
        this.scrollbar.clamp(maxScroll);
        int start = this.scrollbar.offset();
        int count = Math.min(this.spec.visibleRows(), Math.max(0, this.spec.slots().size() - start));
        for (int i = 0; i < count; i++) {
            int ry = CONTENT_Y_OFFSET + 3 + i * (ROW_H + ROW_GAP);
            builder.set(this.spec.slots().get(start + i), SlotRole.BUTTON, CONTENT_X_OFFSET + 5, ry + 2, false);
        }
        placeBottomUtilityBar(builder);
    }

    @Override
    protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int start = this.scrollbar.offset();
        int count = Math.min(this.spec.visibleRows(), Math.max(0, this.spec.slots().size() - start));
        int x = this.leftPos + CONTENT_X_OFFSET + 3;
        for (int i = 0; i < count; i++) {
            int ry = this.topPos + CONTENT_Y_OFFSET + 3 + i * (ROW_H + ROW_GAP);
            boolean hov = isInside(mouseX, mouseY, x, ry, ROW_W, ROW_H);
            GuiDrawer.drawRaisedButton(graphics, x, ry, ROW_W, ROW_H, hov);
            ItemStack stack = this.menu.getSlot(this.spec.slots().get(start + i)).getItem();
            graphics.text(this.font, this.font.plainSubstrByWidth(stack.getHoverName().getString(), ROW_W - 24), x + 21, ry + 6, 0xFFFFFFFF, true);
        }
        int maxScroll = Math.max(0, this.spec.slots().size() - this.spec.visibleRows());
        this.scrollbar.render(graphics, this.leftPos + CONTENT_X_OFFSET + CONTENT_WIDTH - SCROLLBAR_W - 2,
                this.topPos + CONTENT_Y_OFFSET + 3, SCROLLBAR_W, this.spec.visibleRows() * (ROW_H + ROW_GAP) - ROW_GAP,
                maxScroll, this.spec.visibleRows(), this.spec.slots().size());
    }

    @Override
    protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
        int maxScroll = Math.max(0, this.spec.slots().size() - this.spec.visibleRows());
        int trackH = this.spec.visibleRows() * (ROW_H + ROW_GAP) - ROW_GAP;
        if (event.button() == 0 && this.scrollbar.handleMouseDown(
                event.x(), event.y(), this.leftPos + CONTENT_X_OFFSET + CONTENT_WIDTH - SCROLLBAR_W - 2,
                this.topPos + CONTENT_Y_OFFSET + 3, SCROLLBAR_W, trackH, maxScroll)) {
            return true;
        }
        int x = this.leftPos + CONTENT_X_OFFSET + 3;
        int start = this.scrollbar.offset();
        int count = Math.min(this.spec.visibleRows(), Math.max(0, this.spec.slots().size() - start));
        for (int i = 0; i < count; i++) {
            int ry = this.topPos + CONTENT_Y_OFFSET + 3 + i * (ROW_H + ROW_GAP);
            if (isInside(event.x(), event.y(), x, ry, ROW_W, ROW_H)) {
                int slot = this.spec.slots().get(start + i);
                playClickSound();
                this.slotClicked(this.menu.getSlot(slot), slot, event.button(),
                        event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP);
                return true;
            }
        }
        return false;
    }
}`
				}
			]
		},
		{
			id: "tutorial-compat",
			kind: "guide",
			title: "Tutorial 3: Mod & Resource Pack Compatibility",
			navLabel: "3. Mod & Pack Compatibility",
			summary: "How SkyGUI V2 interoperates cleanly with Skyblocker, SkyHanni, Modern Warp Menu, Catharsis, FurfSky Reborn, and dark-mode GUI resource packs.",
			sections: [
				{
					heading: "1. ContainerScreen Inheritance & Exclusions",
					bullets: [
						"`SkyGuiScreen` extends `ContainerScreen` (`ChestMenu`) directly, calling `super.init()` and `super.extractBackground(...)` so external mod tabs and overlays attach naturally.",
						"`ContainerScreenMixin` suppresses vanilla `generic_54.png` background blitting only when `(Object) this instanceof SkyGuiScreen`.",
						"`ScreenRegistry.createWithDefaultExclusions()` keeps titles containing `chocolate`, `fast travel`, `travel`, and `warp` completely vanilla for other Hypixel mods."
					]
				},
				{
					heading: "2. Catharsis & Resource Pack Slot Coordinate Pinning",
					bullets: [
						"`SkyGuiScreen.extractSlot(...)` always delegates visible container slots through `super.extractSlot(...)`, preserving Catharsis `catharsis:slot` / CIT item textures.",
						"`GuiGraphicsExtractorMixin` (priority `2000`) pins `item(...)` and `itemDecorations(...)` `(x, y)` coordinates back to `SkyGuiScreen`'s active `SlotLayout.SlotEntry` while canceling any `pose()` offset added during `extractSlot`, preventing Catharsis `gui_modifiers` from shifting slots back to vanilla chest coordinates."
					]
				},
				{
					heading: "3. Crash Safety & Audio Suppression",
					bullets: [
						"`SkyGuiScreen` wraps `extractRenderState(...)`, `extractBackground(...)`, and `mouseClicked(...)` in `try/catch (RuntimeException)` calling `ScreenRegistry.fallbackToVanilla(...)` so unexpected Hypixel menu changes degrade to vanilla instead of crashing.",
						"`SoundSuppressor` + `SoundManagerMixin` suppress server button click noise specifically when `PerkTreeScreen` dispatches scroll paging clicks, replacing it with `AMETHYST_BLOCK_CHIME`."
					]
				}
			]
		}
	]
});
