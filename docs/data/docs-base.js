window.SKYGUI_DOCS.registerGroup({
	id: "base-screens",
	title: "Base Screens",
	pages: [
		{
			id: "BaseScreen",
			kind: "api",
			title: "BaseScreen",
			signature: "public abstract class BaseScreen extends ContainerScreen",
			source: "src/client/java/mc/warden/client/gui/base/screens/BaseScreen.java",
			inherits: ["ContainerScreen", "BaseScreen"],
			summary: "Core abstract ContainerScreen foundation shared by ServerScreen and all custom panels. Renders the unified container background, recessed content frame, left/right side tabs, GridButtons, and 9x4 player inventory grid while keeping AbstractContainerScreen hooks, Slot.x/y syncing, and external mod mouse/render lifecycle intact.",
			parameters: [
				{ name: "menu", type: "AbstractContainerMenu", desc: "Server chest container menu (cast to ChestMenu)." },
				{ name: "playerInventory", type: "Inventory", desc: "Local player inventory bound to the container." },
				{ name: "title", type: "Component", desc: "Container title text received from the server." },
				{ name: "gridRows", type: "int", desc: "Number of 18px slot rows reserved inside the upper recessed content area (clamped to >= 1)." },
				{ name: "extraMiddleHeight", type: "int", desc: "Extra vertical gap in pixels between the content box and the player inventory (commonly ServerScreen.UTILITY_BAR_EXTRA_HEIGHT = 18)." }
			],
			fields: [
				{ name: "PANEL_WIDTH", type: "int (176)", desc: "Standard vanilla chest GUI width in pixels." },
				{ name: "CONTENT_X_OFFSET / CONTENT_Y_OFFSET", type: "int (7 / 14)", desc: "Top-left offset of the recessed content box inside the upper panel." },
				{ name: "CONTENT_WIDTH", type: "int (162)", desc: "Inner 9-column width (GRID_COLS 9 * SLOT_SIZE 18)." },
				{ name: "SLOT_SIZE / SLOT_INNER_SIZE / SLOT_PADDING", type: "int (18 / 16 / 1)", desc: "Standard slot frame and item icon pixel dimensions." },
				{ name: "HOTBAR_GAP / PLAYER_INV_SLOTS", type: "int (4 / 36)", desc: "Spacing before the hotbar row and player inventory slot count." },
				{ name: "HEADER_TEXT_COLOR", type: "int (0xFF404040)", desc: "Default vanilla-style dark gray title text color." },
				{ name: "TAB_WIDTH / TAB_HEIGHT / TAB_STEP / TAB_OVERLAP", type: "int (27 / 22 / 23 / 5)", desc: "Side tab dimensions and overlap against the panel border." },
				{ name: "gridRows, contentHeight, panelHeight, invYOffset", type: "protected final int", desc: "Computed panel and layout geometry initialized in the constructor." },
				{ name: "panelX, panelY", type: "protected int", desc: "Screen-space top-left panel coordinates synced with leftPos and topPos." }
			],
			examples: [
				{
					caption: "Every BaseScreen subclass calls the 5-argument constructor (usually via ServerScreen) and overrides setupTabs(), onTabSelected(...), and renderContentSlots(...):",
					code:
`public class MinimalScreen extends ServerScreen {
    public MinimalScreen(AbstractContainerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 3, 0);
    }
}`
				}
			],
			methods: [
				{ name: "setupTabs", sig: "protected abstract void setupTabs()", mods: "abstract", desc: "Called once during init() to register SideTabs via addLeftTab() and addRightTab()." },
				{ name: "onTabSelected", sig: "protected abstract void onTabSelected(SideTab tab)", mods: "abstract", desc: "Invoked when selectTab(String) activates a tab; subclasses clear/add GridButtons or send server tab clicks here.", params: [{ name: "tab", type: "SideTab", desc: "Newly selected tab descriptor." }] },
				{ name: "addLeftTab", sig: "protected final void addLeftTab(String id, Item icon, String label)", mods: "final", desc: "Appends a tab rendered on the left edge of the panel.", params: [{ name: "id", type: "String", desc: "Unique tab ID." }, { name: "icon", type: "Item", desc: "Item icon drawn in the tab." }, { name: "label", type: "String", desc: "Tooltip/header label." }] },
				{ name: "addRightTab", sig: "protected final void addRightTab(String id, Item icon, String label)", mods: "final", desc: "Appends a tab rendered on the right edge of the panel." },
				{ name: "getLeftTabs / getRightTabs", sig: "protected final List<SideTab> getLeftTabs()", mods: "final", desc: "Returns mutable backing lists of left/right tabs (used by ServerScreen to populate dynamic server tabs).", returns: "List<SideTab>" },
				{ name: "selectTab / getActiveTab", sig: "protected final void selectTab(String tabId)", mods: "final", desc: "Activates the tab matching tabId, clears gridButtons, calls onTabSelected(tab), and returns the active SideTab via getActiveTab()." },
				{ name: "addButton", sig: "protected final void addButton(GridButton button)", mods: "final", desc: "Adds a GridButton to the 9-column upper area." },
				{ name: "init", sig: "protected void init()", mods: "override", desc: "Calls super.init(), computes centered panelX/panelY, sets leftPos/topPos, syncs slot positions, and initializes tabs on first open." },
				{ name: "extractRenderState", sig: "public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta)", mods: "override", desc: "Calls syncSlotPositions() before delegating to ContainerScreen.extractRenderState(...) so mods see accurate slot bounds." },
				{ name: "extractBackground", sig: "public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta)", mods: "override", desc: "Calls super.extractBackground(...) (allowing Skyblocker unselected tabs to render behind while ContainerScreenMixin suppresses generic_54.png) and draws drawUpperPanelFrame(graphics)." },
				{ name: "extractSlots", sig: "protected void extractSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Reverses pose translation to screen space and draws renderContentSlots(), drawGridButtons(), and drawInventoryGrid(), capturing hovered targets for extractTooltip()." },
				{ name: "extractLabels / extractTooltip", sig: "protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Suppresses duplicate vanilla labels and renders tooltips for hovered content stacks, GridButtons, inventory items, or SideTabs." },
				{ name: "syncSlotPositions", sig: "protected final void syncSlotPositions()", mods: "final", desc: "Resets all container slots to (-10000, -10000), calls syncContainerSlotPositions(), and positions all 36 player inventory slots relative to (leftPos, topPos)." },
				{ name: "syncContainerSlotPositions", sig: "protected void syncContainerSlotPositions()", mods: "hook", desc: "Override in subclasses to place active container slots at their exact custom screen coordinates relative to (leftPos, topPos)." },
				{ name: "renderContainerSlotItem", sig: "protected final void renderContainerSlotItem(GuiGraphicsExtractor graphics, Slot slot, int itemX, int itemY, int mouseX, int mouseY)", mods: "final", desc: "Translates matrix pose to (itemX - slot.x, itemY - slot.y) and delegates to vanilla extractSlot(...) so Catharsis/CIT item_model overrides apply." },
				{ name: "renderContentSlots / renderContentHeader", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "hook", desc: "Override to draw container slots inside the content area and customize the panel header text.", returns: "ItemStack (hovered)" },
				{ name: "handleContentSlotClick", sig: "protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown)", mods: "hook", desc: "Override to process mouse clicks inside the content area. Returning true consumes the click.", returns: "boolean" },
				{ name: "forwardVanillaMouseClick", sig: "protected final boolean forwardVanillaMouseClick(MouseButtonEvent event, boolean doubleClick, Slot target)", mods: "final", desc: "Forwards a click through super.mouseClicked(...) while restoring the slot and carried stack so external mod overlays (like SkyHanni SkyBlock Menu buttons) fire without grabbing items.", returns: "boolean" },
				{ name: "slotClicked", sig: "protected void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput type)", mods: "override", desc: "Protects container slots from sticking to the cursor during deferred vanilla slotClicked calls." },
				{ name: "gridSlotX / gridSlotY / centeredOrigin", sig: "protected final int gridSlotX(int gridX)", mods: "final", desc: "Coordinate helpers mapping 1-based grid columns/rows to screen X/Y and centering content spans.", returns: "int" },
				{ name: "clickContainerSlot / playClickSound / isInside", sig: "protected final void clickContainerSlot(int menuSlotId, int button, ContainerInput inputType)", mods: "final", desc: "Sends a real container interaction via gameMode.handleContainerInput(...), plays UI_BUTTON_CLICK, and tests rectangle hits." }
			]
		},
		{
			id: "ServerScreen",
			kind: "api",
			title: "ServerScreen",
			signature: "public abstract class ServerScreen extends BaseScreen",
			source: "src/client/java/mc/warden/client/gui/base/screens/ServerScreen.java",
			inherits: ["ContainerScreen", "BaseScreen", "ServerScreen"],
			summary: "Primary base class for Hypixel server-backed chest menus. Adds glass-pane filtering, non-grabbing clickServerButton(), recessed slot/button rendering, centered row-grouped sub-menu rendering, wide upper-panel helpers, and a centered raised utility button bar.",
			parameters: [
				{ name: "menu", type: "AbstractContainerMenu", desc: "Server menu container." },
				{ name: "playerInventory", type: "Inventory", desc: "Player inventory." },
				{ name: "title", type: "Component", desc: "Chest title component." },
				{ name: "gridRows", type: "int", desc: "Number of content rows (computeUpperRows(menu) computes 1..5 automatically)." },
				{ name: "extraMiddleHeight", type: "int", desc: "Set to UTILITY_BAR_EXTRA_HEIGHT (18) when rendering the bottom utility bar, or 0 otherwise." }
			],
			fields: [
				{ name: "UTILITY_BTN_SIZE / UTILITY_BTN_GAP", type: "int (18 / 2)", desc: "Button dimensions and gap in the bottom utility bar." },
				{ name: "UTILITY_BAR_TOP_GAP / UTILITY_BAR_EXTRA_HEIGHT", type: "int (6 / 18)", desc: "Vertical spacing below the recessed box and extra height constant." },
				{ name: "UTILITY_ROW_SLOTS", type: "int (9)", desc: "Number of bottom-row slots reserved for navigation/close utilities." }
			],
			examples: [
				{
					caption: "Rendering a 54-slot menu with centered sub-menu rows and a bottom utility bar:",
					code:
`protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    ItemStack hovered = renderSubMenuSlots(graphics, mouseX, mouseY);
    ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
    return !util.isEmpty() ? util : hovered;
}`
				}
			],
			methods: [
				{ name: "computeUpperRows", sig: "protected static int computeUpperRows(AbstractContainerMenu menu)", mods: "static", desc: "Computes row count (1..5) for all container slots above the 9-slot bottom utility row.", returns: "int" },
				{ name: "getContainerSlotCount", sig: "protected int getContainerSlotCount()", mods: "protected", desc: "Returns container slot count excluding the 36 player inventory slots.", returns: "int" },
				{ name: "syncGridSlotPositions / syncSubMenuSlotPositions / syncUtilityBarSlotPositions", sig: "protected final void syncGridSlotPositions()", mods: "final", desc: "Opt-in Slot.x/y synchronization helpers for 9-column grids, centered sub-menu rows, and bottom utility bar slots." },
				{ name: "isHiddenSlot / includeEmptySlot", sig: "protected boolean isHiddenSlot(ItemStack stack)", mods: "hook", desc: "Defaults isHiddenSlot to isGlassPane(stack) and includeEmptySlot to false." },
				{ name: "clickServerButton", sig: "protected final void clickServerButton(int slotIndex, int button, ContainerInput inputType)", mods: "final", desc: "Sends a real server slot click while restoring the slot item and carried stack so client prediction never picks up menu buttons." },
				{ name: "renderServerSlot", sig: "protected final ItemStack renderServerSlot(GuiGraphicsExtractor graphics, int serverSlot, int sx, int sy, int mouseX, int mouseY, [Identifier|ItemStack placeholder])", mods: "final", desc: "Draws a recessed slot box, renders the server item (or optional empty sprite/tinted ItemStack placeholder when hidden/empty), draws hover highlights, and returns the hovered stack.", returns: "ItemStack" },
				{ name: "renderServerButton", sig: "protected final ItemStack renderServerButton(GuiGraphicsExtractor graphics, int serverSlot, int bx, int by, int mouseX, int mouseY)", mods: "final", desc: "Draws a raised 18x18 Minecraft button containing the server item.", returns: "ItemStack" },
				{ name: "renderSubMenuSlots / renderSubMenuButtons / handleSubMenuSlotClick", sig: "protected final ItemStack renderSubMenuSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "final", desc: "Groups visible upper slots per row, centers each row in the box, renders them as recessed slots or raised buttons, and handles non-grabbing clicks." },
				{ name: "renderUtilityBar / handleUtilityBarClick / getUtilityBarSlotAt", sig: "protected final ItemStack renderUtilityBar(GuiGraphicsExtractor graphics, List<Integer> slots, int mouseX, int mouseY)", mods: "final", desc: "Draws and handles clicks for centered 18x18 raised buttons directly below the recessed content box." },
				{ name: "renderPackedSlots / handlePackedSlotClick", sig: "protected final ItemStack renderPackedSlots(GuiGraphicsExtractor graphics, List<Integer> serverSlots, int mouseX, int mouseY)", mods: "final", desc: "Renders an arbitrary list of server slot IDs packed 9 per row inside the grid." },
				{ name: "collectRegionSlots / collectValidSlots / collectUtilityRange / getSubMenuUtilitySlots / getTopAndBottomUtilitySlots", sig: "protected final List<Integer> getSubMenuUtilitySlots()", mods: "final", desc: "Helpers for gathering non-glass, non-barrier slots from chest regions, top row (0..8), and bottom row (containerSlots - 9 .. containerSlots - 1).", returns: "List<Integer>" },
				{ name: "createTabFromSlot / populateServerTabs / selectTabMatchingTitle", sig: "protected final boolean populateServerTabs(int[] leftSlots, int rightSlot)", mods: "final", desc: "Builds and selects SideTabs dynamically from server slot items." },
				{ name: "serverSlotX / serverSlotY / isServerSlotHit / isServerButtonHit / renderServerSlotGrid / handleServerSlotGridClick", sig: "protected final int serverSlotX(int slot)", mods: "final", desc: "Maps 0-based server slot indices directly to 9-column grid coordinates and handles hit testing." },
				{ name: "wideUpperX / wideBoxX / wideBoxY / wideBoxW / drawWideUpperPanelFrame", sig: "protected final void drawWideUpperPanelFrame(GuiGraphicsExtractor graphics, int upperWidth)", mods: "final", desc: "Draws an upper panel wider than 176px centered above the player inventory (used by ForgeScreen, LoadoutsScreen, and AdvancementTreeScreen)." }
			]
		},
		{
			id: "ChestGridScreen",
			kind: "api",
			title: "ChestGridScreen",
			signature: "public abstract class ChestGridScreen extends ContainerScreen",
			source: "src/client/java/mc/warden/client/gui/base/screens/ChestGridScreen.java",
			inherits: ["ContainerScreen", "ChestGridScreen"],
			summary: "Lightweight ContainerScreen base that preserves 100% of vanilla AbstractContainerScreen rendering (`extractSlot`, `hoveredSlot`, `extractLabels`) while drawing SkyGUI recessed frames, hiding filler panes, syncing `Slot.x`/`Slot.y`, and preventing cursor grabs on non-input buttons. Used by `ExperimentationScreen` and `UniversalServerScreen`.",
			parameters: [
				{ name: "menu", type: "AbstractContainerMenu", desc: "ChestMenu wrapped by the screen." },
				{ name: "playerInventory", type: "Inventory", desc: "Player inventory." },
				{ name: "title", type: "Component", desc: "Container title." },
				{ name: "extraMiddleHeight", type: "int", desc: "UTILITY_BAR_EXTRA_HEIGHT (18) when useUtilityBar is true, else 0." },
				{ name: "useUtilityBar", type: "boolean", desc: "Optional 5th parameter (default true). When true, extracts row 5 navigation buttons into a centered bottom bar; when false, renders all rows 0..5 in original coordinates." }
			],
			examples: [
				{
					caption: "Using ChestGridScreen directly for Experimentation Table solver compatibility:",
					code:
`public class ExperimentationScreen extends ChestGridScreen {
    public ExperimentationScreen(AbstractContainerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, UTILITY_BAR_EXTRA_HEIGHT);
    }

    @Override
    protected boolean isHiddenSlot(ItemStack stack) {
        return SlotItemHelper.isFillerPane(stack);
    }
}`
				}
			],
			methods: [
				{ name: "isHiddenSlot", sig: "protected boolean isHiddenSlot(ItemStack stack)", mods: "hook", desc: "Controls which container slots are moved off-screen (-10000, -10000). Defaults to SlotItemHelper.isGlassPane(stack).", returns: "boolean" },
				{ name: "includeEmptySlot", sig: "protected boolean includeEmptySlot(int slot)", mods: "hook", desc: "Return true for slots (such as input slots) that should stay visible even when empty.", returns: "boolean" },
				{ name: "isInputSlot", sig: "protected boolean isInputSlot(int slotIndex)", mods: "hook", desc: "Return true for slots where players should freely pick up or place items; all other slots are cursor-grab protected in slotClicked().", returns: "boolean" },
				{ name: "getUtilitySlots", sig: "protected List<Integer> getUtilitySlots()", mods: "hook", desc: "Collects non-glass, non-barrier bottom-row slots when useUtilityBar is true.", returns: "List<Integer>" },
				{ name: "extractBackground / extractSlot / extractLabels", sig: "public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta)", mods: "override", desc: "Calls super.extractBackground (with generic_54.png skipped by ContainerScreenMixin), draws panel, recessed slots, utility buttons, and lets vanilla extractSlot render visible slots." },
				{ name: "slotClicked", sig: "protected void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput type)", mods: "override", desc: "Calls super.slotClicked so external solver click hooks fire, then immediately restores slot and carried ItemStack when !isInputSlot(slot.index)." },
				{ name: "syncSlotPositions", sig: "protected final void syncSlotPositions()", mods: "final", desc: "Syncs visible container slots, utility bar buttons, and all 36 player inventory slots; moves hidden slots to (-10000, -10000)." }
			]
		},
		{
			id: "SimpleMenuScreen",
			kind: "api",
			title: "SimpleMenuScreen",
			signature: "public class SimpleMenuScreen extends ServerScreen",
			source: "src/client/java/mc/warden/client/gui/base/screens/SimpleMenuScreen.java",
			inherits: ["ContainerScreen", "BaseScreen", "ServerScreen", "SimpleMenuScreen"],
			summary: "Reusable sub-menu screen that renders all non-filler upper-row items as centered rows above a centered bottom utility bar (`Achievements`, `Collections`, `Rewards`, `Quests`, `Your Bags`, `Calendar and Events`, `Heart of the Mountain/Forest Slot`, profile previews, etc.). Also acts as the base class for `NpcShopScreen`.",
			parameters: [
				{ name: "menu", type: "AbstractContainerMenu", desc: "Server menu container." },
				{ name: "playerInventory", type: "Inventory", desc: "Player inventory." },
				{ name: "title", type: "Component", desc: "Menu title." }
			],
			methods: [
				{ name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches Achievements, Dungeoneering, Collections, Rewards, Crafted Minions, Ways to Level Up, Emblems, Tasks, Quests & Chapters, Chapters, Quest Log, Dungeon Journals, Calendar and Events, Your Bags, HOTM/HOTF Slot, Reset HOTM, and Player Profile viewer menus.", returns: "boolean" },
				{ name: "syncContainerSlotPositions", sig: "protected void syncContainerSlotPositions()", mods: "override", desc: "Calls syncSubMenuSlotPositions() so centered rows and utility bar match Slot.x/y." },
				{ name: "isHiddenSlot", sig: "protected boolean isHiddenSlot(ItemStack stack)", mods: "override", desc: "Hides only neutral filler panes via SlotItemHelper.isFillerPane(stack).", returns: "boolean" },
				{ name: "renderContentSlots / handleContentSlotClick", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Delegates to renderSubMenuSlots / handleSubMenuSlotClick and renderUtilityBar / handleUtilityBarClick." }
			]
		},
		{
			id: "UniversalServerScreen",
			kind: "api",
			title: "UniversalServerScreen",
			signature: "public class UniversalServerScreen extends ChestGridScreen",
			source: "src/client/java/mc/warden/client/gui/base/screens/UniversalServerScreen.java",
			inherits: ["ContainerScreen", "ChestGridScreen", "UniversalServerScreen"],
			summary: "Universal catch-all screen extending ChestGridScreen. Hides only filler glass panes while keeping every item, button, and navigation slot in its exact original coordinates with zero cursor grabs. Includes factory helpers for optional centered bottom utility bar (`withUtilityBar`) and interactive input slots (`withInputAndUtilityBar`).",
			parameters: [
				{ name: "menu", type: "AbstractContainerMenu", desc: "ChestMenu instance." },
				{ name: "playerInventory", type: "Inventory", desc: "Player inventory." },
				{ name: "title", type: "Component", desc: "Menu title." },
				{ name: "useUtilityBar", type: "boolean (protected ctor)", desc: "Whether to extract bottom-row actions into the centered utility bar." },
				{ name: "inputSlots", type: "int... (protected ctor)", desc: "Slot indices allowed to display when empty and accept item placement/removal." }
			],
			methods: [
				{ name: "withUtilityBar", sig: "public static UniversalServerScreen withUtilityBar(AbstractContainerMenu menu, Inventory playerInventory, Component title)", mods: "static", desc: "Factory enabling the centered bottom utility bar (used for Forge Confirm Process).", returns: "UniversalServerScreen" },
				{ name: "withInputAndUtilityBar", sig: "public static UniversalServerScreen withInputAndUtilityBar(AbstractContainerMenu menu, Inventory playerInventory, Component title, int... inputSlots)", mods: "static", desc: "Factory enabling both the utility bar and explicit interactive empty/input slots (used for George's Offer Pets with slot 13).", returns: "UniversalServerScreen" },
				{ name: "isUniversalMenu", sig: "public static boolean isUniversalMenu(AbstractContainerMenu menu)", mods: "static", desc: "Fallback detector matching 3..6 row ChestMenus framed with filler panes at slots (0, 8) or ending with a Hopper / \"Close\" Barrier at containerSlots - 5.", returns: "boolean" },
				{ name: "isHiddenSlot / includeEmptySlot / isInputSlot", sig: "protected boolean isInputSlot(int slotIndex)", mods: "override", desc: "Hides filler panes and exposes declared inputSlots to vanilla item interaction while protecting all other slots.", returns: "boolean" }
			]
		}
	]
});
