/* SkyGUI Documentation — Widgets, Drawing, Routing, Config, Data & Mixins (25 classes) */
window.SKYGUI_DOCS.registerGroup({
  id: "widgets-draw",
  title: "Widgets & Drawing Helpers",
  pages: [
    {
      id: "GuiDrawer",
      kind: "api",
      title: "GuiDrawer",
      signature: "public final class mc.warden.client.gui.base.draw.GuiDrawer",
      source: "src/client/java/mc/warden/client/gui/base/draw/GuiDrawer.java",
      summary: "Stateless 2D rendering utility centralizing 9-sliced panel chrome, vanilla crafting/anvil/brewing textures, recessed & raised buttons, toggle switches, slot highlights, placeholder silhouettes, scaled typography, scrollbars, optional resource-pack sprites, and side tabs.",
      notes: [
        { warn: false, text: "All UI sprites and vanilla container textures are drawn in GUI pixel space using RenderPipelines.GUI_TEXTURED, ensuring vanilla Resource Pack overrides work seamlessly." }
      ],
      fields: [
        { name: "COLOR_SLOT_HOVER", type: "int (0x80FFFFFF)", desc: "Translucent white hover overlay drawn inside hovered interactive slots." },
        { name: "CONTAINER_TEXTURE / CRAFTING_TEXTURE / ANVIL_TEXTURE / BREWING_STAND_SPRITE", type: "Identifier", desc: "Vanilla container texture references (generic_54.png, crafting_table.png, anvil.png, brewing_stand.png)." },
        { name: "NODE_UNLOCKED_SPRITE .. NODE_HOVERED_SPRITE", type: "Identifier (skygui:node/*)", desc: "Optional custom advancement node sprites probed dynamically via hasGuiSprite()." }
      ],
      methods: [
        { name: "drawPanelBackground", sig: "public static void drawPanelBackground(GuiGraphicsExtractor graphics, int x, int y, int w, int h)", mods: "static", desc: "Blits a clean 9-sliced window frame of arbitrary size from vanilla generic_54.png without inner chest slot cells.", returns: "void" },
        { name: "drawPlayerInventoryBackground", sig: "public static void drawPlayerInventoryBackground(GuiGraphicsExtractor graphics, int panelX, int invTopY)", mods: "static", desc: "Blits the bottom 96px player inventory + hotbar region from generic_54.png aligned below custom upper content.", returns: "void" },
        { name: "drawCraftingTableTop / drawAnvilTop / drawBrewingTop", sig: "public static void drawBrewingTop(GuiGraphicsExtractor graphics, int panelX, int panelY)", mods: "static", desc: "Draws upper vanilla station chrome (3x3 crafting grid + result arrow, anvil + combine X, or brewing stand tube layout with fuel/blocker ports masked out via cover()).", returns: "void" },
        { name: "drawBrewingProgress", sig: "public static void drawBrewingProgress(GuiGraphicsExtractor graphics, int panelX, int panelY, int arrowHeight, int bubbleHeight)", mods: "static", desc: "Scissored animated downward brew arrow (0..28px) and upward bubbles (0..29px) matching vanilla Brewing Stand coordinates.", returns: "void" },
        { name: "drawRecipeBookButton", sig: "public static void drawRecipeBookButton(GuiGraphicsExtractor graphics, int x, int y, boolean hovered)", mods: "static", desc: "Draws the 20x18 vanilla recipe book button sprite (normal or highlighted).", returns: "void" },
        { name: "drawRecessedBox / drawRaisedButton", sig: "public static void drawRaisedButton(GuiGraphicsExtractor graphics, int x, int y, int w, int h, boolean hovered)", mods: "static", desc: "9-sliced recessed dark card containers (using demo_background) and beveled interactive button plates (using widget/button[_highlighted]).", returns: "void" },
        { name: "drawToggleSwitch", sig: "public static void drawToggleSwitch(GuiGraphicsExtractor graphics, int x, int y, int w, int h, boolean on, boolean locked, boolean hovered)", mods: "static", desc: "Renders a compact horizontal switch pill in locked (maroon), on (green), or off (gray) state with white hover border.", returns: "void" },
        { name: "drawSlotHighlightBack / drawSlotHighlightFront", sig: "public static void drawSlotHighlightBack(GuiGraphicsExtractor graphics, int itemX, int itemY)", mods: "static", desc: "Draws vanilla 24x24 container slot highlight back and front sprites around a 16x16 item.", returns: "void" },
        { name: "drawSlotPlaceholder / drawSlotPlaceholderItem", sig: "public static void drawSlotPlaceholder(GuiGraphicsExtractor graphics, Identifier sprite, int itemX, int itemY)", mods: "static", desc: "Draws vanilla empty armor/equipment silhouette sprites or dimmed placeholder items when a slot is empty.", returns: "void" },
        { name: "drawSlimScrollbar / drawHorizontalSlimScrollbar", sig: "public static void drawSlimScrollbar(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int scrollOffset, int maxScroll, int visibleCount, int totalCount)", mods: "static", desc: "Draws proportional thumb and track sprites (widget/scroller_background & widget/scroller) vertically or horizontally.", returns: "void" },
        { name: "drawScaledText / drawCenteredScaledText / drawScaledItem", sig: "public static void drawScaledText(GuiGraphicsExtractor graphics, Font font, String text, float x, float y, float scale, int color, boolean shadow)", mods: "static", desc: "Pushes graphics.pose(), translates/scales, renders text or ItemStack, and pops the matrix stack cleanly.", returns: "void" },
        { name: "hasGuiSprite / drawOptionalSprite", sig: "public static boolean drawOptionalSprite(GuiGraphicsExtractor graphics, Identifier spriteId, int x, int y, int w, int h)", mods: "static", desc: "Queries Minecraft's GUI sprite atlas before blitting an optional skygui:* resource-pack sprite.", returns: "boolean" },
        { name: "drawColoredNode", sig: "public static void drawColoredNode(GuiGraphicsExtractor graphics, int bx, int by, int size, int state, boolean hovered)", mods: "static", desc: "Draws state-tinted node badges (optional skygui:node/* sprite or beveled green/amber/red fill).", returns: "void" },
        { name: "drawSideTab", sig: "public static void drawSideTab(GuiGraphicsExtractor graphics, int x, int y, int w, int h, boolean leftSide, boolean selected, ItemStack icon)", mods: "static", desc: "Renders left creative-style tab sprites or right-hand utility button tabs centered with a 16x16 ItemStack.", returns: "void" }
      ]
    },

    {
      id: "SlotItemHelper",
      kind: "api",
      title: "SlotItemHelper",
      signature: "public final class mc.warden.client.gui.base.draw.SlotItemHelper",
      source: "src/client/java/mc/warden/client/gui/base/draw/SlotItemHelper.java",
      summary: "Pure helper class for vanilla slot placeholder sprites, glass pane filler classification, item path extraction, and Hypixel item lore parsing (percentages, Roman numerals, and pet level prefixes).",
      fields: [
        { name: "HELD_ITEM_PLACEHOLDER", type: "Identifier (container/slot/sword)", desc: "Empty-slot sword outline used on StatsEquipmentScreen." },
        { name: "ARMOR_PLACEHOLDERS", type: "Identifier[4]", desc: "Vanilla helmet, chestplate, leggings, and boots slot outlines." },
        { name: "EQUIPMENT_PLACEHOLDERS", type: "Identifier[4]", desc: "SkyGUI empty slot outlines mapped to Necklace (amethyst_shard), Cloak (cape_slot/bundle fallback), Belt (lead), and Gloves (shears)." }
      ],
      methods: [
        { name: "itemPath", sig: "public static String itemPath(ItemStack stack)", mods: "static", desc: "Returns the registry path (e.g. \"gray_stained_glass_pane\") for the ItemStack's item.", returns: "String" },
        { name: "isGlassPane", sig: "public static boolean isGlassPane(ItemStack stack)", mods: "static", desc: "True for Items.GLASS_PANE or any *_stained_glass_pane.", returns: "boolean" },
        { name: "isFillerPane", sig: "public static boolean isFillerPane(ItemStack stack)", mods: "static", desc: "True if isGlassPane(stack) AND hover name is blank (Hypixel background border panes, distinct from named UI buttons made of panes).", returns: "boolean" },
        { name: "parseLorePercent", sig: "public static float parseLorePercent(ItemStack stack)", mods: "static", desc: "Parses the first 0%..100% numeric completion value found in item lore, returning 0.0–1.0F or -1.0F if absent.", returns: "float" },
        { name: "hasLoreContaining", sig: "public static boolean hasLoreContaining(ItemStack stack, String... lowerNeedles)", mods: "static", desc: "Returns true if any lore line contains all specified lowercase substrings.", returns: "boolean" },
        { name: "extractLevel", sig: "public static int extractLevel(ItemStack stack)", mods: "static", desc: "Extracts trailing Arabic or Roman numeral levels (e.g. \"Combat XII\" -> 12) from hover names.", returns: "int" },
        { name: "parseRoman", sig: "public static int parseRoman(String token)", mods: "static", desc: "Parses standard uppercase Roman numerals (I..M).", returns: "int" },
        { name: "stripLevelPrefix", sig: "public static String stripLevelPrefix(String name)", mods: "static", desc: "Strips Hypixel pet/item \"[Lvl N] \" prefixes for stable caching and title matching.", returns: "String" }
      ]
    },

    {
      id: "SlimScrollbar",
      kind: "api",
      title: "SlimScrollbar",
      signature: "public final class mc.warden.client.gui.base.widgets.SlimScrollbar",
      source: "src/client/java/mc/warden/client/gui/base/widgets/SlimScrollbar.java",
      summary: "Reusable vertical or horizontal scrollbar state tracker wrapping offset clamping, track click jumping, thumb dragging, and proportional rendering via GuiDrawer.",
      parameters: [
        { name: "horizontal", type: "boolean", desc: "Pass false for vertical scrollbars (trees, card grids) or true for horizontal scrollbars (loadout cards)." }
      ],
      methods: [
        { name: "offset", sig: "public int offset()", desc: "Returns the current clamped integer scroll step.", returns: "int" },
        { name: "setOffset / clamp / scrollBy", sig: "public void scrollBy(int delta, int maxScroll)", desc: "Updates and clamps offset strictly within [0, Math.max(0, maxScroll)].", returns: "void" },
        { name: "handleMouseDown", sig: "public boolean handleMouseDown(double mx, double my, int x, int y, int w, int h, int maxScroll)", desc: "Starts drag state and jumps offset proportionally when clicking within the scrollbar bounds.", returns: "boolean" },
        { name: "handleMouseDrag / handleMouseUp", sig: "public boolean handleMouseDrag(double pointerPos, int trackOrigin, int trackLength, int maxScroll)", desc: "Updates offset continuously while dragging along trackOrigin..trackOrigin+trackLength.", returns: "boolean" },
        { name: "render", sig: "public void render(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int maxScroll, int visibleCount, int totalCount)", desc: "No-ops when maxScroll <= 0; otherwise delegates to GuiDrawer.drawSlimScrollbar or drawHorizontalSlimScrollbar.", returns: "void" }
      ]
    },

    {
      id: "SearchPopup",
      kind: "api",
      title: "SearchPopup",
      signature: "public final class mc.warden.client.gui.base.widgets.SearchPopup",
      source: "src/client/java/mc/warden/client/gui/base/widgets/SearchPopup.java",
      summary: "Floating autocomplete search popup docked alongside SearchableScreen and TabbedBrowserScreen instances. Displays live filtered items or deletable recent search queries.",
      parameters: [
        { name: "searchFn", type: "Function<String, List<Entry>>", desc: "Callback returning matching SearchPopup.Entry items for the current query string." },
        { name: "onSubmit", type: "Consumer<String>", desc: "Invoked when pressing Enter or clicking a search result row." },
        { name: "onRemoveRecent", type: "Consumer<String>", desc: "Invoked when clicking the 'x' remove icon next to a recent search row." },
        { name: "onStateChanged", type: "Runnable", desc: "Notifies the owning screen (e.g. updateLayoutForSearch) when the popup opens or closes." }
      ],
      fields: [
        { name: "Entry (record)", type: "(String name, ItemStack icon)", desc: "Result row pair holding display text and 16x16 icon." },
        { name: "DEFAULT_WIDTH / DEFAULT_HEIGHT / GAP", type: "int (132 / 148 / 2)", desc: "Standard floating panel size and separation from the parent GUI." }
      ],
      methods: [
        { name: "isOpen / setOpen / toggle", sig: "public void setOpen(Screen owner, boolean open)", desc: "Opens/closes the popup, refreshes results, manages EditBox focus on owner, and invokes onStateChanged.", returns: "void" },
        { name: "init / updateBounds / refreshResults", sig: "public EditBox init(Font font, int anchorX, int anchorY, int screenWidth, int screenHeight)", desc: "Creates/re-positions the embedded EditBox within screen margins.", returns: "EditBox" },
        { name: "render", sig: "public void render(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY)", desc: "Renders floating 9-sliced panel, EditBox, up to 6 visible rows with hover highlights, recent delete 'x' buttons, and scrollbar.", returns: "void" },
        { name: "mouseClicked / mouseReleased / mouseDragged / mouseScrolled / keyPressed", sig: "public boolean mouseClicked(Screen owner, MouseButtonEvent event, boolean doubleClick, Runnable clickSound)", desc: "Input handlers routing clicks to result rows, remove buttons, scrollbar, and keyboard Enter/Escape actions.", returns: "boolean" }
      ]
    },

    {
      id: "NumberInputScreen",
      kind: "api",
      title: "NumberInputScreen",
      signature: "public class mc.warden.client.gui.base.widgets.NumberInputScreen extends Screen",
      source: "src/client/java/mc/warden/client/gui/base/widgets/NumberInputScreen.java",
      inherits: ["Screen", "NumberInputScreen"],
      summary: "Compact modal input dialog replacing Hypixel's awkward vanilla sign UI for sign-based quantity/price prompts and search inputs. Supports live MathEvaluator arithmetic previews, K/M/B suffixes, clickable preset chips (1, 64, 160, 512, 1024), and quick clipboard paste chip.",
      parameters: [
        { name: "prompt", type: "String", desc: "Dialog title extracted from the Hypixel sign lines." },
        { name: "onSubmit", type: "Consumer<String>", desc: "Called once with the evaluated/final value when submitting." }
      ],
      methods: [
        { name: "textSearch", sig: "public static NumberInputScreen textSearch(String prompt, Consumer<String> onSubmit)", mods: "static", desc: "Constructs a compact 44px-tall text search modal without numeric preset buttons.", returns: "NumberInputScreen" },
        { name: "extractRenderState / mouseClicked / keyPressed / onClose", sig: "public void onClose()", mods: "override", desc: "Evaluates pending arithmetic on Enter/Done, forwards onSubmit once, and restores flow cleanly.", returns: "void" }
      ]
    },

    {
      id: "SideTab",
      kind: "api",
      title: "SideTab",
      signature: "public record mc.warden.client.gui.base.widgets.SideTab(String id, ItemStack icon, Component label, List<String> keywords)",
      source: "src/client/java/mc/warden/client/gui/base/widgets/SideTab.java",
      summary: "Immutable record representing a left or right external tab attached to ServerScreen chrome.",
      parameters: [
        { name: "id", type: "String", desc: "Stable identifier for tab selection comparisons." },
        { name: "icon", type: "ItemStack", desc: "16x16 icon rendered centered inside the tab sprite." },
        { name: "label", type: "Component", desc: "Tooltip text shown when hovering over the tab." },
        { name: "keywords", type: "List<String>", desc: "Case-insensitive substrings used by matches(title) and server slot matching." }
      ],
      methods: [
        { name: "matches", sig: "public boolean matches(String text)", desc: "Returns true if id or any keyword appears in the lowercased target text.", returns: "boolean" }
      ]
    },

    {
      id: "GridButton",
      kind: "api",
      title: "GridButton",
      signature: "public record mc.warden.client.gui.base.widgets.GridButton(int gridX, int gridY, ItemStack icon, Component label, Runnable onClick)",
      source: "src/client/java/mc/warden/client/gui/base/widgets/GridButton.java",
      summary: "Declarative slot-grid action button record allowing client-side shortcuts placed at (gridX, gridY) coordinates inside custom panels.",
      parameters: [
        { name: "gridX / gridY", type: "int", desc: "Zero-based 18px slot column and row coordinates." },
        { name: "icon", type: "ItemStack", desc: "Rendered icon ItemStack." },
        { name: "label", type: "Component", desc: "Tooltip label." },
        { name: "onClick", type: "Runnable", desc: "Client action executed on click." }
      ]
    }
  ]
});

