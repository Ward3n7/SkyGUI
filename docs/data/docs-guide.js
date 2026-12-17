window.SKYGUI_DOCS.registerGroup({
	id: "getting-started",
	title: "Getting Started",
	pages: [
		{
			id: "overview",
			kind: "guide",
			title: "SkyGUI Architecture Overview",
			navLabel: "Overview & Hierarchy",
			summary: "SkyGUI (v0.0.2, Minecraft 26.2 Fabric) intercepts Hypixel SkyBlock chest-based ContainerScreens by title or menu structure and replaces them with custom resource-pack-aware ContainerScreen subclasses while keeping server packets, item slots, and external mod hooks intact.",
			sections: [
				{
					heading: "How Screen Interception Works",
					paragraphs: [
						"When the server sends an open-screen packet, Fabric's `ScreenEvents.BEFORE_INIT` callback fires inside `ScreenRouter`. Routes registered by title run immediately so there is no vanilla chest flash.",
						"If no title route matches (or after initial slots populate for layout-detected menus like `RecipeViewScreen`, `NpcShopScreen`, and `UniversalServerScreen`), `MENU_FALLBACKS` checks the chest contents across `BEFORE_INIT`, `AFTER_INIT`, and `END_CLIENT_TICK`.",
						"Both `BaseScreen` and `ChestGridScreen` extend vanilla `ContainerScreen` (`ChestMenu`) directly, with `ContainerScreenMixin` skipping vanilla `generic_54.png` draws and `skygui.accesswidener` keeping `Slot.x`, `Slot.y`, and `AbstractContainerScreen.imageHeight` synced."
					],
					code:
`ContainerScreen (Minecraft / ChestMenu)
├── ChestGridScreen                 (base.screens)         genuine grid + external mod Slot syncing
│   ├── ExperimentationScreen       (skyblockmenu.utility) Chronomatron / Ultrasequencer / Superpairs
│   └── UniversalServerScreen       (base.screens)         original slot positions, optional utility bar & inputs
└── BaseScreen                      (base.screens)         custom panels, side tabs, grid buttons, inventory grid
    └── ServerScreen                                       server slots, buttons, utility bar, wide upper panel
        ├── SimpleMenuScreen                               centered non-filler rows + utility bar
        │   └── NpcShopScreen       (shop)                 auto-detected NPC trades + empty input slot support
        ├── CardGridScreen          (base.screens.templates) scrollable 2-column cards with progress bars
        ├── NodeTrackScreen         (base.screens.templates) connected milestone track nodes
        │   └── AdvancementTreeScreen                      scrollable graph with edges & custom sprites
        │       └── TieredPerkTreeScreen                   5-row sliding window + left tier rail (Hotm, Hotf)
        └── SearchableScreen        (base.screens.templates) docked Sign-backed SearchPopup
            ├── SearchableSubMenuScreen                    SimpleMenuScreen + SearchPopup
            └── TabbedBrowserScreen                        side tabs + 4x6 grid + ItemCatalog (Bazaar, Auction)`
				},
				{
					heading: "Quick Navigation by Layer",
					cards: [
						{ target: "BaseScreen", title: "Base Screens", desc: "Core ContainerScreen foundations, inventory grid, slot sync, and click safety." },
						{ target: "CardGridScreen", title: "Template Classes", desc: "Reusable card grids, perk trees, advancement graphs, searchable screens, and tabbed browsers." },
						{ target: "GuiDrawer", title: "Widgets & Drawing", desc: "Resource-pack-safe 9-slice panels, recessed boxes, scrollbars, popups, and text helpers." },
						{ target: "ScreenRouter", title: "Routing, Config & Data", desc: "Route registration, sign bridge, /skygui categorized config, and JSON caches." },
						{ target: "tutorial-existing", title: "Tutorial: Add a Screen", desc: "Step-by-step guide to creating new screens using existing base/template classes." },
						{ target: "contributors", title: "Contributor Guide", desc: "Project rules, mod compatibility checklist, and build verification workflow." }
					]
				}
			]
		},
		{
			id: "contributors",
			kind: "guide",
			title: "Contributor Guide & Conventions",
			navLabel: "Contributors & Rules",
			summary: "Guidelines for contributors working on SkyGUI screens, base templates, mixins, or documentation so changes stay consistent, mod-compatible, and clean.",
			sections: [
				{
					heading: "1. Repository Layout",
					table: {
						headers: ["Package", "Responsibility"],
						rows: [
							["`mc.warden`", "Common mod entrypoint (`SkyGUI`), `MOD_ID = \"skygui\"`, `SkyGUI.id(path)` helper."],
							["`mc.warden.client`", "Client initialization (`SkyGUIClient`) registering listeners, `/skygui`, and all routes."],
							["`mc.warden.client.config`", "Categorized configuration persistence (`SkyGuiConfig`), UI (`SkyGuiConfigScreen`), and row entries (`ConfigEntry`)."],
							["`mc.warden.client.data`", "Disk persistence (`LoadoutStorage`, `ProfileCache`, `ItemCatalog`), JSON item codec, Hypixel API client, and `MathEvaluator`."],
							["`mc.warden.client.gui`", "`ScreenRouter`, `SignSearchBridge`, base classes, templates, widgets, and all feature screens."],
							["`mc.warden.client.mixin`", "Client mixins for `ContainerScreen`, `InventoryScreen`, `AbstractRecipeBookScreen`, and `AbstractSignEditScreen`."]
						]
					}
				},
				{
					heading: "2. Essential Rules for Every Screen",
					bullets: [
						"**Preserve user comments & docs:** Do not remove or rewrite existing comments or docstrings in files you edit unless asked.",
						"**Keep `ContainerScreen` compatibility:** Always call `super.init()` and `super.extractBackground(...)` in custom screen bases so external mods (Skyblocker Quick Navigation tabs, SkyHanni buttons/solvers, Firmament overlays) still initialize and draw.",
						"**Sync `Slot.x` and `Slot.y`:** Every visible slot must sync `slot.x` and `slot.y` relative to `(leftPos, topPos)` inside `syncContainerSlotPositions()`. Unused/hidden slots must remain at `(-10000, -10000)` so vanilla `extractContents` never draws phantom highlights on blank background.",
						"**Never grab menu buttons onto the cursor:** Use `clickServerButton(...)` (or `ChestGridScreen.slotClicked` snapshot/restore when `!isInputSlot`) for buttons; reserve `clickContainerSlot(...)` exclusively for real item-storage/input slots (`CraftItemScreen`, `StorageBagScreen`, `ArmorSetsScreen` gear rows, `StatsEquipmentScreen` gear slots, `UniversalServerScreen` declared input slots).",
						"**Route registration order matters:** Title-specific routes must be registered in `SkyGUIClient` *before* catch-all matchers (`SimpleMenuScreen`) and `MENU_FALLBACKS` (`RecipeViewScreen`, `NpcShopScreen`, `UniversalServerScreen`). Note `PetsScreen` explicitly excludes `\"offer pets\"` so it doesn't shadow George's screen."
					]
				},
				{
					heading: "3. Dependencies, Tooling & Release Checklist",
					bullets: [
						"**Toolchain:** Java `>=25`, Minecraft `~26.2`, Fabric Loader `>=0.20.1`, Fabric API (`*`). No third-party runtime libraries.",
						"**Access Widener:** `src/main/resources/skygui.accesswidener` exposes mutable `Slot.x`, `Slot.y`, and `AbstractContainerScreen.imageHeight`. Run `./gradlew validateAccessWidener build` after touching it.",
						"**Versioning:** Bump `version=...` in `gradle.properties`. Both `fabric.mod.json` and `SkyGuiConfig.MOD_VERSION` read it automatically at build/runtime.",
						"**Build verification:** Always verify edits with `./gradlew build` before opening a PR or committing."
					],
					code:
`# Build mod & verify access widener + client classes
./gradlew build

# Output JAR
build/libs/skygui-0.0.2.jar`
				}
			]
		},
		{
			id: "resource-packs",
			kind: "guide",
			title: "Custom Resource Pack Guide",
			navLabel: "Resource Packs & CIT",
			summary: "How texture pack creators and developers can theme SkyGUI panels, slot placeholders, milestone nodes, and HOTM/HOTF perk trees using Minecraft's sprite atlas and CIT/item_model overrides.",
			sections: [
				{
					heading: "Sprite Lookup & Namespace",
					paragraphs: [
						"All custom SkyGUI sprites live under `assets/skygui/textures/gui/sprites/<path>.png`. Checking happens dynamically via `GuiDrawer.hasGuiSprite(Identifier)` against the active `ResourceManager`."
					],
					table: {
						headers: ["Feature", "Sprite Path (`assets/skygui/textures/gui/sprites/...`)", "Used By"],
						rows: [
							["Equipment Placeholders", "`container/slot/necklace.png`, `cloak.png`, `belt.png`, `gloves.png`", "`StatsEquipmentScreen`, `ArmorSetsScreen`, `InventoryOverlayHelper`"],
							["Minion Placeholders", "`container/slot/minion_skin.png`, `minion_fuel.png`, `minion_shipping.png`, `minion_upgrade.png`", "`MinionScreen`"],
							["Track Milestone Nodes", "`node/unlocked.png`, `node/in_progress.png`, `node/locked.png`, `node/hovered.png`", "`NodeTrackScreen` (`SkillDetailScreen`, `LevelingScreen`)"],
							["HOTM / HOTF Perks & Tiers", "`<prefix>/background.png`, `node_unlocked.png`, `node_in_progress.png`, `node_locked.png`, `node_hovered.png`, `tier_<N>.png`, `tier_unlocked.png`, `tier_in_progress.png`, `tier_locked.png`, `tier_hovered.png` (where `<prefix>` is `hotm`, `hotf`, or fallback `tree`)", "`AdvancementTreeScreen`, `TieredPerkTreeScreen`, `Hotm`, `Hotf`"]
						]
					}
				},
				{
					heading: "Vanilla UI & CIT / Catharsis Compatibility",
					bullets: [
						"**Dark-mode / UI packs:** Panels, recessed boxes, buttons, scrollbars, and crafting/anvil/brewing tops pull from `minecraft` namespace textures/sprites (`generic_54.png`, `widget/button`, `widget/scroller`, `container/slot/helmet`, etc.).",
						"**Custom item models (FurfSky Reborn + Catharsis):** `BaseScreen.renderContainerSlotItem(...)` renders slots through `this.extractSlot(...)` translated to the target slot pixel, preserving custom `item_model` overrides and Catharsis CIT hooks."
					]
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
			title: "Tutorial 1: Adding a Screen Using Existing Base Classes",
			navLabel: "1. Use Existing Base Classes",
			summary: "How to choose the right base class or template for a Hypixel SkyBlock menu, create the screen class, wire a `/skygui` config option, and register it cleanly in `ScreenRouter`.",
			sections: [
				{
					heading: "Step 1: Choose the Right Base Class",
					table: {
						headers: ["Menu Type", "Recommended Base", "Examples in Repo"],
						rows: [
							["Needs 100% original server slot positions, bottom bar intact, or SkyHanni/Skyblocker slot solvers", "`ChestGridScreen` or `UniversalServerScreen`", "`ExperimentationScreen`, `Confirm Process`, `Offer Pets`"],
							["Centered rows of items + bottom utility bar", "`SimpleMenuScreen` (just add title to `matchesTitle`)", "Collections, Achievements, Quests"],
							["2-column scrollable stat/progress cards", "`CardGridScreen`", "`SkillsScreen`, `ActiveEffectsScreen`, `StatsBreakdownScreen`"],
							["Simple sub-menu with Sign-backed search popup", "`SearchableSubMenuScreen`", "`BestiaryScreen`, `RecipeBookScreen`, `RngMeterScreen`"],
							["Left/Right side tabs + 4x6 catalog browser", "`TabbedBrowserScreen`", "`BazaarScreen`, `AuctionScreen`"],
							["Custom gear grid with slot placeholders & toggle switches", "`ServerScreen`", "`ArmorSetsScreen`, `BrewingStandScreen`, `AnvilScreen`, `LoadoutsScreen`"]
						]
					}
				},
				{
					heading: "Step 2: Quickest Path — UniversalServerScreen Factory",
					paragraphs: [
						"For menus that only need filler glass hidden, original slot layout preserved, optional item-input slots unlocked, and the bottom utility bar centered, you don't even need a new class — register `UniversalServerScreen` directly in `SkyGUIClient`:"
					],
					code:
`// Standard bottom row kept intact:
ScreenRouter.register(
    lower -> lower.equals("my menu"),
    UniversalServerScreen::new,
    false,
    () -> SkyGuiConfig.isStyled(ScreenOption.UNIVERSAL_MENUS)
);

// With centered bottom utility bar (Go Back / Prev / Next; Close hidden):
ScreenRouter.register(
    lower -> lower.equals("confirm process"),
    UniversalServerScreen::withUtilityBar,
    false,
    () -> SkyGuiConfig.isStyled(ScreenOption.FORGE)
);

// With specific interactive item-input slots (e.g. slot 13 kept visible & placeable):
ScreenRouter.register(
    lower -> lower.equals("offer pets"),
    (menu, inv, title) -> UniversalServerScreen.withInputAndUtilityBar(menu, inv, title, 13),
    false,
    () -> SkyGuiConfig.isStyled(ScreenOption.NPC_SHOPS)
);`
				},
				{
					heading: "Step 3: Full Custom Screen Subclassing `ServerScreen`",
					paragraphs: [
						"Create your class under `mc.warden.client.gui.<domain>` with a `(AbstractContainerMenu menu, Inventory playerInventory, Component title)` constructor and static `matchesTitle(String lowerTitle)`. Remember to override `syncContainerSlotPositions()` if your layout renders standard slots so `hoveredSlot` and external mods align."
					],
					code:
`package mc.warden.client.gui.skyblockmenu.profile;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.ServerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

public class ExampleCustomScreen extends ServerScreen {
    private static final int INPUT_SLOT = 13;
    private static final int TOGGLE_SLOT = 22;

    public ExampleCustomScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 3, UTILITY_BAR_EXTRA_HEIGHT);
    }

    public static boolean matchesTitle(String lowerTitle) {
        return lowerTitle.equals("example menu");
    }

    @Override
    protected void syncContainerSlotPositions() {
        int total = getContainerSlotCount();
        if (INPUT_SLOT < total) {
            this.menu.getSlot(INPUT_SLOT).x = serverSlotX(INPUT_SLOT) - this.leftPos + SLOT_PADDING;
            this.menu.getSlot(INPUT_SLOT).y = serverSlotY(INPUT_SLOT) - this.topPos + SLOT_PADDING;
        }
        syncUtilityBarSlotPositions(getSubMenuUtilitySlots());
    }

    @Override
    protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        ItemStack hovered = ItemStack.EMPTY;
        int total = getContainerSlotCount();

        if (INPUT_SLOT < total) {
            hovered = renderServerSlot(graphics, INPUT_SLOT, serverSlotX(INPUT_SLOT), serverSlotY(INPUT_SLOT), mouseX, mouseY);
        }
        if (TOGGLE_SLOT < total) {
            ItemStack toggle = this.menu.getSlot(TOGGLE_SLOT).getItem();
            boolean on = SlotItemHelper.itemPath(toggle).equals("lime_dye");
            int sx = serverSlotX(TOGGLE_SLOT) + 1;
            int sy = serverSlotY(TOGGLE_SLOT) + 4;
            boolean isHov = isInside(mouseX, mouseY, sx, sy, 16, 10);
            GuiDrawer.drawToggleSwitch(graphics, sx, sy, 16, 10, on, false, isHov);
            if (isHov) hovered = toggle;
        }

        ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
        return !util.isEmpty() ? util : hovered;
    }

    @Override
    protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
        ContainerInput input = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
        if (handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, input)) return true;

        int total = getContainerSlotCount();
        if (INPUT_SLOT < total && isServerSlotHit(INPUT_SLOT, mx, my)) {
            clickContainerSlot(INPUT_SLOT, button, input); // real item slot
            return true;
        }
        if (TOGGLE_SLOT < total && isInside(mx, my, serverSlotX(TOGGLE_SLOT) + 1, serverSlotY(TOGGLE_SLOT) + 4, 16, 10)) {
            playClickSound();
            clickServerButton(TOGGLE_SLOT, button, input); // non-grabbing button
            return true;
        }
        return false;
    }
}`
				},
				{
					heading: "Step 4: Register in `SkyGuiConfig` & `SkyGUIClient`",
					paragraphs: [
						"1. Add an enum constant to `SkyGuiConfig.ScreenOption` under the appropriate `Category` (`GENERAL`, `PROFILE_GEAR`, `PROGRESSION`, `MINING`, `FORAGING`, `ECONOMY_SHOPS`, or `STATIONS_UTILITIES`) and optional `section` name.",
						"2. Register the route in `SkyGUIClient.onInitializeClient()` before `SimpleMenuScreen` and fallbacks. Pass `stickyFlow = true` only if anonymous sub-menus opened from this screen should inherit the same wrapper."
					],
					code:
`// In SkyGuiConfig.ScreenOption:
EXAMPLE_MENU("example_menu", Category.GENERAL, "", "Example Menu", "Custom SkyBlock menu"),

// In SkyGUIClient.onInitializeClient():
ScreenRouter.register(
    ExampleCustomScreen::matchesTitle,
    ExampleCustomScreen::new,
    false,
    () -> SkyGuiConfig.isStyled(ScreenOption.EXAMPLE_MENU)
);`
				}
			]
		},
		{
			id: "tutorial-base",
			kind: "guide",
			title: "Tutorial 2: Creating a Custom Base / Template Class",
			navLabel: "2. Create a Custom Base Class",
			summary: "How to build a reusable abstract template under `gui/base/screens/templates/` (or directly on `BaseScreen` / `ChestGridScreen`), handle scrolling, sync slot coordinates, and expose clean hooks for subclasses.",
			sections: [
				{
					heading: "When to Extend `ServerScreen` vs `ChestGridScreen` vs `BaseScreen`",
					bullets: [
						"**Extend `ServerScreen`** when building a reusable custom layout (card lists, node graphs, perk trees, side-tabbed browsers, or custom-width panels via `drawWideUpperPanelFrame`).",
						"**Extend `ChestGridScreen`** when subclasses must stay tightly bound to vanilla 9×N `ContainerScreen` slot drawing (`super.extractSlot(...)` directly without manual slot loop) for third-party slot solvers.",
						"**Extend `BaseScreen` directly** only if you are inventing a completely non-server container view that supplies its own `getActiveMenu()` and tab/button lifecycle."
					]
				},
				{
					heading: "Lifecycle Contract for Template Authors",
					table: {
						headers: ["Hook / Responsibility", "Why It Matters"],
						rows: [
							["`protected` constructor taking `(menu, playerInventory, title, ...)`", "Lets subclasses stay one-liners while hiding layout row math (`computeUpperRows` / `UTILITY_BAR_EXTRA_HEIGHT`)."],
							["`setupTabs()` & `onTabSelected(SideTab)`", "Implement empty defaults if your template doesn't use side tabs (as `ServerScreen` already does) so subclasses don't have to implement them."],
							["`syncContainerSlotPositions()`", "Resetting unused container slots to `(-10000, -10000)` is automatic in `BaseScreen`; only map slots your template actually draws at 16×16 vanilla coordinates."],
							["`SlimScrollbar` forwarding", "If your template scrolls, forward `mouseReleased` -> `scrollbar.handleMouseUp()`, `mouseDragged` -> `scrollbar.handleMouseDrag(...)`, and `mouseScrolled` -> `scrollbar.scrollBy(...)`."],
							["Abstract data hooks + default helpers", "Define small abstract methods (like `getCardSlots()` in `CardGridScreen` or `buildNodes(...)` in `AdvancementTreeScreen`) and keep click/scroll plumbing `final` or pre-wired."]
						]
					}
				},
				{
					heading: "Complete Example: `ChecklistRowScreen` Template",
					paragraphs: [
						"Here is a minimal, production-ready template in `mc.warden.client.gui.base.screens.templates` that displays any list of server slots as full-width scrollable rows with a status badge, progress bar, and utility bar:"
					],
					code:
`package mc.warden.client.gui.base.screens.templates;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.screens.ServerScreen;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public abstract class ChecklistRowScreen extends ServerScreen {
    protected static final int ROW_W = 148;
    protected static final int ROW_H = 20;
    protected static final int ROW_GAP = 2;
    protected static final int VISIBLE_ROWS = 4;
    protected static final int SCROLLBAR_W = 6;

    private final SlimScrollbar scrollbar = new SlimScrollbar(false);

    protected ChecklistRowScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
    }

    // Abstract hook subclasses must implement
    protected abstract List<Integer> getRowSlots();

    // Optional hook with sensible default
    protected String getRowSubtitle(ItemStack stack) {
        return "";
    }

    @Override
    protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<Integer> slots = getRowSlots();
        int maxScroll = Math.max(0, slots.size() - VISIBLE_ROWS);
        this.scrollbar.clamp(maxScroll);

        ItemStack hovered = ItemStack.EMPTY;
        int startX = this.panelX + CONTENT_X_OFFSET + 3;
        int startY = this.panelY + CONTENT_Y_OFFSET + 3;
        int count = Math.min(VISIBLE_ROWS, Math.max(0, slots.size() - this.scrollbar.offset()));

        for (int i = 0; i < count; i++) {
            int serverSlot = slots.get(this.scrollbar.offset() + i);
            int rx = startX;
            int ry = startY + i * (ROW_H + ROW_GAP);
            boolean isHov = isInside(mouseX, mouseY, rx, ry, ROW_W, ROW_H);

            GuiDrawer.drawRaisedButton(graphics, rx, ry, ROW_W, ROW_H, isHov);
            ItemStack stack = this.menu.getSlot(serverSlot).getItem();
            if (!stack.isEmpty()) {
                graphics.item(stack, rx + 2, ry + 2);
                String title = this.font.plainSubstrByWidth(stack.getHoverName().getString(), ROW_W - 26);
                graphics.text(this.font, title, rx + 21, ry + 3, 0xFFFFFFFF, true);
                String sub = getRowSubtitle(stack);
                if (!sub.isEmpty()) {
                    GuiDrawer.drawScaledText(graphics, this.font, sub, rx + 21, ry + 12, 0.72F, 0xFFAAAAAA, false);
                }
                if (isHov) hovered = stack;
            }
        }

        if (maxScroll > 0) {
            int sbX = this.panelX + CONTENT_X_OFFSET + CONTENT_WIDTH - SCROLLBAR_W - 2;
            this.scrollbar.render(graphics, sbX, startY, SCROLLBAR_W, VISIBLE_ROWS * (ROW_H + ROW_GAP) - ROW_GAP, maxScroll, VISIBLE_ROWS, slots.size());
        }

        ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
        return !util.isEmpty() ? util : hovered;
    }

    @Override
    protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
        List<Integer> slots = getRowSlots();
        int maxScroll = Math.max(0, slots.size() - VISIBLE_ROWS);
        int startX = this.panelX + CONTENT_X_OFFSET + 3;
        int startY = this.panelY + CONTENT_Y_OFFSET + 3;
        int sbX = this.panelX + CONTENT_X_OFFSET + CONTENT_WIDTH - SCROLLBAR_W - 2;
        int trackH = VISIBLE_ROWS * (ROW_H + ROW_GAP) - ROW_GAP;

        if (button == 0 && this.scrollbar.handleMouseDown(mx, my, sbX, startY, SCROLLBAR_W, trackH, maxScroll)) {
            return true;
        }

        ContainerInput input = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
        int count = Math.min(VISIBLE_ROWS, Math.max(0, slots.size() - this.scrollbar.offset()));
        for (int i = 0; i < count; i++) {
            int ry = startY + i * (ROW_H + ROW_GAP);
            if (isInside(mx, my, startX, ry, ROW_W, ROW_H)) {
                playClickSound();
                clickServerButton(slots.get(this.scrollbar.offset() + i), button, input);
                return true;
            }
        }
        return handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, input);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.scrollbar.handleMouseUp();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        int maxScroll = Math.max(0, getRowSlots().size() - VISIBLE_ROWS);
        int trackH = VISIBLE_ROWS * (ROW_H + ROW_GAP) - ROW_GAP;
        if (this.scrollbar.handleMouseDrag(event.y(), this.panelY + CONTENT_Y_OFFSET + 3, trackH, maxScroll)) {
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontalAmount, double verticalAmount) {
        if (isInside(mx, my, this.panelX + CONTENT_X_OFFSET, this.panelY + CONTENT_Y_OFFSET, CONTENT_WIDTH, this.contentHeight)) {
            int maxScroll = Math.max(0, getRowSlots().size() - VISIBLE_ROWS);
            this.scrollbar.scrollBy(verticalAmount > 0 ? -1 : 1, maxScroll);
            return true;
        }
        return super.mouseScrolled(mx, my, horizontalAmount, verticalAmount);
    }
}`
				}
			]
		},
		{
			id: "tutorial-compat",
			kind: "guide",
			title: "Tutorial 3: Mod & Resource Pack Compatibility",
			navLabel: "3. Mod Compatibility Internals",
			summary: "How SkyGUI interoperates cleanly with Skyblocker Quick Navigation tabs, SkyHanni overlays/solvers, Firmament search bars, and custom CIT resource packs.",
			sections: [
				{
					heading: "1. Genuine `ContainerScreen` + `ContainerScreenMixin`",
					bullets: [
						"Both `BaseScreen` and `ChestGridScreen` extend `ContainerScreen` (`ChestMenu`) directly.",
						"`BaseScreen.init()` calls `super.init()`, letting Fabric `ScreenEvents.AFTER_INIT` and container mixins attach Quick Navigation tabs (`Media`, Collections, Skills, etc.).",
						"`BaseScreen.extractBackground(...)` and `ChestGridScreen.extractBackground(...)` call `super.extractBackground(...)` so unselected tabs render cleanly behind the frame, while `ContainerScreenMixin` skips vanilla `generic_54.png` `blit(...)` calls so shorter panels aren't overlapped."
					]
				},
				{
					heading: "2. Mutable `Slot.x` / `Slot.y` & `imageHeight` (`skygui.accesswidener`)",
					bullets: [
						"`BaseScreen.syncSlotPositions()` resets every container slot to `(-10000, -10000)` before calling `syncContainerSlotPositions()`, then syncs the 36 player inventory slots.",
						"`ServerScreen` helpers (`syncGridSlotPositions()`, `syncSubMenuSlotPositions()`, `syncUtilityBarSlotPositions(...)`) map active slots relative to `(leftPos, topPos)`.",
						"Custom-layout screens (such as `AnvilScreen`, `BrewingStandScreen`, and `SkyblockMenuScreen`) implement custom `syncContainerSlotPositions()` mappings so hovered slot checks stay exact."
					]
				},
				{
					heading: "3. Click Forwarding & Anti-Grab Protection",
					bullets: [
						"`BaseScreen.mouseClicked(...)` forwards outside-panel clicks to `super.mouseClicked(...)` first so Quick Navigation tabs and external bottom search bars always receive clicks.",
						"`BaseScreen.forwardVanillaMouseClick(...)` (used in `SkyblockMenuScreen`) runs `super.mouseClicked(...)` for client-injected SkyHanni buttons (like `/chocolatefactory`) while snapshot-restoring `slot` and `menu.getCarried()`.",
						"`ChestGridScreen.slotClicked(...)` and `BaseScreen.slotClicked(...)` restore non-input slots even on deferred `mouseReleased` clicks so items never stick to your cursor."
					]
				}
			]
		}
	]
});
