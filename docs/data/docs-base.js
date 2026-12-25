/* SkyGUI V2 Documentation — Core GUI Framework (4 classes) */
window.SKYGUI_DOCS.registerGroup({
	id: "core-gui",
	title: "Core GUI Framework",
	pages: [
		{
			id: "SkyGuiScreen",
			kind: "api",
			title: "SkyGuiScreen",
			signature: "public abstract class mc.warden.client.gui.core.SkyGuiScreen extends ContainerScreen",
			source: "src/client/java/mc/warden/client/gui/core/SkyGuiScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen"],
			summary: "Unified V2 base class extending Minecraft ContainerScreen directly. Declares every container slot via a single SlotLayout, keeps Slot.x/y synced per frame, pins slot rendering against external chest-layout overrides via GuiGraphicsExtractorMixin, hosts attached SearchPopups, draws the centered/cornered utility bar, and wraps render/click paths in fallbackToVanilla protection.",
			parameters: [
				{ name: "menu", type: "AbstractContainerMenu", desc: "Server-backed ChestMenu instance." },
				{ name: "playerInventory", type: "Inventory", desc: "Local player inventory." },
				{ name: "title", type: "Component", desc: "Container title received from the server." },
				{ name: "gridRows", type: "int", desc: "Content grid rows (>= 1); computes contentHeight = gridRows * 18." },
				{ name: "extraMiddleHeight", type: "int", desc: "Vertical gap between the content area and player inventory (usually UTILITY_BAR_EXTRA_HEIGHT = 18)." },
				{ name: "upperPanelWidth", type: "int", desc: "Optional wider upper frame width (defaults to PANEL_WIDTH = 176)." }
			],
			fields: [
				{ name: "PANEL_WIDTH / CONTENT_X_OFFSET / CONTENT_Y_OFFSET / CONTENT_WIDTH", type: "int (176 / 7 / 14 / 162)", desc: "Standard 9-column upper panel geometry." },
				{ name: "GRID_COLS / SLOT_SIZE / SLOT_INNER_SIZE / SLOT_PADDING", type: "int (9 / 18 / 16 / 1)", desc: "Grid column count and item box pixel metrics." },
				{ name: "HOTBAR_GAP / PLAYER_INV_SLOTS / INV_SECTION_GAP / INV_BOTTOM_HEIGHT", type: "int (4 / 36 / 11 / 82)", desc: "Player inventory alignment constants." },
				{ name: "HEADER_TEXT_COLOR", type: "int (0xFF404040)", desc: "Panel title text color." },
				{ name: "UTILITY_BTN_SIZE / UTILITY_BTN_GAP / UTILITY_BAR_TOP_GAP / UTILITY_BAR_EXTRA_HEIGHT", type: "int (18 / 2 / 6 / 18)", desc: "Bottom utility bar button pitch, spacing, and height." }
			],
			examples: [
				{
					caption: "Minimal SkyGuiScreen subclass defining a custom layout and utility bar:",
					code:
`public class ExampleScreen extends SkyGuiScreen {
    public ExampleScreen(AbstractContainerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
    }

    @Override
    protected void buildLayout(SlotLayout.Builder builder) {
        layoutTrimmedRows(builder, Math.max(0, getContainerSlotCount() - GRID_COLS),
                stack -> !stack.isEmpty() && !SlotItemHelper.isFillerPane(stack));
        placeBottomUtilityBar(builder);
    }
}`
				}
			],
			methods: [
				{ name: "buildLayout", sig: "protected abstract void buildLayout(SlotLayout.Builder builder)", mods: "abstract", desc: "Declares the SlotRole and panel-relative (x, y) coordinates for every active container slot; unmapped slots remain HIDDEN at (-10000, -10000)." },
				{ name: "drawContentExtras / drawUpperFrame / drawContentTray", sig: "protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "hook", desc: "Hooks to draw panel chrome, optional recessed content tray (default false), cards, progress meters, or side tabs before slots render." },
				{ name: "handleCustomClick", sig: "protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick)", mods: "hook", desc: "Processes custom widget clicks before vanilla slotClicked handling; returning true consumes the click.", returns: "boolean" },
				{ name: "placeUtilitySlots / placeBottomUtilityBar", sig: "protected final void placeUtilitySlots(SlotLayout.Builder builder, List<Integer> utilSlots)", mods: "final", desc: "Pins Previous Page arrow far-left and Next Page arrow far-right while centering Go Back and middle utility controls cleanly." },
				{ name: "isPreviousPageButton / isNextPageButton", sig: "public static boolean isPreviousPageButton(int slotIndex, int totalSlots, boolean isArrow, String lowerName)", mods: "static", desc: "Pure helper identifying corner pagination arrows while excluding Go Back arrows.", returns: "boolean" },
				{ name: "layoutTrimmedRows", sig: "protected final void layoutTrimmedRows(SlotLayout.Builder builder, int upperEnd, Predicate<ItemStack> visiblePredicate)", mods: "final", desc: "Packs visible upper slots row-by-row centered horizontally and vertically inside the content box." },
				{ name: "collectUtilityRange / collectValidUtilitySlots / collectBottomUtilitySlots / isValidActionSlot", sig: "protected final List<Integer> collectBottomUtilitySlots()", mods: "final", desc: "Collects non-empty, non-glass, non-barrier utility button slots.", returns: "List<Integer>" },
				{ name: "drawRaisedButtonForSlot / drawRaisedButtonForRange / isSlotEntryHit / playClickIfSlotRangeHit", sig: "protected final void drawRaisedButtonForSlot(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int slot)", mods: "final", desc: "Draws raised Minecraft button backgrounds behind mapped BUTTON or UTILITY slots and handles hit-testing/click sounds." },
				{ name: "attachSearchPopup / handleSearchSignClick / submitSignSearch / findSearchSignSlot", sig: "protected final boolean submitSignSearch(String query, Consumer<String> onRecordRecent, int... preferredSignSlots)", mods: "final", desc: "Hosts a docked right-side SearchPopup and routes queries through SignSearchBridge.", returns: "boolean" },
				{ name: "clickHiddenButtonSlot / clickSlotSafely", sig: "protected final void clickHiddenButtonSlot(int slotIndex, int button, ContainerInput inputType)", mods: "final", desc: "Dispatches a server slot click for custom-rendered SlotRole.HIDDEN controls while preventing cursor grabs." },
				{ name: "adjustSlotRenderX / adjustSlotRenderY / extractSlot", sig: "public static int adjustSlotRenderX(GuiGraphicsExtractor graphics, int fallbackX)", mods: "static", desc: "Used by GuiGraphicsExtractorMixin during super.extractSlot(...) to keep resource-pack slot textures while pinning item coordinates to the active SlotEntry.", returns: "int" },
				{ name: "extractRenderState / extractBackground / mouseClicked / slotClicked", sig: "public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta)", mods: "override", desc: "Keeps SlotLayout synced, draws the conditional [D] debug button when SkyGuiConfig.isDebugMode() is true, enforces SlotRole click/grab rules, and falls back to vanilla on RuntimeException." }
			]
		},

		{
			id: "SlotLayout",
			kind: "api",
			title: "SlotLayout",
			signature: "public final class mc.warden.client.gui.core.SlotLayout",
			source: "src/client/java/mc/warden/client/gui/core/SlotLayout.java",
			summary: "Immutable pure-Java layout snapshot describing every container slot's SlotRole, panel-relative (x, y) coordinates, and recessed frame visibility. Easily unit-tested without Minecraft runtime.",
			fields: [
				{ name: "HIDDEN_COORD", type: "int (-10000)", desc: "Off-screen coordinate assigned to SlotRole.HIDDEN slots." },
				{ name: "SlotEntry (record)", type: "(int index, SlotRole role, int x, int y, boolean drawFrame)", desc: "Single slot placement descriptor." }
			],
			methods: [
				{ name: "builder", sig: "public static Builder builder(int containerSize)", mods: "static", desc: "Creates a layout builder initialized with all slots set to SlotRole.HIDDEN.", returns: "SlotLayout.Builder" },
				{ name: "roleOf / entryOf / entries / utilitySlots / containerSize", sig: "public SlotEntry entryOf(int slotIndex)", desc: "Reads the assigned role, entry, immutable list of all entries, and ordered utility slot indices.", returns: "SlotEntry" },
				{ name: "Builder.set / hide / hideAll / placeGrid / placeUtilityBar / build", sig: "public Builder placeUtilityBar(List<Integer> slots, int barStartX, int barY, int btnSize, int btnGap)", desc: "Builder helpers for single slots, 18px grids, and centered horizontal utility strips.", returns: "Builder" }
			]
		},

		{
			id: "SlotRole",
			kind: "api",
			title: "SlotRole",
			signature: "public enum mc.warden.client.gui.core.SlotRole",
			source: "src/client/java/mc/warden/client/gui/core/SlotRole.java",
			summary: "Explicit behavior contract assigned to each slot inside a SlotLayout, separating item rendering, clickability, and cursor-grab protection cleanly.",
			fields: [
				{ name: "HIDDEN", type: "SlotRole", desc: "Moved off-screen to -10000; never rendered or clickable." },
				{ name: "BUTTON", type: "SlotRole", desc: "Visible clickable server button; blocks cursor grabs automatically." },
				{ name: "DISPLAY", type: "SlotRole", desc: "Visible read-only icon; blocks clicks and cursor grabs." },
				{ name: "INPUT", type: "SlotRole", desc: "Real interactive storage/crafting/pet-offer slot; allows pickup, drag, and shift-click." },
				{ name: "UTILITY", type: "SlotRole", desc: "Bottom utility bar button; drawn on raised widget/button plate and blocks cursor grabs." }
			],
			methods: [
				{ name: "isVisible", sig: "public boolean isVisible()", desc: "Returns true for all roles except HIDDEN.", returns: "boolean" },
				{ name: "allowsItemPickup", sig: "public boolean allowsItemPickup()", desc: "Returns true only for INPUT.", returns: "boolean" },
				{ name: "blocksCursorGrab", sig: "public boolean blocksCursorGrab()", desc: "Returns true for BUTTON, DISPLAY, and UTILITY.", returns: "boolean" },
				{ name: "isClickable", sig: "public boolean isClickable()", desc: "Returns true for BUTTON, INPUT, and UTILITY.", returns: "boolean" }
			]
		},

		{
			id: "SlotSelectors",
			kind: "api",
			title: "SlotSelectors",
			signature: "public final class mc.warden.client.gui.core.SlotSelectors",
			source: "src/client/java/mc/warden/client/gui/core/SlotSelectors.java",
			summary: "Pure-Java slot index list builders shared by declarative ScreenDefinitions specs and custom screens.",
			fields: [
				{ name: "GRID_COLS", type: "int (9)", desc: "Standard chest column count." }
			],
			methods: [
				{ name: "slots", sig: "public static List<Integer> slots(int... indices)", mods: "static", desc: "Wraps explicit slot indices into a list.", returns: "List<Integer>" },
				{ name: "range", sig: "public static List<Integer> range(int startInclusive, int endExclusive)", mods: "static", desc: "Returns contiguous slot indices in [startInclusive, endExclusive).", returns: "List<Integer>" },
				{ name: "region", sig: "public static List<Integer> region(int startRow, int startCol, int rows, int cols)", mods: "static", desc: "Selects a rectangular block of slots in 9-column chest coordinates.", returns: "List<Integer>" },
				{ name: "row / col / bottomRow / upperSlots", sig: "public static List<Integer> bottomRow(int containerSize)", mods: "static", desc: "Convenience selectors for whole rows, columns, bottom utility row, or upper container slots.", returns: "List<Integer>" }
			]
		}
	]
});