window.SKYGUI_DOCS.registerGroup({
  id: "routing-config",
  title: "Routing, Entrypoints & Config",
  pages: [
    {
      id: "SkyGUI",
      kind: "api",
      title: "SkyGUI",
      signature: "public class mc.warden.SkyGUI implements ModInitializer",
      source: "src/main/java/mc/warden/SkyGUI.java",
      summary: "Main Fabric common entrypoint defining the canonical MOD_ID (\"skygui\"), SLF4J LOGGER, and namespace Identifier factory.",
      fields: [
        { name: "MOD_ID", type: "String (\"skygui\")", desc: "Canonical mod ID and resource namespace." },
        { name: "LOGGER", type: "Logger", desc: "SLF4J logger shared across client and data modules." }
      ],
      methods: [
        { name: "onInitialize", sig: "public void onInitialize()", mods: "override", desc: "Fabric common entrypoint (no common gameplay registrations needed; client visuals boot in SkyGUIClient).", returns: "void" },
        { name: "id", sig: "public static Identifier id(String path)", mods: "static", desc: "Creates Identifier.fromNamespaceAndPath(MOD_ID, path) for custom SkyGUI sprites and data resources.", returns: "Identifier" }
      ]
    },

    {
      id: "SkyGUIClient",
      kind: "api",
      title: "SkyGUIClient",
      signature: "public class mc.warden.client.SkyGUIClient implements ClientModInitializer",
      source: "src/client/java/mc/warden/client/SkyGUIClient.java",
      summary: "Client entrypoint responsible for loading SkyGuiConfig, initializing ProfileCache and SignSearchBridge, registering every ScreenRouter route and menu fallback, registering the /skygui client command, and syncing API catalogs.",
      methods: [
        {
          name: "onInitializeClient",
          sig: "public void onInitializeClient()",
          mods: "override",
          desc: "Loads config, attaches listeners, registers all title routes (ordered most-specific before general/SimpleMenuScreen), binds Offer Pets and universal/NPC/recipe menu fallbacks, registers /skygui command opening SkyGuiConfigScreen, and calls BazaarCatalog/AuctionCatalog.ensureSynced() on player ticks.",
          returns: "void"
        }
      ]
    },

    {
      id: "SkyGUIHubDataGenerator",
      kind: "api",
      title: "SkyGUIHubDataGenerator",
      signature: "public class mc.warden.client.SkyGUIHubDataGenerator implements DataGeneratorEntrypoint",
      source: "src/client/java/mc/warden/client/SkyGUIHubDataGenerator.java",
      summary: "Fabric Loom data generator entrypoint scaffold registered in fabric.mod.json.",
      methods: [
        { name: "onInitializeDataGenerator", sig: "public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator)", mods: "override", desc: "Empty Fabric datagen hook reserved for future generated assets.", returns: "void" }
      ]
    },

    {
      id: "ScreenRouter",
      kind: "api",
      title: "ScreenRouter",
      signature: "public final class mc.warden.client.gui.ScreenRouter",
      source: "src/client/java/mc/warden/client/gui/ScreenRouter.java",
      summary: "Central Fabric ScreenEvents interceptor that transparently swaps vanilla ContainerScreen chest GUIs into SkyGUI styled screens (both title-matched routes and async slot-detected menu fallbacks) while preserving sticky drill-down flows and sign search.",
      notes: [
        { warn: true, text: "isExcludedTitle() explicitly skips Chocolate Factory screens (lowerTitle.contains(\"chocolate\")) to preserve full vanilla/mod compatibility." },
        { warn: false, text: "Routes are checked FIRST on BEFORE_INIT; if a menu opens with delayed slot synchronization (like RecipeViewScreen or NpcShopScreen), END_CLIENT_TICK and AFTER_INIT re-run registered MENU_FALLBACKS once slots populate." }
      ],
      fields: [
        { name: "ScreenFactory (@FunctionalInterface)", type: "(AbstractContainerMenu menu, Inventory inv, Component title) -> Screen", desc: "Factory signature shared by every SkyGUI screen constructor." },
        { name: "ROUTES / MENU_FALLBACKS", type: "List<Route> / List<MenuFallback>", desc: "Ordered routing tables populated during SkyGUIClient.onInitializeClient()." }
      ],
      methods: [
        { name: "register", sig: "public static void register(Predicate<String> lowerTitleMatcher, ScreenFactory factory, boolean stickyFlow, BooleanSupplier enabled)", mods: "static", desc: "Registers a title-based route (plus 2-arg and 3-arg convenience overloads). When stickyFlow is true, unnamed child sub-menus inherit this factory until the player exits the GUI tree.", returns: "void" },
        { name: "registerMenuFallback / registerNpcShopFallback", sig: "public static void registerMenuFallback(Predicate<AbstractContainerMenu> menuDetector, ScreenFactory factory, BooleanSupplier enabled)", mods: "static", desc: "Registers a slot-inspecting fallback detector run only when no explicit title route matched.", returns: "void" },
        { name: "isInFlow", sig: "public static boolean isInFlow()", mods: "static", desc: "True when the player is currently navigating inside a sticky SkyGUI flow.", returns: "boolean" },
        { name: "init", sig: "public static void init()", mods: "static", desc: "Binds ClientTickEvents.END_CLIENT_TICK, ScreenEvents.AFTER_INIT, and ScreenEvents.BEFORE_INIT listeners.", returns: "void" }
      ]
    },

    {
      id: "SignSearchBridge",
      kind: "api",
      title: "SignSearchBridge",
      signature: "public final class mc.warden.client.gui.SignSearchBridge",
      source: "src/client/java/mc/warden/client/gui/SignSearchBridge.java",
      summary: "Intercepts Minecraft's vanilla AbstractSignEditScreen in two modes: (1) invisible queued auto-submission when a SearchPopup triggers a Hypixel sign search, and (2) replacing manual amount/price/search signs inside SkyGUI flows with NumberInputScreen.",
      notes: [
        { warn: false, text: "Cooperates with AbstractSignEditScreenMixin via suppressNextRemoved / consumeSuppressRemoved() so closing the suppressed vanilla sign does not transmit a duplicate empty ServerboundSignUpdatePacket." }
      ],
      methods: [
        { name: "register", sig: "public static void register()", mods: "static", desc: "Registers ScreenEvents.AFTER_INIT to intercept AbstractSignEditScreen openings.", returns: "void" },
        { name: "queueSearch / hasPendingSearch / clearAwaitingResult", sig: "public static void queueSearch(String query)", mods: "static", desc: "Queues a pending string query submitted automatically when Hypixel opens the sign edit packet.", returns: "void" },
        { name: "consumeSuppressRemoved", sig: "public static boolean consumeSuppressRemoved()", mods: "static", desc: "Consumed once by AbstractSignEditScreenMixin during removed() to block duplicate packet transmission.", returns: "boolean" },
        { name: "tick", sig: "public static void tick()", mods: "static", desc: "Ticks down awaitingResultTicks safety counter.", returns: "void" }
      ]
    },

    {
      id: "SkyGuiConfig",
      kind: "api",
      title: "SkyGuiConfig",
      signature: "public final class mc.warden.client.config.SkyGuiConfig",
      source: "src/client/java/mc/warden/client/config/SkyGuiConfig.java",
      summary: "JSON-backed configuration manager storing per-screen GuiStyle preferences across 7 Category tabs and 31 ScreenOption toggles in config/skygui.json, accessible in-game via /skygui.",
      fields: [
        { name: "MOD_NAME / MOD_VERSION", type: "String (\"SkyGUI\" / Fabric metadata)", desc: "Mod name and dynamically resolved version string from FabricLoader." },
        { name: "GuiStyle (enum)", type: "STYLED | VANILLA", desc: "Render style state for each screen or overlay toggle." },
        { name: "Category (enum, 7 tabs)", type: "GENERAL | PROFILE_GEAR | PROGRESSION | MINING | FORAGING | ECONOMY_SHOPS | STATIONS_UTILITIES", desc: "Sidebar categories shown in SkyGuiConfigScreen and top-level keys in skygui.json." },
        { name: "ScreenOption (enum, 31 options)", type: "SKYBLOCK_MENU .. CALENDAR", desc: "Individual feature toggle entries (each storing key, Category, section header, label, and description)." }
      ],
      methods: [
        { name: "getStyle / isStyled / setStyle", sig: "public static boolean isStyled(ScreenOption option)", mods: "static", desc: "Reads or updates a single ScreenOption (defaulting to GuiStyle.STYLED) and persists to disk on change.", returns: "boolean" },
        { name: "isCategoryAllStyled / setCategoryStyle", sig: "public static void setCategoryStyle(Category category, GuiStyle style)", mods: "static", desc: "Reads or batch-toggles every ScreenOption inside a Category.", returns: "void" },
        { name: "getOptionsForCategory / getSectionsForCategory", sig: "public static List<ScreenOption> getOptionsForCategory(Category category)", mods: "static", desc: "Returns ordered options and distinct section headings for UI rendering.", returns: "List<ScreenOption>" },
        { name: "load / save", sig: "public static void load()", mods: "static", desc: "Reads/writes categorized JSON config with backwards-compatible fallback for legacy flat \"screens\" JSON objects.", returns: "void" }
      ]
    },

    {
      id: "SkyGuiConfigScreen",
      kind: "api",
      title: "SkyGuiConfigScreen",
      signature: "public class mc.warden.client.config.SkyGuiConfigScreen extends Screen",
      source: "src/client/java/mc/warden/client/config/SkyGuiConfigScreen.java",
      inherits: ["Screen", "SkyGuiConfigScreen"],
      summary: "Two-column /skygui configuration screen with dark translucent sidebar categories, instant cross-category search bar, collapsible section groups, individual STYLED/VANILLA toggle badges, and per-category All Styled / All Vanilla bulk controls.",
      parameters: [
        { name: "parent", type: "Screen", desc: "Optional parent screen returned to onDone/Esc (null when opened from /skygui)." }
      ],
      methods: [
        { name: "init / extractRenderState / mouseClicked / mouseDragged / mouseReleased / mouseScrolled / keyPressed / onClose", sig: "public SkyGuiConfigScreen(Screen parent)", desc: "Manages search box, category tab switching, section collapsing, SlimScrollbar dragging, and Done navigation.", returns: "void" }
      ]
    },

    {
      id: "ConfigEntry",
      kind: "api",
      title: "ConfigEntry",
      signature: "abstract class mc.warden.client.config.ConfigEntry",
      source: "src/client/java/mc/warden/client/config/ConfigEntry.java",
      summary: "Package-private UI list item abstraction for SkyGuiConfigScreen, defining collapsible Section headers and clickable Option rows.",
      fields: [
        { name: "ConfigEntry.Section", type: "static final class", desc: "Collapsible section bar (20px height) with expand/collapse arrow." },
        { name: "ConfigEntry.Option", type: "static final class", desc: "26px row rendering option label, muted description, and 64x16 Styled/Vanilla pill toggle." }
      ],
      methods: [
        { name: "buildList", sig: "static List<ConfigEntry> buildList(Category selected, String query, Set<String> collapsedSections)", mods: "static", desc: "Builds filtered/grouped ConfigEntry items across all categories when searching, or sections within the active Category otherwise.", returns: "List<ConfigEntry>" },
        { name: "totalHeight / drawBox / isInside", sig: "static int totalHeight(List<ConfigEntry> entries)", mods: "static", desc: "Scroll extent calculation and shared geometry helpers.", returns: "int" }
      ]
    }
  ]
});

