/* SkyGUI V2 Documentation — Per-Class Architecture & Renderable Mermaid Diagrams (All 70 API Pages) */
(function () {
	const archMap = {
		SkyGUI: {
			overview: "Root Fabric ModInitializer providing the canonical mod ID namespace and shared logger used across client setup, resource sprites, and catalog persistence.",
			collaborators: ["SkyGUIClient", "ScreenRegistry", "GuiDrawer", "BazaarCatalog"],
			mermaid:
`flowchart LR
    ModInit["Fabric ModInitializer"] --> SkyGUI["SkyGUI (MOD_ID = skygui)"]
    SkyGUI -->|"id(path)"| Sprites["GuiDrawer / SlotItemHelper"]
    SkyGUI -->|"LOGGER"| Data["BazaarCatalog / AuctionCatalog"]
    SkyGUI -->|"LOGGER"| Router["ScreenRegistry / SkyblockApiClient"]`
		},
		SkyGUIClient: {
			overview: "Client entrypoint that loads persisted config/caches, wires listeners, registers all declarative and custom screens into ScreenRegistry, exposes /skygui commands, and triggers API catalog syncing.",
			collaborators: ["SkyGuiConfig", "ScreenRegistry", "ScreenDefinitions", "UpdateChecker", "BazaarCatalog", "AuctionCatalog"],
			mermaid:
`flowchart TB
    Init["SkyGUIClient.onInitializeClient()"] --> Load["SkyGuiConfig.load() & ProfileCache.registerListeners()"]
    Init --> Bg["UpdateChecker & SignSearchBridge & Dumpers"]
    Init --> Routes["ScreenRegistry + ScreenDefinitions.registerAll()"]
    Init --> Cmds["Command /skygui (config, dump, gallery, debug)"]
    Init --> Tick["END_CLIENT_TICK -> BazaarCatalog & AuctionCatalog ensureSynced()"]`
		},
		SkyGUIHubDataGenerator: {
			overview: "Fabric Loom DataGeneratorEntrypoint hook registered in fabric.mod.json for future client asset/recipe/tag generation.",
			collaborators: ["SkyGUI"],
			mermaid:
`flowchart LR
    FabricDatagen["Fabric DataGenerator"] --> Hook["SkyGUIHubDataGenerator.onInitializeDataGenerator()"]`
		},
		ConfigEntry: {
			overview: "Polymorphic row descriptor translating SkyGuiConfig categories, collapsible sections, and search queries into interactive toggle rows for SkyGuiConfigScreen.",
			collaborators: ["SkyGuiConfig", "SkyGuiConfigScreen"],
			mermaid:
`classDiagram
    class ConfigEntry {
        <<abstract>>
        +buildList(selected, query, collapsed)
        +totalHeight(entries)
        +render(graphics, font, x, y, w)
        +onClick(collapsed)
    }
    ConfigEntry <|-- Section
    ConfigEntry <|-- Option
    ConfigEntry ..> SkyGuiConfig : "reads/toggles ScreenOption"`
		},
		SkyGuiConfig: {
			overview: "JSON-backed configuration store holding per-screen STYLED/VANILLA styles, categorized sections, Inventory/Tooltip toggles, and runtime /skygui debug state.",
			collaborators: ["SkyGuiConfigScreen", "ConfigEntry", "ScreenDefinitions", "SkyGuiDebugOverlay"],
			mermaid:
`flowchart TB
    Disk["config/skygui/config.json"] <-->|"load() / save()"| Cfg["SkyGuiConfig"]
    Cfg -->|"isStyled(ScreenOption)"| Routes["ScreenDefinitions Route Guards"]
    Cfg -->|"isDebugMode()"| Debug["SkyGuiDebugOverlay [D] Button"]
    Cfg <-->|"getStyle / setStyle"| UI["SkyGuiConfigScreen"]`
		},
		SkyGuiConfigScreen: {
			overview: "Custom dark-themed Minecraft configuration screen featuring category tabs, live search filtering, collapsible ConfigEntry sections, and vertical SlimScrollbar scrolling.",
			collaborators: ["SkyGuiConfig", "ConfigEntry", "SlimScrollbar"],
			mermaid:
`flowchart LR
    Open["/skygui command"] --> Screen["SkyGuiConfigScreen"]
    Screen -->|"Category Tab + Search Query"| Build["ConfigEntry.buildList()"]
    Build --> Rows["Section & Option Rows"]
    Screen --> Scroll["SlimScrollbar"]
    Rows -->|"Click Option"| Save["SkyGuiConfig.setStyle() -> Disk"]`
		},
		CatalogDatabase: {
			overview: "Loads SkyGUI's bundled local catalog JSON databases (generated from official Hypixel SkyBlock APIs by scripts/update_catalog_db.py) and converts records into textured ItemStacks.",
			collaborators: ["BazaarCatalog", "AuctionCatalog", "SkyblockApiClient", "ItemCatalog"],
			mermaid:
`flowchart LR
    Script["scripts/update_catalog_db.py"] --> Res["assets/skygui/catalogs/*.json"]
    Res -->|"loadResource()"| DB["CatalogDatabase"]
    DB -->|"materializeStacks()"| Stack["SkyblockItem.toItemStack()"]
    Stack --> Cat["BazaarCatalog & AuctionCatalog"]`
		},
		BazaarCatalog: {
			overview: "Local database-backed and disk-cached autocomplete catalog for BrowserScreen Bazaar views, loading bundled official product data with zero startup network requests.",
			collaborators: ["CatalogDatabase", "ItemCatalog", "BrowserScreen", "SearchPopup"],
			mermaid:
`flowchart LR
    Res["bazaar_catalog.json"] -->|"CatalogDatabase.loadResource()"| BZ["BazaarCatalog.ensureSynced()"]
    BZ -->|"applyBundledDatabase(dbVersion)"| Cat["ItemCatalog (Purges Old Non-Lore)"]
    Cat --> Search["BrowserScreen SearchPopup"]`
		},
		AuctionCatalog: {
			overview: "Local database-backed and disk-cached Auction House catalog loading bundled official Hypixel items with custom skulls, glint, CUSTOM_DATA, ITEM_MODEL, and dyed armor colors.",
			collaborators: ["CatalogDatabase", "ItemCatalog", "BrowserScreen", "SearchPopup"],
			mermaid:
`flowchart LR
    Res["auction_catalog.json"] -->|"CatalogDatabase.loadResource()"| AH["AuctionCatalog.ensureSynced()"]
    AH -->|"applyBundledDatabase(dbVersion)"| Cat["ItemCatalog"]
    InGame["BrowserScreen Viewed Lots"] -->|"record()"| Cat
    Cat --> Popup["BrowserScreen SearchPopup"]`
		},
		ItemCatalog: {
			overview: "Thread-safe persistent item & recent-search repository merging API catalogs and in-game menu snapshots while preserving rich in-game LORE items over synthetic API icons.",
			collaborators: ["ItemJsonCodec", "BazaarCatalog", "AuctionCatalog", "BrowserScreen", "SearchPopup"],
			mermaid:
`flowchart TB
    Disk["catalog-cache.json & recent-searches.json"] <-->|"ItemJsonCodec"| Cat["ItemCatalog"]
    API["mergeStacks()"] -->|"shouldUpgradeEntry() (never overwrites LORE)"| Cat
    Hover["In-Game record(stack)"] -->|"Always updates with LORE"| Cat
    Cat -->|"notifyUpdated()"| UI["BrowserScreen -> SearchPopup.refreshResults()"]`
		},
		ItemJsonCodec: {
			overview: "Stateless bridge serializing and deserializing full ItemStacks (custom names, lore, skulls, CUSTOM_DATA, ITEM_MODEL) through Minecraft's ItemStack.CODEC using the active level RegistryAccess.",
			collaborators: ["ItemCatalog", "LoadoutStorage", "ProfileCache"],
			mermaid:
`flowchart LR
    Stack["ItemStack + DataComponents"] <-->|"encode() / decode()"| Codec["ItemJsonCodec (ItemStack.CODEC)"]
    MC["Minecraft.level.registryAccess()"] --> Codec
    Codec <--> Json["JSON Disk Files (Catalogs, Loadouts, ProfileCache)"]`
		},
		SkyblockApiClient: {
			overview: "Async gzip-enabled Hypixel v2 HTTP client parsing /v2/resources/skyblock/items, resolving legacy 1.8 material IDs & damage values, decoding skull textures, and attaching CUSTOM_DATA + ITEM_MODEL components.",
			collaborators: ["BazaarCatalog", "AuctionCatalog", "DataComponents"],
			mermaid:
`flowchart LR
    HTTP["Gzip HttpClient (45s timeout)"] -->|"GET /items & /bazaar"| Parse["SkyblockItem Record"]
    Parse -->|"LEGACY_MATERIAL_MAP + Damage"| Mat["Modern Item"]
    Parse -->|"skin JSON"| Prof["DataComponents.PROFILE"]
    Parse -->|"id"| Cust["DataComponents.CUSTOM_DATA"]
    Parse -->|"item_model (mc / loaded pack)"| Model["DataComponents.ITEM_MODEL"]`
		},
		LoadoutStorage: {
			overview: "Persistent 13-slot loadout snapshot repository keyed cleanly per player, page, server slot, and normalized loadout name.",
			collaborators: ["LoadoutsScreen", "LoadoutEditScreen", "ItemJsonCodec", "ProfileCache"],
			mermaid:
`flowchart LR
    LS["LoadoutsScreen"] -->|"syncIfChanged(key, 13 items)"| Store["LoadoutStorage"]
    Store <-->|"ItemJsonCodec"| Disk["config/skygui/loadouts.json"]
    Store -->|"getByKey()"| Cards["Loadout Preview Cards"]`
		},
		ProfileCache: {
			overview: "Disk-backed local Equipment and Active Pet cache synchronized passively from StatsEquipmentScreen, ArmorSetsScreen, and LoadoutsScreen for rendering in InventoryOverlayHelper.",
			collaborators: ["InventoryOverlayHelper", "StatsEquipmentScreen", "ArmorSetsScreen", "LoadoutsScreen", "ItemJsonCodec"],
			mermaid:
`flowchart LR
    Stats["StatsEquipmentScreen"] -->|"setEquipment / setActivePet"| Cache["ProfileCache"]
    EqSets["ArmorSetsScreen"] -->|"setEquipment"| Cache
    Load["LoadoutsScreen"] -->|"setEquipment / setActivePet"| Cache
    Cache <-->|"ItemJsonCodec"| File["config/skygui/profile_cache.json"]
    Cache --> Overlay["InventoryOverlayHelper"]`
		},
		MenuTextParsers: {
			overview: "Pure-Java parser utilities for Roman numerals, lore levels, percentage fractions, timer tokens, durations, and compact coin values — tested independently via JUnit.",
			collaborators: ["SlotItemHelper", "ForgeScreen", "BrewingStandScreen", "BankScreen"],
			mermaid:
`flowchart TB
    Raw["Raw Lore & Display Names"] --> Parsers["MenuTextParsers (Pure Java)"]
    Parsers -->|"extractLevel / parseRoman"| Prog["SkillDetailScreen / LevelingScreen / PerkTreeScreen"]
    Parsers -->|"parsePercent"| Cards["CardScreen / ForgeScreen"]
    Parsers -->|"parseDurationSeconds / findTimerToken"| Timers["ForgeScreen / BrewingStandScreen"]
    Parsers -->|"parseShortNumber / stripLevelPrefix"| Utils["NumberInputScreen / SearchGridScreen"]`
		},
		MathEvaluator: {
			overview: "Pure-Java arithmetic expression parser supporting +, -, *, /, parentheses, and Hypixel suffixes (k, m, b, t, %%) inside NumberInputScreen.",
			collaborators: ["NumberInputScreen"],
			mermaid:
`flowchart LR
    Expr["Input: 1.5m * 2 + 50k"] --> Tok["MathEvaluator Recursive Descent Parser"]
    Tok -->|"double result"| InputScreen["NumberInputScreen Live Preview & Submit"]`
		},
		UpdateChecker: {
			overview: "Asynchronous GitHub Releases version checker comparing semantic versions on first Hypixel server join and printing clickable update links into chat.",
			collaborators: ["SkyGUIClient"],
			mermaid:
`flowchart LR
    Join["Player Joins Server"] -->|"Once per session"| Check["UpdateChecker -> GitHub Releases API"]
    Check -->|"parseSemVer() newer > current"| Chat["Clickable Chat Notification"]`
		},
		MenuFixtureDumper: {
			overview: "Debug exporter capturing full 54-slot ChestMenu titles, items, and lore snapshots to JSON files (/skygui dump) or clipboard ([D] button).",
			collaborators: ["SkyGuiDebugOverlay", "SkyGUIClient", "MenuGalleryManager"],
			mermaid:
`flowchart LR
    Btn["SkyGuiDebugOverlay [D] Click"] --> Dumper["MenuFixtureDumper"]
    Cmd["/skygui dump"] --> Dumper
    Dumper --> Clip["System Clipboard"]
    Dumper --> Disk["config/skygui/fixtures/*.json"]`
		},
		MenuGalleryManager: {
			overview: "Development gallery screen viewer allowing offline previewing and visual verification of recorded SkyBlock JSON fixtures inside Minecraft.",
			collaborators: ["MenuFixtureDumper", "ScreenRegistry", "SkyGUIClient"],
			mermaid:
`flowchart LR
    Cmd["/skygui gallery"] --> Mgr["MenuGalleryManager"]
    Mgr -->|"Reads JSON Fixtures"| Fake["Synthetic ChestMenu"]
    Fake -->|"ScreenRegistry.createGlobalForFixture()"| Preview["Live V2 SkyGuiScreen Preview"]`
		},
		SkyGuiScreen: {
			overview: "Core V2 abstract ContainerScreen managing unified panel metrics, SlotLayout synchronization, modular delegated helpers, scrollbar lifecycle, and crash-safe vanilla fallback.",
			collaborators: ["ContainerLayoutHelper", "SearchPopupController", "SlotRenderContext", "SkyGuiDebugOverlay", "SlotLayout", "GuiDrawer", "ScreenRegistry"],
			mermaid:
`flowchart TB
    MC["Minecraft ContainerScreen"] <|-- Base["SkyGuiScreen"]
    Base --> CLH["ContainerLayoutHelper (Utility Bar & Sync)"]
    Base --> SPC["SearchPopupController (SearchPopup & SignBridge)"]
    Base --> SRC["SlotRenderContext (Pose Pinning)"]
    Base --> DBG["SkyGuiDebugOverlay ([D] Button)"]
    Base --> SB["ScrollbarRegion (Click/Drag/Wheel)"]
    Base --> Layout["SlotLayout + SlotRole"]`
		},
		ContainerLayoutHelper: {
			overview: "Stateless container geometry helper extracted from SkyGuiScreen to filter valid utility slots, classify page arrows, align utility strips, pack trimmed grids, and sync player inventory positions.",
			collaborators: ["SkyGuiScreen", "SlotLayout", "SlotRole", "SlotItemHelper"],
			mermaid:
`flowchart LR
    Menu["AbstractContainerMenu"] --> Helper["ContainerLayoutHelper"]
    Helper -->|"placeUtilitySlots()"| Util["Corner Arrows + Centered Bar"]
    Helper -->|"layoutTrimmedRows()"| Trim["Centered Non-Filler Grid"]
    Helper -->|"syncMenuSlots()"| Slots["Visible (x,y) / HIDDEN (-10000) + 36 Inv Slots"]`
		},
		SearchPopupController: {
			overview: "Orchestrates SearchPopup attachment, open-state panel shifting, search-sign slot detection, input forwarding, and automated SignSearchBridge submission.",
			collaborators: ["SkyGuiScreen", "SearchPopup", "SignSearchBridge", "SlotLayout"],
			mermaid:
`flowchart LR
    Screen["SkyGuiScreen"] --> Ctrl["SearchPopupController"]
    Ctrl -->|"Adjust Left Panel"| Bounds["SearchPopup Docked Right"]
    Ctrl -->|"Click Search Sign"| Toggle["popup.toggle()"]
    Ctrl -->|"Select / Enter Query"| Bridge["SignSearchBridge.queueSearch() + Click Sign Slot"]`
		},
		SkyGuiDebugOverlay: {
			overview: "Self-contained [D] header overlay active only when /skygui debug mode is enabled, triggering one-click MenuFixtureDumper exports.",
			collaborators: ["SkyGuiScreen", "SkyGuiConfig", "MenuFixtureDumper"],
			mermaid:
`flowchart LR
    Cfg["SkyGuiConfig.isDebugMode()"] -->|true| Draw["SkyGuiDebugOverlay.draw() -> [D]"]
    Draw -->|"Left Click"| Dump["MenuFixtureDumper.copyToClipboard()"]`
		},
		SlotRenderContext: {
			overview: "Scoped active-slot state holder recording the active SlotEntry and GuiGraphicsExtractor pose translation so external slot-modifying packs align inside SkyGUI boxes.",
			collaborators: ["SkyGuiScreen", "GuiGraphicsExtractorMixin", "SlotLayout"],
			mermaid:
`sequenceDiagram
    participant Screen as "SkyGuiScreen.extractSlot"
    participant Ctx as "SlotRenderContext"
    participant Mixin as "GuiGraphicsExtractorMixin"
    Screen->>Ctx: "begin(entry, graphics)"
    Mixin->>Ctx: "adjustX() / adjustY()"
    Screen->>Ctx: "end()"`
		},
		SlotLayout: {
			overview: "Immutable slot assignment snapshot generated every rebuild cycle, storing SlotRole, panel-relative coordinates, and frame borders for all container slots.",
			collaborators: ["SkyGuiScreen", "SlotRole", "ContainerLayoutHelper"],
			mermaid:
`flowchart LR
    Builder["SlotLayout.Builder"] -->|"set / placeGrid / placeUtilityBar"| Layout["Immutable SlotLayout"]
    Layout -->|"roleOf / entryOf"| Render["Draw Frame & Slot Coordinates"]
    Layout -->|"blocksCursorGrab()"| Click["Slot Click Safety Guard"]
    Layout -->|"utilitySlots()"| Divider["Utility Bar Divider & Raised Plates"]`
		},
		SlotRole: {
			overview: "Permission enum defining whether each container slot is invisible (HIDDEN), static visual (DISPLAY), protected click button (BUTTON), bottom action button (UTILITY), or normal item receptacle (INPUT).",
			collaborators: ["SlotLayout", "SkyGuiScreen"],
			mermaid:
`flowchart TB
    Role["SlotRole"] --> H["HIDDEN: visible=false, click=false"]
    Role --> D["DISPLAY: visible=true, click=false"]
    Role --> B["BUTTON: visible=true, click=true, blocksCursorGrab=true"]
    Role --> U["UTILITY: visible=true, click=true, blocksCursorGrab=true"]
    Role --> I["INPUT: visible=true, click=true, blocksCursorGrab=false"]`
		},
		SlotSelectors: {
			overview: "Pure-Java index selection utilities generating row/column/region slot index lists for declarative template configurations.",
			collaborators: ["CardScreen", "SearchGridScreen", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Sel["SlotSelectors"] -->|"row() / range()"| Simple["Linear Slot Ranges"]
    Sel -->|"region(r, c, rows, cols)"| Card["CardScreen / SearchGridScreen Regions"]`
		},
		SignSearchBridge: {
			overview: "Async state machine intercepting Hypixel Search Sign edits triggered from SearchPopup and immediately sending ServerboundSignUpdatePacket without flickering the vanilla sign editor.",
			collaborators: ["SearchPopupController", "AbstractSignEditScreenMixin", "ScreenRegistry"],
			mermaid:
`sequenceDiagram
    participant Bridge as "SignSearchBridge"
    participant Reg as "ScreenRegistry Tick"
    participant Server as "Hypixel Server"
    Bridge->>Bridge: "queueSearch(query)"
    Reg->>Bridge: "Detects AbstractSignEditScreen"
    Bridge->>Server: "Send ServerboundSignUpdatePacket(query)"
    Bridge->>Bridge: "armSuppressRemoved() -> AbstractSignEditScreenMixin"`
		},
		SoundSuppressor: {
			overview: "Short-lived timestamp guard silencing vanilla button click sounds caused by programmatic hidden-slot page clicks during PerkTreeScreen scrolling.",
			collaborators: ["PerkTreeScreen", "SoundManagerMixin"],
			mermaid:
`flowchart LR
    Tree["PerkTreeScreen"] -->|"suppressNextClick(600ms)"| Guard["SoundSuppressor"]
    Sound["Minecraft UI Click"] --> Mixin["SoundManagerMixin"]
    Mixin -->|"shouldSuppress() == true"| Cancel["Cancel Sound Playback"]`
		},
		ScreenRegistry: {
			overview: "Priority deterministic router hooking Fabric ScreenEvents and ClientTickEvents to swap matching vanilla ContainerScreens for SkyGUI V2 screens while maintaining parent-child scopes.",
			collaborators: ["ScreenDefinitions", "SkyGuiScreen", "SignSearchBridge"],
			mermaid:
`flowchart TD
    Init["ScreenEvents.BEFORE_INIT"] --> Excl{"Exclusion?"}
    Excl -- No --> Exact{"Exact -> Pattern -> Scoped -> Fallback"}
    Exact -- Match --> Swap["client.gui.setScreen(factory.create())"]
    Swap --> Scope["nextScope(): ENTER / PRESERVE / CLEAR"]
    Swap -->|Exception| Fallback["fallbackToVanilla() + Bypass Menu"]`
		},
		ScreenDefinitions: {
			overview: "Single declarative manifest wiring all exclusions, exact routes, pattern matchers, scoped child flows, template Spec configurations, custom feature screens, and UniversalScreen fallback.",
			collaborators: ["ScreenRegistry", "SimpleGridScreen", "CardScreen", "SearchGridScreen", "PerkTreeScreen", "BrowserScreen", "UniversalScreen"],
			mermaid:
`flowchart LR
    Defs["ScreenDefinitions.registerAll()"] --> Config["SkyGuiConfig.isStyled() Guards"]
    Defs --> Templates["6 Declarative Templates (25+ Menus)"]
    Defs --> Custom["19 Specialized Feature Screens"]
    Defs --> Fallbacks["RecipeViewScreen -> UniversalScreen Fallback"]`
		},
		GuiDrawer: {
			overview: "Stateless 2D rendering engine drawing resource-pack-aware 9-slice containers, bevel dividers, raised/recessed boxes, scrollbars, side tabs, nodes, and scaled text.",
			collaborators: ["SkyGuiScreen", "SlimScrollbar", "PerkTreeScreen", "CraftItemScreen", "AnvilScreen", "BrewingStandScreen"],
			mermaid:
`flowchart TB
    GD["GuiDrawer"] --> VanillaTex["generic_54 / crafting / anvil / brewing Textures"]
    GD --> Sprites["Vanilla & Optional skygui:* Sprites"]
    GD -->|"Draws"| Panels["Panels, Recessed Slots, Raised Buttons, Scrollbars, Tabs, Text"]`
		},
		SlotItemHelper: {
			overview: "Stack inspection utility classifying stained/filler glass panes, providing equipment/armor silhouette sprites, detecting explicit enchantments, and delegating text parsing to MenuTextParsers.",
			collaborators: ["MenuTextParsers", "ContainerLayoutHelper", "ArmorSetsScreen", "StatsEquipmentScreen", "SkillDetailScreen"],
			mermaid:
`flowchart LR
    Stack["ItemStack"] --> Helper["SlotItemHelper"]
    Helper -->|"isGlassPane / isFillerPane"| Hide["Layout Hiding"]
    Helper -->|"isExplicitlyEnchanted"| Outline["SkillDetailScreen Milestone Highlight"]
    Helper -->|"parseLorePercent / extractLevel"| Parsers["MenuTextParsers"]`
		},
		SlimScrollbar: {
			overview: "Reusable stateful scrollbar component computing clamped offsets and thumb proportions for vertical or horizontal viewports via GuiDrawer.",
			collaborators: ["SkyGuiScreen", "GuiDrawer", "CardScreen", "ForgeScreen", "LoadoutsScreen", "PerkTreeScreen", "SearchPopup", "SkyGuiConfigScreen"],
			mermaid:
`flowchart LR
    Input["Click / Drag / Scroll"] --> SB["SlimScrollbar"]
    SB -->|"clamp(offset, maxScroll)"| Offset["Current Scroll Offset"]
    SB -->|"render()"| Draw["GuiDrawer.drawSlimScrollbar()"]`
		},
		SearchPopup: {
			overview: "Docked floating search overlay with live EditBox input, 6-row scrollable result list, custom ItemStack icons, recent search history deletion, and keyboard/mouse navigation.",
			collaborators: ["SearchPopupController", "BrowserScreen", "SearchGridScreen", "StorageBagScreen", "ItemCatalog", "SlimScrollbar"],
			mermaid:
`flowchart TB
    Popup["SearchPopup"] --> Edit["Minecraft EditBox Input"]
    Popup --> Fetch["resultProvider(query)"]
    Fetch --> Rows["6 Visible Result Rows + Tooltips + SlimScrollbar"]
    Rows -->|"Select / Enter"| Submit["onSelect(query)"]`
		},
		NumberInputScreen: {
			overview: "Standalone dialog overlay replacing server anvil/sign quantity prompts with real-time MathEvaluator expression preview (k/m/b suffixes) and clean submit/cancel controls.",
			collaborators: ["MathEvaluator", "BankScreen", "SkyGuiScreen"],
			mermaid:
`flowchart LR
    Trigger["Custom Deposit / Withdraw"] --> Modal["NumberInputScreen"]
    Modal -->|"Live Input"| Eval["MathEvaluator.evaluate()"]
    Modal -->|"Confirm"| Callback["Consumer Submit Callback"]`
		},
		SideTab: {
			overview: "Immutable record representing a docked left or right category/search tab icon with keyword matchers for BrowserScreen.",
			collaborators: ["BrowserScreen", "GuiDrawer"],
			mermaid:
`flowchart LR
    Slot["Server Category / Search Slot"] --> Tab["SideTab (id, icon, label, matchTokens)"]
    Tab -->|"GuiDrawer.drawSideTab()"| Browser["BrowserScreen Side Margins"]`
		},
		SimpleGridScreen: {
			overview: "Config-driven V2 template handling trimmed sub-menus, Confirm Process, Offer Pets (with interactive input slot), and SkyBlock Achievements through immutable Spec records.",
			collaborators: ["SkyGuiScreen", "ContainerLayoutHelper", "ScreenDefinitions", "SlotItemHelper"],
			mermaid:
`flowchart TD
    Spec["SimpleGridScreen.Spec"] --> Mode{"preserveOriginalGrid?"}
    Mode -- false --> Trim["layoutTrimmedRows()"]
    Mode -- true --> Orig["Original 9xN + inputSlots/buttonSlots/keepInteriorPanes"]
    Spec --> Util["Optional Bottom Utility Bar"]`
		},
		CardScreen: {
			overview: "Config-driven 2-column scrollable card template powering Stats Breakdown, Active Effects, and Your Skills via text-splitting and progress-extractor Spec hooks.",
			collaborators: ["SkyGuiScreen", "SlimScrollbar", "GuiDrawer", "SlotSelectors", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Spec["CardScreen.Spec"] --> Slots["Filter Active Card Slots"]
    Slots --> Render["2x4 74x20 Raised Cards + Optional Progress Bar"]
    Render -->|"ScrollbarRegion"| Scroll["SkyGuiScreen Unified Scrollbar"]`
		},
		SearchGridScreen: {
			overview: "Config-driven searchable grid template supporting TRIMMED, ORIGINAL_GRID, and PETS_GRID layouts docked to a right-side SearchPopup and SignSearchBridge.",
			collaborators: ["SkyGuiScreen", "SearchPopupController", "SearchPopup", "SlotSelectors", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Spec["SearchGridScreen.Spec"] --> Mode["TRIMMED / ORIGINAL_GRID / PETS_GRID"]
    Screen["SearchGridScreen"] --> Popup["Docked SearchPopup (Live Slot Search + Recents)"]
    Popup -->|"handleSearchSignClick / submitSignSearch"| Sign["SignSearchBridge"]`
		},
		PerkTreeScreen: {
			overview: "Scissored 204px vertical skill tree template for Heart of the Mountain and Heart of the Forest with tier rail badges, tree edge lines, level overlays, and SoundSuppressor amethyst scroll chimes.",
			collaborators: ["SkyGuiScreen", "SlimScrollbar", "NodeTrack", "SoundSuppressor", "GuiDrawer", "ScreenDefinitions"],
			mermaid:
`flowchart TB
    Tree["PerkTreeScreen"] --> Rail["Left Tier Rail + NodeTrack"]
    Tree --> Edges["Horizontal & Vertical Branch Edges"]
    Tree --> Nodes["Col 1..7 Perk Nodes + Level Badges"]
    Tree -->|"ScrollbarRegion Wheel/Drag"| Scroll["triggerServerScroll() + SoundSuppressor + Amethyst Chime"]`
		},
		BrowserScreen: {
			overview: "Config-driven economy browser template for Bazaar and Auction House pairing dynamic left category SideTabs, a compact 4x6 grid, right Search tab, SearchPopup, and persistent ItemCatalog sync.",
			collaborators: ["SkyGuiScreen", "SideTab", "ItemCatalog", "BazaarCatalog", "AuctionCatalog", "SearchPopup", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Tabs["Left Category SideTabs"] --> Browser["BrowserScreen"]
    Grid["4x6 Grid or Trimmed Submenu"] --> Browser
    Browser <-->|"record() + updateListener"| Cat["BazaarCatalog / AuctionCatalog"]
    SearchTab["Right Search SideTab"] <--> Popup["SearchPopup -> SignSearchBridge"]`
		},
		UniversalScreen: {
			overview: "Lowest-priority FALLBACK screen styling unregistered NPC/server GUIs while preserving exact server grid coordinates, blank stained glass removal, and air input slots (e.g. Kat).",
			collaborators: ["SkyGuiScreen", "ScreenRegistry", "ScreenDefinitions", "SlotItemHelper"],
			mermaid:
`flowchart TD
    Menu["Unregistered ChestMenu (No Match in Exact/Pattern/Scoped)"] --> Check{"isUniversalMenu()?"}
    Check -- true --> Layout["Preserve Grid, Hide Blank Glass Panes"]
    Layout --> Empty{"Air Slot?"}
    Empty -- Yes --> Input["SlotRole.INPUT (No Utility Bar)"]
    Empty -- No --> Btn["SlotRole.BUTTON"]`
		},
		SkyblockMenuScreen: {
			overview: "Clean /sbmenu screen organizing main Hypixel menu icons on raised buttons paired with a centered bottom utility bar.",
			collaborators: ["SkyGuiScreen", "ScreenDefinitions", "SlotItemHelper"],
			mermaid:
`flowchart LR
    SB["SkyblockMenuScreen"] --> Upper["Rows 0..4 Non-Filler Raised BUTTONs"]
    SB --> Util["Row 5 Utility Bar"]`
		},
		InventoryOverlayHelper: {
			overview: "Passive HUD helper invoked by InventoryScreenMixin and AbstractRecipeBookScreenMixin to render cached Equipment and Active Pet slots alongside the player survival inventory.",
			collaborators: ["ProfileCache", "InventoryScreenMixin", "AbstractRecipeBookScreenMixin", "GuiDrawer"],
			mermaid:
`flowchart LR
    Cache["ProfileCache (Equipment[4] + Pet)"] --> Overlay["InventoryOverlayHelper"]
    Overlay -->|"InventoryScreenMixin TAIL"| Draw["Draw 4 Equipment + 1 Pet Slot"]
    Overlay -->|"AbstractRecipeBookScreenMixin HEAD"| Click["Click -> /equipment or /pets"]`
		},
		StatsEquipmentScreen: {
			overview: "Paper-doll gear & stats screen displaying Held Item, Equipment, Armor, Active Pet, 3x3 stats, and optional inspected player buttons while syncing own profile state to ProfileCache.",
			collaborators: ["SkyGuiScreen", "ProfileCache", "GuiDrawer", "SlotItemHelper"],
			mermaid:
`flowchart TB
    SE["StatsEquipmentScreen"] --> Doll["Held + Equipment[4] + Armor[4] + Pet"]
    SE --> Stats["Right 3x3 Stat Buttons"]
    SE -->|"!otherPlayerProfile"| Cache["Sync ProfileCache"]`
		},
		LoadoutsScreen: {
			overview: "Wide 344px 4-card Loadouts switcher showing synced 13-slot snapshots from LoadoutStorage, rank-locked card messages, Edit transitions, and unified ScrollbarRegion scrolling.",
			collaborators: ["SkyGuiScreen", "LoadoutStorage", "LoadoutEditScreen", "ProfileCache", "SlimScrollbar"],
			mermaid:
`flowchart TB
    LS["LoadoutsScreen"] --> Sync["Sync Active 13 Slots -> LoadoutStorage & ProfileCache"]
    LS --> Cards["4 Visible Cards x (3x4 + Pet + Edit Button)"]
    LS -->|"Click Edit"| Track["lastEditedLoadoutTitle -> LoadoutEditScreen"]`
		},
		LoadoutEditScreen: {
			overview: "Scoped child editor screen for a selected Loadout arranging 13 customizable loadout item/pet preview slots plus utility controls.",
			collaborators: ["SkyGuiScreen", "LoadoutsScreen", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Edit["LoadoutEditScreen"] -->|"Matches lastEditedLoadoutTitle (PRESERVE scope)"| Grid["4x4 Editor Slot Alignment + Utility Bar"]`
		},
		ArmorSetsScreen: {
			overview: "Wardrobe / Equipment Sets screen mapping 36 real gear INPUT slots with silhouette placeholders and row-4 red/lime dye toggle switches.",
			collaborators: ["SkyGuiScreen", "ProfileCache", "GuiDrawer", "SlotItemHelper"],
			mermaid:
`flowchart TB
    AS["ArmorSetsScreen"] --> Gear["Slots 0..35 (INPUT + Armor/Equipment Placeholders)"]
    AS --> Toggles["Slots 36..44 (Custom Toggle Switches)"]
    AS -->|"Active Equipment Col"| Cache["ProfileCache.setEquipment()"]`
		},
		LevelingScreen: {
			overview: "SkyBlock Leveling screen rendering the 5-node horizontal NodeTrack bar alongside centered action slots, a right vertical column, and the utility strip.",
			collaborators: ["SkyGuiScreen", "NodeTrack", "GuiDrawer", "SlotItemHelper"],
			mermaid:
`flowchart LR
    Lev["LevelingScreen"] --> Track["Slots 19..23 Connected NodeTrack"]
    Lev --> Actions["Center Slots (4,30) + Right Column (16,25,34,43)"]`
		},
		NodeTrack: {
			overview: "Pure-Java stained-glass pane progression state classifier (unlocked/in-progress/locked) and horizontal/vertical connector segment renderer.",
			collaborators: ["LevelingScreen", "SkillDetailScreen", "PerkTreeScreen", "SlotItemHelper"],
			mermaid:
`flowchart LR
    Pane["Glass Pane Stack"] -->|"paneState()"| State["UNLOCKED / IN_PROGRESS / LOCKED"]
    State -->|"trackColor() + drawSegment()"| Tracks["LevelingScreen / SkillDetailScreen / PerkTreeScreen"]`
		},
		SkillDetailScreen: {
			overview: "Progression node graph screen for Skill, Class Perks, Collection, and Bestiary Milestones with chronological winding links and crisp white outlines on unlocked enchanted milestones.",
			collaborators: ["SkyGuiScreen", "NodeTrack", "GuiDrawer", "SlotItemHelper", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    SDS["SkillDetailScreen"] --> Collect["Sort Level 1..N Nodes Across Pages"]
    Collect --> Edges["Connect Sequential NodeTrack Segments"]
    Collect --> Draw["Draw Numbered Nodes & Milestones (White Border if Enchanted)"]`
		},
		ForgeScreen: {
			overview: "Wide 212px scrollable Forge card browser parsing multi-slot timer lore, progress fractions, and finish!! ready badges using SkyGuiScreen.ScrollbarRegion.",
			collaborators: ["SkyGuiScreen", "MenuTextParsers", "SlimScrollbar", "GuiDrawer"],
			mermaid:
`flowchart LR
    Forge["ForgeScreen"] --> Read["Aggregate Slot + Pane Rows (timer, %% progress)"]
    Read --> Cards["7 Scrollable Cards + Bar / finish!! Badge"]
    Forge -->|"ScrollbarRegion"| Scroll["Unified Vertical Scrollbar"]`
		},
		BankScreen: {
			overview: "Scoped Bank & child transaction browser displaying crisp raised action buttons over original grid positions cleanly.",
			collaborators: ["SkyGuiScreen", "ScreenDefinitions", "NumberInputScreen"],
			mermaid:
`flowchart LR
    Bank["BankScreen (Scope ENTER -> bank_child PRESERVE)"] --> Grid["Original 9xN Raised Buttons + Bottom Utility Bar"]`
		},
		CraftItemScreen: {
			overview: "Mapped vanilla crafting table screen uniting Hypixel's 3x3 grid + result slot, the Recipe Book toggle button, and the 3-slot docked Quick Craft extension panel.",
			collaborators: ["SkyGuiScreen", "GuiDrawer", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Craft["CraftItemScreen"] --> Table["3x3 Grid + Result Slot + Recipe Book Button"]
    Craft --> Quick["Right 28px Quick Craft Extension Panel (Slots 16,25,34)"]`
		},
		AnvilScreen: {
			overview: "Mapped vanilla Anvil screen supporting standard and Drill Anvil menus with left/right inputs, raised combine arrow, result slot, and left 3-slot Drill extension panel.",
			collaborators: ["SkyGuiScreen", "GuiDrawer", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Anvil["AnvilScreen"] --> Base["2 Inputs + Raised Combine Arrow + Result"]
    Anvil -->|"Title == Drill Anvil"| Drill["Left Drill Extension (Slots 9,18,27) + Utility Bar"]`
		},
		BrewingStandScreen: {
			overview: "Dual-mode Brewing Stand overlay supporting both vanilla BrewingStandMenu and Hypixel's 54-slot chest Brewing Stand with live progress arrows, bubbles, and timer extraction.",
			collaborators: ["SkyGuiScreen", "MenuTextParsers", "GuiDrawer"],
			mermaid:
`flowchart TD
    Brew["BrewingStandScreen"] --> Check{"isVanillaMenu()?"}
    Check -- Yes --> V["Vanilla Slots (3,0,1,2) + BrewingTicks"]
    Check -- No --> H["Hypixel Slots (13,38,40,42) + Pipe Panes + Timer"]`
		},
		EnchantItemScreen: {
			overview: "Enchanting Table overlay mapping item input/result slots, selectable bookshelf/enchantment buttons with cost badges, and bottom utilities.",
			collaborators: ["SkyGuiScreen", "GuiDrawer", "SlotItemHelper"],
			mermaid:
`flowchart LR
    Ench["EnchantItemScreen"] --> Item["Target Item Slot + Bookshelf Slot"]
    Ench --> Offers["Up to 9 Enchant Buttons + Cost Level Badges + Scroll Controls"]`
		},
		ExperimentationScreen: {
			overview: "Scoped Superpairs, Ultrasequencer, Chronomatron, and Experimentation Table screen keeping clickable grid cards reactive in real time.",
			collaborators: ["SkyGuiScreen", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Exp["ExperimentationScreen (ENTER -> Child PRESERVE)"] --> Grid["Centered Board / Interactive Puzzle Slots + Bottom Bar"]`
		},
		RecipeViewScreen: {
			overview: "Structural fallback screen detecting crafted-recipe viewers by Craft Item workbench/table icons and rendering the 3x3 recipe, output slot, and utility controls.",
			collaborators: ["SkyGuiScreen", "ScreenRegistry", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Detector["RecipeViewScreen.isRecipeMenu()"] -->|"Fallback Tier Before Universal"| View["3x3 Recipe Grid + Output Slot + Bottom Utility Bar"]`
		},
		StorageBagScreen: {
			overview: "Unified bag screen adapting to Sack of Sacks, Quiver, Potion Bag, and SearchPopup-enabled Accessory Bag pagination.",
			collaborators: ["SkyGuiScreen", "SearchPopup", "SearchPopupController"],
			mermaid:
`flowchart TD
    Bag["StorageBagScreen"] --> Type{"Accessory Bag?"}
    Type -- Yes --> Popup["Top-Row Filters + Grid + Docked SearchPopup"]
    Type -- No --> Clean["Clean Inventory Grid + Utility Bar"]`
		},
		MinionScreen: {
			overview: "Minion management screen arranging fuel, shipping, 2 upgrade slots, 5x3 collected inventory grid, collect-all, and ideal layout actions cleanly.",
			collaborators: ["SkyGuiScreen", "GuiDrawer", "SlotItemHelper"],
			mermaid:
`flowchart LR
    Minion["MinionScreen"] --> Upgrade["Head + Tier + Fuel/Shipping/Upgrades"]
    Minion --> Chest["5x3 Minion Storage + Action Controls"]`
		},
		MinionSubScreen: {
			overview: "Trimmed sub-screen for Minion Ideal Layout preview and utility navigation.",
			collaborators: ["SkyGuiScreen", "MinionScreen", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Sub["MinionSubScreen"] --> Grid["Trimmed Layout Preview + Bottom Utility Bar"]`
		},
		CalendarScreen: {
			overview: "Animated SkyBlock Calendar screen featuring centered day grids, smooth side-scroll month transitions, and a toggleable Events drawer.",
			collaborators: ["SkyGuiScreen", "GuiDrawer", "ScreenDefinitions"],
			mermaid:
`flowchart LR
    Cal["CalendarScreen"] --> Drawer["Toggleable Left Event Drawer"]
    Cal --> Grid["Season Day Grid + Utility Navigation"]`
		},
		SkyGUIMixins: {
			overview: "Summary of SkyGUI's six targeted Mixin hooks spanning ContainerScreen background skip, GuiGraphicsExtractor slot coordinate pinning, Inventory overlay drawing/clicks, Sign packet suppression, and Sound suppression.",
			collaborators: ["ContainerScreenMixin", "GuiGraphicsExtractorMixin", "InventoryScreenMixin", "AbstractRecipeBookScreenMixin", "AbstractSignEditScreenMixin", "SoundManagerMixin"],
			mermaid:
`flowchart TB
    Mixins["skygui.client.mixins.json"] --> UI["ContainerScreenMixin & GuiGraphicsExtractorMixin"]
    Mixins --> Inv["InventoryScreenMixin & AbstractRecipeBookScreenMixin"]
    Mixins --> Util["AbstractSignEditScreenMixin & SoundManagerMixin"]`
		},
		ContainerScreenMixin: {
			overview: "Cancels vanilla generic_54.png background blits inside ContainerScreen.extractBackground when rendering any SkyGuiScreen instance so SkyGUI's custom 9-sliced panel chrome never draws double textures.",
			collaborators: ["SkyGuiScreen", "GuiDrawer", "SkyGUIMixins"],
			mermaid:
`flowchart LR
    Vanilla["ContainerScreen.extractBackground()"] -->|"blits generic_54"| Mixin["ContainerScreenMixin"]
    Mixin -->|"(Object) this instanceof SkyGuiScreen"| Skip["Skip Vanilla Chest Blit"]
    Mixin -->|"Plain Vanilla Container"| Forward["Pass Through Vanilla Draw"]`
		},
		GuiGraphicsExtractorMixin: {
			overview: "High-priority Mixin (priority 2000) rewriting x and y arguments of item() and itemDecorations() using SlotRenderContext so resource-pack container modifiers (such as Catharsis) apply custom sprites without displacing items from SkyGUI slots.",
			collaborators: ["SlotRenderContext", "SkyGuiScreen", "SkyGUIMixins"],
			mermaid:
`sequenceDiagram
    participant Screen as "SkyGuiScreen.extractSlot"
    participant Ctx as "SlotRenderContext"
    participant GGM as "GuiGraphicsExtractorMixin"
    participant Draw as "GuiGraphicsExtractor"
    Screen->>Ctx: "begin(entry, graphics)"
    Draw->>GGM: "HEAD @ModifyVariable x / y on item() & itemDecorations()"
    GGM->>Ctx: "adjustX() / adjustY()"
    Ctx-->>GGM: "Pinned SlotEntry coordinates"
    Screen->>Ctx: "end()"`
		},
		InventoryScreenMixin: {
			overview: "Tail-injects into InventoryScreen.extractRenderState to render SkyGUI's cached Equipment column and Active Pet badge alongside the vanilla survival player preview.",
			collaborators: ["InventoryOverlayHelper", "ProfileCache", "AbstractRecipeBookScreenMixin"],
			mermaid:
`flowchart LR
    Inv["InventoryScreen.extractRenderState (TAIL)"] --> Mixin["InventoryScreenMixin"]
    Mixin --> Helper["InventoryOverlayHelper.render()"]
    Cache["ProfileCache"] --> Helper`
		},
		AbstractRecipeBookScreenMixin: {
			overview: "Head-injects into AbstractRecipeBookScreen.mouseClicked so left clicks on the survival inventory Equipment or Active Pet slots trigger /equipment or /pets through InventoryOverlayHelper.",
			collaborators: ["InventoryOverlayHelper", "InventoryScreenMixin"],
			mermaid:
`flowchart LR
    Click["AbstractRecipeBookScreen.mouseClicked (HEAD)"] --> Mixin["AbstractRecipeBookScreenMixin"]
    Mixin -->|"instanceof InventoryScreen"| Helper["InventoryOverlayHelper.mouseClicked()"]
    Helper -->|"Hit Equipment / Pet"| Cancel["Cancel & Send /equipment or /pets"]`
		},
		AbstractSignEditScreenMixin: {
			overview: "Cancels AbstractSignEditScreen.removed() when SignSearchBridge already dispatched a synthetic ServerboundSignUpdatePacket so Hypixel never receives duplicate empty sign updates.",
			collaborators: ["SignSearchBridge", "SearchPopupController"],
			mermaid:
`flowchart LR
    Close["AbstractSignEditScreen.removed (HEAD)"] --> Mixin["AbstractSignEditScreenMixin"]
    Mixin -->|"SignSearchBridge.consumeSuppressRemoved() == true"| Cancel["Cancel Removed Packet"]`
		},
		SoundManagerMixin: {
			overview: "Head-injects into SoundManager.play() to suppress repetitive UI_BUTTON_CLICK sounds while SoundSuppressor is armed during server-backed PerkTreeScreen amethyst chime scrolling.",
			collaborators: ["SoundSuppressor", "PerkTreeScreen"],
			mermaid:
`flowchart LR
    Play["SoundManager.play()"] --> Mixin["SoundManagerMixin"]
    Mixin -->|"SoundSuppressor.shouldSuppress() == true"| Silence["Return PlayResult.NOT_STARTED"]`
		}
	};

	for (const [id, arch] of Object.entries(archMap)) {
		window.SKYGUI_DOCS.attachClassArchitecture(id, arch);
	}
})();
