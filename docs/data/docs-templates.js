/* SkyGUI Documentation — Template Screen Classes (7 classes) */
window.SKYGUI_DOCS.registerGroup({
  id: "template-screens",
  title: "Template Screen Classes",
  pages: [
    {
      id: "CardGridScreen",
      kind: "api",
      title: "CardGridScreen",
      signature: "public abstract class mc.warden.client.gui.base.screens.templates.CardGridScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/base/screens/templates/CardGridScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "CardGridScreen"],
      layoutSummary: "Fixed 5-row grid height + utility bar. Renders selected container slots as a 2-column scrollable grid of 74x20 recessed cards with SlimScrollbar and optional progress bar fill.",
      summary: "Reusable template for summary screens whose items represent key-value stats or status cards rather than standard inventory icons (used by StatsBreakdownScreen and ActiveEffectsScreen).",
      notes: [
        { warn: false, text: "Always initializes with gridRows = 5 and extraMiddleHeight = UTILITY_BAR_EXTRA_HEIGHT so 4 rows of 2 cards (8 cards visible at once) fit comfortably above the bottom utility strip." }
      ],
      parameters: [
        { name: "menu", type: "AbstractContainerMenu", desc: "Server-backed container menu instance." },
        { name: "playerInventory", type: "Inventory", desc: "Client player inventory." },
        { name: "title", type: "Component", desc: "Chest screen title component." }
      ],
      fields: [
        { name: "CARD_COLS", type: "int (2)", desc: "Two cards rendered side-by-side per viewport row." },
        { name: "CARD_W / CARD_H / CARD_GAP", type: "int (74 / 20 / 2)", desc: "Dimensions and inter-card margin for each recessed card." },
        { name: "VISIBLE_ROWS", type: "int (4)", desc: "Number of card rows visible simultaneously (8 cards per page)." },
        { name: "SCROLLBAR_W / SCROLLBAR_GAP", type: "int (6 / 3)", desc: "Width and right-edge gap of the SlimScrollbar track." },
        { name: "TEXT_SCALE", type: "float (0.72F)", desc: "Scale factor for the two-line card label and value text." },
        { name: "NAME_TEXT_COLOR / VALUE_TEXT_COLOR", type: "int (0xFFD0D0D0 / 0xFFFFFFFF)", desc: "Default ARGB colors for card title and numeric value lines." }
      ],
      examples: [
        {
          caption: "Minimal 2-column card screen subclass",
          code: `public class ExampleCardScreen extends CardGridScreen {
    public ExampleCardScreen(AbstractContainerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected List<Integer> getCardSlots() {
        return collectRegionSlots(1, 1, 3, 7);
    }

    @Override
    protected float getCardProgress(ItemStack stack) {
        return SlotItemHelper.parseLorePercent(stack);
    }
}`
        }
      ],
      methods: [
        {
          name: "getCardSlots",
          sig: "protected abstract List<Integer> getCardSlots()",
          mods: "abstract",
          desc: "Returns the ordered container slot indices to render as recessed 2-column cards. Empty slots or filtered glass panes should be excluded by the caller.",
          returns: "List<Integer>"
        },
        {
          name: "getCardUtilitySlots",
          sig: "protected List<Integer> getCardUtilitySlots()",
          desc: "Returns bottom-row utility button slot indices shown beneath the card viewport. Defaults to getSubMenuUtilitySlots().",
          returns: "List<Integer>"
        },
        {
          name: "splitCardText",
          sig: "protected String[] splitCardText(ItemStack stack)",
          desc: "Splits an item's hover name into [label, trailingValue] if the final space-separated token begins with a digit, '+', or '-'.",
          params: [{ name: "stack", type: "ItemStack", desc: "Card item stack." }],
          returns: "String[]"
        },
        {
          name: "getCardProgress",
          sig: "protected float getCardProgress(ItemStack stack)",
          desc: "Returns an optional 0.0–1.0 progress bar fill drawn along the bottom of the card, or a negative value (-1.0F) to disable the progress bar.",
          params: [{ name: "stack", type: "ItemStack", desc: "Card item stack." }],
          returns: "float"
        },
        {
          name: "renderContentSlots",
          sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)",
          mods: "override",
          desc: "Renders the clamped 2x4 viewport of recessed cards, vertical SlimScrollbar, and utility bar, returning the hovered ItemStack for tooltip rendering.",
          returns: "ItemStack"
        },
        {
          name: "handleContentSlotClick",
          sig: "protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown)",
          mods: "override",
          desc: "Handles scrollbar dragging, card clicks (forwarding PICKUP or QUICK_MOVE to the underlying server slot), and bottom utility bar clicks.",
          returns: "boolean"
        },
        {
          name: "mouseReleased / mouseDragged / mouseScrolled",
          sig: "public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)",
          mods: "override",
          desc: "Delegates pointer wheel scrolling and scrollbar thumb drag tracking to the SlimScrollbar instance.",
          returns: "boolean"
        }
      ]
    },

    {
      id: "NodeTrackScreen",
      kind: "api",
      title: "NodeTrackScreen",
      signature: "public abstract class mc.warden.client.gui.base.screens.templates.NodeTrackScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/base/screens/templates/NodeTrackScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "NodeTrackScreen"],
      summary: "Lightweight base class above AdvancementTreeScreen providing shared node state constants, stained-glass state detection, and orthogonal track segment drawing.",
      parameters: [
        { name: "menu", type: "AbstractContainerMenu", desc: "Server-backed container menu." },
        { name: "playerInventory", type: "Inventory", desc: "Client player inventory." },
        { name: "title", type: "Component", desc: "Screen title." },
        { name: "gridRows", type: "int", desc: "Logical chest grid rows allocated to the middle area." },
        { name: "extraMiddleHeight", type: "int", desc: "Extra pixels reserved for bottom utility bars." }
      ],
      fields: [
        { name: "STATE_UNLOCKED", type: "int (0)", desc: "Completed/unlocked progression state (green/lime glass)." },
        { name: "STATE_IN_PROGRESS", type: "int (1)", desc: "Active/in-progress progression state (yellow/orange glass)." },
        { name: "STATE_LOCKED", type: "int (2)", desc: "Locked/unstarted progression state." }
      ],
      methods: [
        {
          name: "paneNodeState",
          sig: "protected static int paneNodeState(ItemStack stack)",
          mods: "static",
          desc: "Classifies a stained-glass pane ItemStack into STATE_UNLOCKED (lime/green), STATE_IN_PROGRESS (yellow/orange), or STATE_LOCKED.",
          params: [{ name: "stack", type: "ItemStack", desc: "Glass pane item stack." }],
          returns: "int"
        },
        {
          name: "trackColor",
          sig: "protected static int trackColor(int state)",
          mods: "static",
          desc: "Maps a progression state integer to its track connector ARGB color (0xFF3E8E41, 0xFFD4A017, or 0xFF4A4A4A).",
          params: [{ name: "state", type: "int", desc: "One of STATE_UNLOCKED, STATE_IN_PROGRESS, or STATE_LOCKED." }],
          returns: "int"
        },
        {
          name: "drawTrackSegment",
          sig: "protected static void drawTrackSegment(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color)",
          mods: "static",
          desc: "Draws a 2px-thick horizontal or vertical connector bar between two axis-aligned coordinates.",
          params: [
            { name: "graphics", type: "GuiGraphicsExtractor", desc: "Active GUI draw context." },
            { name: "x1 / y1 / x2 / y2", type: "int", desc: "Axis-aligned segment endpoints." },
            { name: "color", type: "int", desc: "ARGB connector line color." }
          ]
        }
      ]
    },

    {
      id: "AdvancementTreeScreen",
      kind: "api",
      title: "AdvancementTreeScreen",
      signature: "public abstract class mc.warden.client.gui.base.screens.templates.AdvancementTreeScreen extends NodeTrackScreen",
      source: "src/client/java/mc/warden/client/gui/base/screens/templates/AdvancementTreeScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "NodeTrackScreen", "AdvancementTreeScreen"],
      layoutSummary: "Wide dark-slate scissored viewport (up to DEFAULT_UPPER_W = 204px) with orthogonal GraphEdge connectors, styled GraphNode tiles, vertical SlimScrollbar, and a bottom utility bar.",
      summary: "General scrollable node-and-edge graph template inspired by Minecraft's advancements window. Used directly by LevelingScreen, SkillDetailScreen, CalendarScreen, and BestiaryScreen, and extended by TieredPerkTreeScreen for HotM/HotF.",
      notes: [
        { warn: false, text: "Defines three public nested types: NodeStyle enum (LOCKED, UNLOCKED, GOLD), GraphNode record, and GraphEdge record." },
        { warn: false, text: "If your mod resource pack includes custom widgets under textures/gui/sprites/widget/<prefix>_frame_locked.png (plus _unlocked and _gold), drawCustomSprite() automatically uses them; otherwise it falls back to crisp beveled fill boxes." }
      ],
      parameters: [
        { name: "menu", type: "AbstractContainerMenu", desc: "Server-backed container menu." },
        { name: "playerInventory", type: "Inventory", desc: "Client player inventory." },
        { name: "title", type: "Component", desc: "Screen title." },
        { name: "viewportRows", type: "int", desc: "Optional row count controlling viewport height (default DEFAULT_VIEWPORT_ROWS = 6)." },
        { name: "upperWidth", type: "int", desc: "Optional upper tree box width in pixels (default DEFAULT_UPPER_W = 204)." }
      ],
      fields: [
        { name: "NodeStyle (enum)", type: "LOCKED | UNLOCKED | GOLD", desc: "Visual badge/frame style rendered around each GraphNode." },
        { name: "GraphNode (record)", type: "(int id, int x, int y, int size, ItemStack icon, int slotIndex, NodeStyle style, String badgeText, boolean clickable)", desc: "Represents one interactive node in graph-space coordinates. Convenience 7-arg constructor defaults size = 18 and clickable = slotIndex >= 0." },
        { name: "GraphEdge (record)", type: "(int x1, int y1, int x2, int y2, boolean unlocked)", desc: "Directed connector drawn behind nodes; draws an L-shaped elbow automatically when x1 != x2 and y1 != y2." },
        { name: "DEFAULT_UPPER_W / DEFAULT_VIEWPORT_ROWS / DEFAULT_NODE_SIZE", type: "int (204 / 6 / 18)", desc: "Default tree frame width, height in slot rows, and square node tile size." },
        { name: "TREE_BG_COLOR / LINE_UNLOCKED_COLOR / LINE_LOCKED_COLOR", type: "int (0xFF202024 / 0xFFD0D0D0 / 0xFF525252)", desc: "Subtle stone-grid viewport background and edge colors." },
        { name: "scrollbar", type: "SlimScrollbar", desc: "Protected vertical scrollbar managing pixel scroll offsets inside the scissored tree viewport." }
      ],
      examples: [
        {
          caption: "Linear node progression graph with orthogonal edges",
          code: `public class ExampleTreeScreen extends AdvancementTreeScreen {
    public ExampleTreeScreen(AbstractContainerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
    }

    @Override
    protected List<GraphNode> buildNodes(int vw, int vh) {
        List<GraphNode> nodes = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            ItemStack s = this.menu.getSlot(10 + i).getItem();
            NodeStyle style = i < 2 ? NodeStyle.UNLOCKED : NodeStyle.LOCKED;
            nodes.add(new GraphNode(i, 12 + i * 32, 24, s, 10 + i, style, String.valueOf(i + 1)));
        }
        return nodes;
    }

    @Override
    protected List<GraphEdge> buildEdges(int vw, int vh) {
        return List.of(new GraphEdge(21, 33, 149, 33, true));
    }

    @Override
    protected int[] getUtilitySlots() {
        return new int[]{48, 49, 50};
    }
}`
        }
      ],
      methods: [
        { name: "buildNodes", sig: "protected abstract List<GraphNode> buildNodes(int viewportWidth, int viewportHeight)", mods: "abstract", desc: "Produces all GraphNode records in tree-local coordinates for the current frame.", returns: "List<GraphNode>" },
        { name: "buildEdges", sig: "protected abstract List<GraphEdge> buildEdges(int viewportWidth, int viewportHeight)", mods: "abstract", desc: "Produces GraphEdge connectors linking nodes.", returns: "List<GraphEdge>" },
        { name: "getUtilitySlots", sig: "protected abstract int[] getUtilitySlots()", mods: "abstract", desc: "Returns container slot indices placed in the horizontal bottom utility strip.", returns: "int[]" },
        { name: "getGraphContentHeight", sig: "protected int getGraphContentHeight()", desc: "Returns virtual scrollable pixel height of the graph (defaults to contentHeight - 2, disabling scroll when <= innerH).", returns: "int" },
        { name: "getTreeSpritePrefix", sig: "protected String getTreeSpritePrefix()", desc: "Returns sprite prefix for widget/<prefix>_frame_* resource-pack overrides (default \"tree\").", returns: "String" },
        { name: "renderViewportExtras", sig: "protected ItemStack renderViewportExtras(GuiGraphicsExtractor graphics, int vpX, int vpY, int treeAreaW, int innerH, int scrollY, int mouseX, int mouseY)", desc: "Hook called inside the scissored tree viewport before edges/nodes, used for tier side rails or lane headers. May return a hovered ItemStack for tooltips.", returns: "ItemStack" },
        { name: "onNodeClicked", sig: "protected void onNodeClicked(GraphNode node, int button, ContainerInput inputType)", desc: "Called when a clickable GraphNode is pressed. Default plays click sound and clicks node.slotIndex().", returns: "void" },
        { name: "onCustomScroll / onCustomScrollbarClick / renderScrollbar", sig: "protected void renderScrollbar(GuiGraphicsExtractor graphics, int sbX, int sbY, int sbW, int sbH, int innerH)", desc: "Protected hooks allowing subclasses (such as TieredPerkTreeScreen) to override pixel scrolling with server-paged scrolling.", returns: "void" },
        { name: "drawCustomSprite", sig: "protected final boolean drawCustomSprite(GuiGraphicsExtractor graphics, String suffix, int x, int y, int w, int h)", mods: "final", desc: "Attempts to blit widget/<prefix>_<suffix> using GuiDrawer.drawOptionalSprite(); returns false if absent.", returns: "boolean" },
        { name: "boxX / boxY / boxW", sig: "protected final int boxX()", mods: "final", desc: "Returns the centered upper tree frame origin and clamped width.", returns: "int" },
        { name: "renderContentSlots / handleContentSlotClick", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Clips the tree area via enableScissor(), draws edges/nodes, renders scrollbar and bottom utility buttons, and handles clicks/drags/wheel events.", returns: "ItemStack" }
      ]
    },

    {
      id: "TieredPerkTreeScreen",
      kind: "api",
      title: "TieredPerkTreeScreen",
      signature: "public abstract class mc.warden.client.gui.base.screens.templates.TieredPerkTreeScreen extends AdvancementTreeScreen",
      source: "src/client/java/mc/warden/client/gui/base/screens/templates/TieredPerkTreeScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "NodeTrackScreen", "AdvancementTreeScreen", "TieredPerkTreeScreen"],
      layoutSummary: "Vertical 5-row x 7-column tree grid inside AdvancementTreeScreen with left-hand Tier badges (I..X), orthogonal inter-perk connectors, and server-paged up/down scrolling.",
      summary: "Specialized tree template for Hypixel's vertical tiered perk trees — Heart of the Mountain (Hotm) and Heart of the Forest (Hotf). Converts visible chest rows into connected GraphNodes and maps scrollbar clicks/wheel events to server page-up/down slots.",
      notes: [
        { warn: false, text: "Rather than local pixel scrolling, TieredPerkTreeScreen detects the current lowest visible tier from slot 0 (or col-0 rail glass panes) and throttles wheel/scrollbar paging with SCROLL_COOLDOWN_MS = 120ms via getPageUpSlot() / getPageDownSlot()." }
      ],
      parameters: [
        { name: "menu", type: "AbstractContainerMenu", desc: "Server-backed 54-slot chest container menu." },
        { name: "playerInventory", type: "Inventory", desc: "Client player inventory." },
        { name: "title", type: "Component", desc: "Chest title." },
        { name: "viewportRows", type: "int", desc: "Optional viewport row count." },
        { name: "upperWidth", type: "int", desc: "Optional frame width." }
      ],
      fields: [
        { name: "DEFAULT_VISIBLE_TIERS / DEFAULT_TOTAL_TIERS", type: "int (5 / 10)", desc: "Visible tier rows per server page and default maximum tier count." },
        { name: "ROW_PITCH / COL_PITCH", type: "int (22 / 22)", desc: "Center-to-center spacing (DEFAULT_NODE_SIZE + 4) between perk tiles." },
        { name: "TIER_BADGE_SIZE / RAIL_PAD_X / RAIL_TO_TREE_GAP", type: "int (16 / 3 / 6)", desc: "Left tier indicator rail geometry." },
        { name: "SCROLL_COOLDOWN_MS", type: "long (120L)", desc: "Minimum millisecond delay between consecutive server scroll clicks." }
      ],
      methods: [
        { name: "getPageUpSlot / getPageDownSlot", sig: "protected int getPageUpSlot()", desc: "Returns container slot indices clicked when scrolling up/down (defaults: 8 and 53).", returns: "int" },
        { name: "getVisibleTiers / getTotalTiers", sig: "protected int getVisibleTiers()", desc: "Configures visible rows per page and total server tree tiers (Hotm/Hotf can override e.g. to 10/7 tiers).", returns: "int" },
        { name: "isPerkSlot / isLockedPerk / isGoldPerk", sig: "protected boolean isPerkSlot(ItemStack stack)", desc: "Predicates determining which grid items become perk nodes, locked (coal/coal_block), or maxed/token-gold (diamond/emerald_block/redstone_block).", returns: "boolean" },
        { name: "extractPerkLevel", sig: "protected int extractPerkLevel(ItemStack stack)", desc: "Parses leading \"Level N\" from item lore to draw level badges and compute unlock state.", returns: "int" },
        { name: "buildNodes / buildEdges / renderViewportExtras", sig: "protected List<GraphNode> buildNodes(int viewportWidth, int viewportHeight)", mods: "override", desc: "Scans columns 1..7 across visible rows, builds tier badges from col 0 on the left rail, and infers vertical/horizontal perk tree edges.", returns: "List<GraphNode>" },
        { name: "onCustomScroll / onCustomScrollbarClick / renderScrollbar", sig: "protected boolean onCustomScroll(boolean scrollUp)", mods: "override", desc: "Routes mouse wheel and scrollbar track clicks to server page-up/down slots using the virtual tier offset.", returns: "boolean" }
      ]
    },

    {
      id: "SearchableScreen",
      kind: "api",
      title: "SearchableScreen",
      signature: "public abstract class mc.warden.client.gui.base.screens.templates.SearchableScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/base/screens/templates/SearchableScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen"],
      layoutSummary: "Re-centers panelX dynamically when its SearchPopup opens so both the main GUI and floating right-hand SearchPopup stay inside the screen.",
      summary: "Base template adding live inline SearchPopup and server sign-search submission support via SignSearchBridge.",
      parameters: [
        { name: "menu", type: "AbstractContainerMenu", desc: "Server-backed container menu." },
        { name: "playerInventory", type: "Inventory", desc: "Client player inventory." },
        { name: "title", type: "Component", desc: "Screen title." },
        { name: "gridRows", type: "int", desc: "Chest row count for the upper panel." },
        { name: "extraMiddleHeight", type: "int", desc: "Extra middle height reserved below the slot grid." }
      ],
      fields: [
        { name: "searchPopup", type: "SearchPopup", desc: "Attached floating search widget; null until attachSearchPopup() or attachSignSearch() is called." }
      ],
      methods: [
        { name: "attachSearchPopup", sig: "protected final void attachSearchPopup(SearchPopup popup)", mods: "final", desc: "Attaches a custom SearchPopup instance (used by TabbedBrowserScreen with ItemCatalog).", returns: "void" },
        { name: "attachSignSearch", sig: "protected final void attachSignSearch(List<String> recentSearches, Supplier<List<Integer>> candidateSlotsSupplier, UnaryOperator<String> nameNormalizer)", mods: "final", desc: "Configures an autocomplete SearchPopup over live menu slots that submits queries via SignSearchBridge into any oak_sign/search slot.", returns: "void" },
        { name: "tryToggleSearchPopup / tryToggleSubMenuSearchPopup", sig: "protected final boolean tryToggleSearchPopup(List<Integer> utilSlots, double mx, double my)", mods: "final", desc: "Intercepts clicks on a search sign slot in either the utility bar or upper sub-menu grid and toggles the SearchPopup instead of opening the server sign directly.", returns: "boolean" },
        { name: "isSearchSignSlot", sig: "protected boolean isSearchSignSlot(int slotIndex)", desc: "Returns true if the slot contains a SignItem or an item whose name contains \"search\".", returns: "boolean" },
        { name: "updateLayoutForSearch", sig: "protected final void updateLayoutForSearch()", mods: "final", desc: "Recalculates panelX/leftPos and updates SearchPopup anchor bounds whenever the popup opens or closes.", returns: "void" },
        { name: "searchMinPanelX / searchPopupY", sig: "protected int searchMinPanelX()", desc: "Hooks allowing subclasses with left side-tabs (TabbedBrowserScreen) to shift minimum X/Y bounds for the popup.", returns: "int" }
      ]
    },

    {
      id: "SearchableSubMenuScreen",
      kind: "api",
      title: "SearchableSubMenuScreen",
      signature: "public abstract class mc.warden.client.gui.base.screens.templates.SearchableSubMenuScreen extends SearchableScreen",
      source: "src/client/java/mc/warden/client/gui/base/screens/templates/SearchableSubMenuScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "SearchableSubMenuScreen"],
      summary: "Ready-to-use SearchableScreen subclass for multi-row chest menus that want automatic trimmed rows, bottom utility bar, and inline SignSearchBridge search over upper slots (used by StorageBagScreen and SkyblockMenuScreen sub-menus).",
      parameters: [
        { name: "menu", type: "AbstractContainerMenu", desc: "Server-backed container menu." },
        { name: "playerInventory", type: "Inventory", desc: "Client player inventory." },
        { name: "title", type: "Component", desc: "Screen title." },
        { name: "recentSearches", type: "List<String>", desc: "Mutable session list storing up to 10 recent search terms." }
      ],
      methods: [
        { name: "renderContentSlots", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Calls renderSubMenuSlots() for the upper rows and renderUtilityBar(getSubMenuUtilitySlots()) at the bottom.", returns: "ItemStack" },
        { name: "handleContentSlotClick", sig: "protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown)", mods: "override", desc: "Checks tryToggleSubMenuSearchPopup(), upper sub-menu clicks, utility search toggles, and utility bar clicks.", returns: "boolean" }
      ]
    },

    {
      id: "TabbedBrowserScreen",
      kind: "api",
      title: "TabbedBrowserScreen",
      signature: "public abstract class mc.warden.client.gui.base.screens.templates.TabbedBrowserScreen extends SearchableScreen",
      source: "src/client/java/mc/warden/client/gui/base/screens/templates/TabbedBrowserScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "TabbedBrowserScreen"],
      layoutSummary: "Dual-mode screen: in browser mode, renders left/right SideTabs populated directly from server category slots, a packed 4x6 grid (rows 1..4, cols 2..7), and a bottom utility strip; in sub-pages (item view, buy order, bin), automatically switches to clean trimmed sub-menu rendering.",
      summary: "Full-featured catalog browser base class backing BazaarScreen and AuctionScreen. Supports ItemCatalog indexing, recent-search autocomplete popups, live SignSearchBridge query injection, and seamless transition into drill-down sub-menus.",
      parameters: [
        { name: "menu", type: "AbstractContainerMenu", desc: "Server-backed container menu." },
        { name: "playerInventory", type: "Inventory", desc: "Client player inventory." },
        { name: "title", type: "Component", desc: "Screen title." },
        { name: "gridRows", type: "int", desc: "Chest grid row count (4 for browser layout, or computeFallbackRows(menu) for sub-menus)." },
        { name: "browserLayout", type: "boolean", desc: "True on the main category browser page; false on drill-down order/item pages." },
        { name: "catalog", type: "ItemCatalog", desc: "Search catalog storing recorded Hypixel items and recent searches." },
        { name: "leftTabSlots", type: "int[]", desc: "Server slot indices along column 0 representing left category SideTabs." },
        { name: "rightTabSlot", type: "int", desc: "Server slot index representing the right-hand Search tab." },
        { name: "utilitySlots", type: "int[]", desc: "Server slot indices for bottom utility controls." }
      ],
      fields: [
        { name: "CHEST_54_SLOTS", type: "int (54)", desc: "Expected container size for main 6-row Hypixel browser menus." },
        { name: "BROWSER_ROWS / BROWSER_COLS", type: "int (4 / 6)", desc: "Inner packed catalog grid size inside the 9x6 Hypixel chest." },
        { name: "BROWSER_START_ROW / BROWSER_START_COL", type: "int (1 / 2)", desc: "Top-left grid coordinate of the 4x6 catalog region." }
      ],
      methods: [
        { name: "hasSixRowChest / computeFallbackRows", sig: "protected static boolean hasSixRowChest(AbstractContainerMenu menu)", mods: "static", desc: "Helpers for constructors to inspect menu container slot count before calling super().", returns: "boolean" },
        { name: "isBrowserActive", sig: "protected boolean isBrowserActive(AbstractContainerMenu menu)", desc: "Determines whether tabs and the 4x6 packed browser layout are currently active.", returns: "boolean" },
        { name: "containerTick / extractRenderState", sig: "protected void containerTick()", mods: "override", desc: "Polls server slots once container contents stream in (syncFromServerSlots) to populate SideTabs and record items into ItemCatalog.", returns: "void" },
        { name: "onTabSelected", sig: "protected void onTabSelected(SideTab tab)", mods: "override", desc: "Toggles SearchPopup when the right search tab is clicked; otherwise clicks the matching left category slot via clickMatchingServerTabSlot().", returns: "void" },
        { name: "renderContentSlots / handleContentSlotClick", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Renders either the packed 4x6 browser grid + utilitySlots or fallback sub-menu rows.", returns: "ItemStack" }
      ]
    }
  ]
});