window.SKYGUI_DOCS.registerGroup({
  id: "data-apis",
  title: "Data, Caching & Storage",
  pages: [
    {
      id: "ProfileCache",
      kind: "api",
      title: "ProfileCache",
      signature: "public final class mc.warden.client.data.ProfileCache",
      source: "src/client/java/mc/warden/client/data/ProfileCache.java",
      summary: "Disk-persisted cache (config/skygui-profile-cache.json) tracking equipped SkyBlock Equipment (Necklace, Cloak, Belt, Gloves), known pets, and the currently summoned pet via non-intrusive passive listeners — never opening or syncing background menus during gameplay.",
      notes: [
        { warn: false, text: "Updates passively from chat messages (\"You summoned your ...!\", \"Autopet equipped your ...!\", \"You despawned your ...\"), opened Pets screens, Your Equipment/Stats & Equipment, Armor Sets / Equipment Sets, and Loadout switches." }
      ],
      methods: [
        { name: "registerListeners", sig: "public static void registerListeners()", mods: "static", desc: "Registers ClientReceiveMessageEvents.GAME and ScreenEvents.AFTER_INIT passive pet capture listeners.", returns: "void" },
        { name: "setEquipment / getEquipment", sig: "public static void setEquipment(int index, ItemStack stack)", mods: "static", desc: "Stores or reads Equipment slot 0..3 (0=Necklace, 1=Cloak, 2=Belt, 3=Gloves).", returns: "ItemStack" },
        { name: "setActivePet / getActivePet", sig: "public static void setActivePet(ItemStack stack)", mods: "static", desc: "Stores or reads the active summoned pet ItemStack and remembers it in KNOWN_PETS by stripped pet name.", returns: "ItemStack" }
      ]
    },

    {
      id: "LoadoutStorage",
      kind: "api",
      title: "LoadoutStorage",
      signature: "public final class mc.warden.client.data.LoadoutStorage",
      source: "src/client/java/mc/warden/client/data/LoadoutStorage.java",
      summary: "Stores 13-slot visual loadout snapshots per sanitized loadout name under config/skygui/loadouts/ (v3 JSON codec format) so LoadoutsScreen can display rich preview thumbnails even when the server doesn't send full previews in the overview list.",
      fields: [
        { name: "SLOT_COUNT", type: "int (13)", desc: "4 Armor + 4 Equipment + 1 Pet + 4 HotM/HotF/Power/Tuning preview slots." },
        { name: "LoadoutSnapshot (record)", type: "(String key, String name, ItemStack[] items)", desc: "In-memory and disk snapshot of a saved player loadout." }
      ],
      methods: [
        { name: "sanitizeKey / cleanDisplayName", sig: "public static String sanitizeKey(String rawName)", mods: "static", desc: "Normalizes loadout titles (stripping \"Loadout:\" prefix and \"(Equipped)\"/\"(Selected)\" tags) into safe filenames.", returns: "String" },
        { name: "getByKey / syncIfChanged", sig: "public static void syncIfChanged(String key, String rawName, ItemStack[] liveItems)", mods: "static", desc: "Compares a 13-slot ItemStack snapshot against disk cache and persists updated ItemStack JSON asynchronously/lazily when changed.", returns: "void" }
      ]
    },

    {
      id: "ItemCatalog",
      kind: "api",
      title: "ItemCatalog",
      signature: "public final class mc.warden.client.data.ItemCatalog",
      source: "src/client/java/mc/warden/client/data/ItemCatalog.java",
      summary: "Reusable persistent autocomplete index backing BazaarCatalog and AuctionCatalog. Combines seeded Hypixel API items, live encoded ItemStacks observed in-game, and LRU recent searches up to 20 entries.",
      parameters: [
        { name: "catalogFileName", type: "String", desc: "JSON filename under config/skygui/ storing known items." },
        { name: "recentFileName", type: "String", desc: "JSON filename under config/skygui/ storing recent search strings." }
      ],
      methods: [
        { name: "seed / mergeAll / record", sig: "public void record(ItemStack stack)", desc: "Records live in-game ItemStacks (stripping auction count prefixes cleanly) or bulk-merges Hypixel API items.", returns: "void" },
        { name: "addRecentSearch / removeRecentSearch / getRecentSearches", sig: "public void addRecentSearch(String query)", desc: "Maintains up to MAX_RECENT_SEARCHES = 20 persisted search queries.", returns: "void" },
        { name: "search", sig: "public List<SearchPopup.Entry> search(String query)", desc: "Returns prefix matches followed by substring matches, or recent searches when query is empty.", returns: "List<SearchPopup.Entry>" }
      ]
    },

    {
      id: "ItemJsonCodec",
      kind: "api",
      title: "ItemJsonCodec",
      signature: "public final class mc.warden.client.data.ItemJsonCodec",
      source: "src/client/java/mc/warden/client/data/ItemJsonCodec.java",
      summary: "Thin wrapper around Minecraft's ItemStack.CODEC using the active ClientLevel RegistryAccess so full NBT/DataComponents (custom skull textures, glint, lore, dyed armor colors) serialize cleanly to/from Gson JsonElements.",
      methods: [
        { name: "isRegistryReady", sig: "public static boolean isRegistryReady()", mods: "static", desc: "Returns true when Minecraft.getInstance().level != null so Codec serialization has registry context.", returns: "boolean" },
        { name: "encode / decode", sig: "public static JsonElement encode(ItemStack stack)", mods: "static", desc: "Serializes/deserializes a single ItemStack using ItemStack.CODEC and RegistryOps.", returns: "JsonElement" },
        { name: "encodeArray / decodeArray", sig: "public static JsonArray encodeArray(ItemStack[] items)", mods: "static", desc: "Serializes/deserializes fixed-length ItemStack arrays (used by LoadoutStorage and ProfileCache).", returns: "JsonArray" }
      ]
    },

    {
      id: "SkyblockApiClient",
      kind: "api",
      title: "SkyblockApiClient",
      signature: "public final class mc.warden.client.data.SkyblockApiClient",
      source: "src/client/java/mc/warden/client/data/SkyblockApiClient.java",
      summary: "Asynchronous java.net.http.HttpClient client fetching official Hypixel v2 SkyBlock item and Bazaar endpoints, mapping legacy pre-1.13 Bukkit materials (e.g. SKULL_ITEM, EXP_BOTTLE) to modern Minecraft Items.",
      fields: [
        { name: "ITEMS_ENDPOINT", type: "String", desc: "https://api.hypixel.net/v2/resources/skyblock/items" },
        { name: "BAZAAR_ENDPOINT", type: "String", desc: "https://api.hypixel.net/v2/skyblock/bazaar" },
        { name: "SkyblockItem (record)", type: "(String id, String name, Item icon, String category)", desc: "Parsed item metadata record." }
      ],
      methods: [
        { name: "fetchItems", sig: "public static CompletableFuture<Map<String, SkyblockItem>> fetchItems()", mods: "static", desc: "Fetches and caches SkyBlock items once per client session.", returns: "CompletableFuture<Map<String, SkyblockItem>>" },
        { name: "fetchJsonAsync / formatId", sig: "public static CompletableFuture<JsonObject> fetchJsonAsync(String url)", mods: "static", desc: "Async JSON fetcher and SkyBlock ID title-case formatter.", returns: "CompletableFuture<JsonObject>" }
      ]
    },

    {
      id: "MathEvaluator",
      kind: "api",
      title: "MathEvaluator",
      signature: "public final class mc.warden.client.data.MathEvaluator",
      source: "src/client/java/mc/warden/client/data/MathEvaluator.java",
      summary: "Recursive-descent arithmetic expression evaluator for NumberInputScreen supporting +, -, *, /, parentheses, unary signs, decimal numbers, and Hypixel suffixes (k = 1e3, m = 1e6, b = 1e9).",
      methods: [
        { name: "evaluate", sig: "public static String evaluate(String raw)", mods: "static", desc: "Evaluates raw arithmetic expressions up to 4 decimal places (stripped trailing zeros), or returns null if invalid.", returns: "String" },
        { name: "hasOperator", sig: "public static boolean hasOperator(String raw)", mods: "static", desc: "Detects whether input contains arithmetic operators/parentheses to show live preview badges.", returns: "boolean" }
      ]
    }
  ]
});

window.SKYGUI_DOCS.registerGroup({
  id: "mixins",
  title: "Mixins",
  pages: [
    {
      id: "ContainerScreenMixin",
      kind: "api",
      title: "ContainerScreenMixin",
      signature: "@Mixin(ContainerScreen.class) public abstract class mc.warden.client.mixin.ContainerScreenMixin",
      source: "src/client/java/mc/warden/client/mixin/ContainerScreenMixin.java",
      summary: "Redirects vanilla ContainerScreen.extractBackground's chest texture blit() call so SkyGUI BaseScreen and ChestGridScreen subclasses suppress the default 9x6 vanilla container texture cleanly.",
      methods: [
        {
          name: "skygui$skipVanillaChestBackground",
          sig: "@Redirect(method = \"extractBackground\", at = @At(value = \"INVOKE\", target = \"...GuiGraphicsExtractor;blit(...)\"))",
          mods: "hook",
          desc: "Returns early when (Object) this instanceof BaseScreen || instanceof ChestGridScreen; delegates normally for unstyled/vanilla screens.",
          returns: "void"
        }
      ]
    },

    {
      id: "InventoryScreenMixin",
      kind: "api",
      title: "InventoryScreenMixin",
      signature: "@Mixin(InventoryScreen.class) public abstract class mc.warden.client.mixin.InventoryScreenMixin extends AbstractContainerScreen<InventoryMenu>",
      source: "src/client/java/mc/warden/client/mixin/InventoryScreenMixin.java",
      summary: "Tail-injects into vanilla player InventoryScreen.extractRenderState to draw the cached Equipment (Necklace/Cloak/Belt/Gloves) slots and Active Pet button via InventoryOverlayHelper.",
      methods: [
        {
          name: "skygui$renderEquipmentAndPet",
          sig: "@Inject(method = \"extractRenderState\", at = @At(\"TAIL\"))",
          mods: "hook",
          desc: "Calls InventoryOverlayHelper.render(graphics, this.font, this.leftPos, this.topPos, mouseX, mouseY).",
          returns: "void"
        }
      ]
    },

    {
      id: "AbstractRecipeBookScreenMixin",
      kind: "api",
      title: "AbstractRecipeBookScreenMixin",
      signature: "@Mixin(AbstractRecipeBookScreen.class) public abstract class mc.warden.client.mixin.AbstractRecipeBookScreenMixin<T extends RecipeBookMenu>",
      source: "src/client/java/mc/warden/client/mixin/AbstractRecipeBookScreenMixin.java",
      summary: "Head-injects into AbstractRecipeBookScreen.mouseClicked to let InventoryOverlayHelper intercept clicks on Equipment/Pet overlay buttons inside the player inventory without sending accidental drop/click packets.",
      methods: [
        {
          name: "skygui$handleInventoryOverlayClick",
          sig: "@Inject(method = \"mouseClicked\", at = @At(\"HEAD\"), cancellable = true)",
          mods: "hook",
          desc: "Checks (Object) this instanceof InventoryScreen && InventoryOverlayHelper.mouseClicked(...) and returns true early if handled.",
          returns: "void"
        }
      ]
    },

    {
      id: "AbstractSignEditScreenMixin",
      kind: "api",
      title: "AbstractSignEditScreenMixin",
      signature: "@Mixin(AbstractSignEditScreen.class) public class mc.warden.client.mixin.AbstractSignEditScreenMixin",
      source: "src/client/java/mc/warden/client/mixin/AbstractSignEditScreenMixin.java",
      summary: "Head-injects into AbstractSignEditScreen.removed() so SignSearchBridge can cancel vanilla's automatic finish-sign packet when swapping a vanilla sign screen to NumberInputScreen or submitting an automated SearchPopup query.",
      methods: [
        {
          name: "skygui$suppressRemovedPacket",
          sig: "@Inject(method = \"removed\", at = @At(\"HEAD\"), cancellable = true)",
          mods: "hook",
          desc: "Cancels super.removed() whenever SignSearchBridge.consumeSuppressRemoved() returns true.",
          returns: "void"
        }
      ]
    }
  ]
});
