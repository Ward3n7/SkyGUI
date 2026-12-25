/* SkyGUI V2 Documentation — Project Architecture & Unlisted Entrypoints/Core/Catalog/Mixins */
window.SKYGUI_DOCS.registerGroup({
	id: "architecture-overview",
	title: "Architecture",
	pages: [
		{
			id: "architecture",
			kind: "guide",
			title: "SkyGUI System Architecture",
			navLabel: "System Architecture",
			summary: "End-to-end architectural blueprint of SkyGUI V2 across initialization, priority screen routing, unified slot/render orchestration, API-backed catalogs, HUD overlays, configuration, and mixins.",
			sections: [
				{
					heading: "1. Layered Module Architecture",
					paragraphs: [
						"SkyGUI separates pure-Java game logic, Minecraft/Fabric adapters, and screen presentation into five horizontal layers so core routers, parsers, and slot math remain unit-testable without booting the Minecraft client."
					],
					mermaid: {
						title: "System Package & Layer Architecture",
						caption: "High-level dependency flow from Fabric entrypoints and Mixins through routing, templates, and pure-Java data services.",
						code:
`flowchart TB
    subgraph Entry["Entrypoints & Config"]
        SkyGUI["SkyGUI (MOD_ID)"]
        SkyGUIClient["SkyGUIClient (/skygui commands)"]
        Config["SkyGuiConfig / ConfigEntry / SkyGuiConfigScreen"]
        Debug["MenuFixtureDumper / MenuGalleryManager"]
    end

    subgraph Intercept["Fabric Hooks & Mixins"]
        Reg["ScreenRegistry (EXACT -> PATTERN -> SCOPED -> FALLBACK)"]
        Defs["ScreenDefinitions"]
        Mixins["ContainerScreenMixin / GuiGraphicsExtractorMixin / InventoryScreenMixin / Sign & Sound Mixins"]
    end

    subgraph Core["Unified Core Engine (gui.core)"]
        Base["SkyGuiScreen"]
        Layout["SlotLayout / SlotRole / SlotSelectors"]
        Helpers["ContainerLayoutHelper / SearchPopupController / SlotRenderContext / SkyGuiDebugOverlay"]
        Bridge["SignSearchBridge / SoundSuppressor"]
    end

    subgraph Screens["Templates, Feature Screens & HUD"]
        Templates["SimpleGridScreen / CardScreen / SearchGridScreen / PerkTreeScreen / BrowserScreen / UniversalScreen"]
        Features["Profile / Progression / Mining / Economy / Utility Screens"]
        HUD["InventoryOverlayHelper"]
    end

    subgraph Data["Pure-Java Data & API Layer"]
        Api["SkyblockApiClient (gzip + CUSTOM_DATA/ITEM_MODEL/PROFILE)"]
        Catalogs["BazaarCatalog / AuctionCatalog / ItemCatalog / ItemJsonCodec"]
        Parsers["MenuTextParsers / MathEvaluator / ProfileCache / LoadoutStorage / UpdateChecker"]
    end

    SkyGUIClient --> Defs
    Defs --> Reg
    SkyGUIClient --> Config
    SkyGUIClient --> Debug
    Mixins --> Base
    Mixins --> Bridge
    Mixins --> HUD
    Reg --> Templates
    Reg --> Features
    Templates --> Base
    Features --> Base
    Base --> Layout
    Base --> Helpers
    Screens --> Api
    Screens --> Catalogs
    Screens --> Parsers
    Catalogs --> Api`
					}
				},
				{
					heading: "2. Screen Routing & Scoped Flow State Machine",
					paragraphs: [
						"`ScreenRegistry` intercepts `ContainerScreen` during `ScreenEvents.BEFORE_INIT` and evaluates routes in strict priority order. Disabled registered routes short-circuit immediately so `FALLBACK` screens (such as `UniversalScreen`) never hijack features toggled off by the user."
					],
					mermaid: {
						title: "Priority Screen Resolution & Scope Transitions",
						caption: "Order of evaluation inside ScreenRegistry.resolve() and ScopeBehavior lifecycle management.",
						code:
`flowchart TD
    Open["Server opens ContainerScreen"] --> Excl{"Matches Exclusions?"}
    Excl -- Yes --> Vanilla["Leave Vanilla ContainerScreen + Clear Scope"]
    Excl -- No --> Exact{"Exact Lowercase Title Match?"}
    Exact -- Yes & Enabled --> Create["Instantiate V2 Screen + Update activeScopeId"]
    Exact -- Disabled --> BlockFallback["Keep Vanilla (Block Fallback)"]
    Exact -- No Match --> Pat{"Pattern Matcher Hits?"}
    Pat -- Yes & Enabled --> Create
    Pat -- Disabled --> BlockFallback
    Pat -- No Match --> Scope{"activeScopeId != null && Scoped Flow Match?"}
    Scope -- Yes & Enabled --> Preserve["Instantiate Child Screen (Preserve Scope)"]
    Scope -- Disabled --> BlockFallback
    Scope -- No Match --> Fallback{"Menu Detector Fallback (RecipeView / Universal)?"}
    Fallback -- Yes & Enabled --> ClearScope["Instantiate Fallback (Clear Scope)"]
    Fallback -- No --> LeaveVanilla["Unmatched -> Vanilla (Clear Scope)"]
    Create -->|RuntimeException| Guard["ScreenRegistry.fallbackToVanilla() -> Bypass Menu"]`
					}
				},
				{
					heading: "3. Slot Lifecycle & Render Synchronization",
					paragraphs: [
						"`SkyGuiScreen` keeps real `ContainerMenu` slots synchronized with custom layouts using `SlotLayout` and `ContainerLayoutHelper`. When resource-pack GUI mods run hooks inside `extractSlot`, `SlotRenderContext` and `GuiGraphicsExtractorMixin` pin item and stack-count rendering back to the active `SlotEntry`."
					],
					mermaid: {
						title: "Frame Render & Input Dispatch Sequence",
						caption: "Synchronization across SkyGuiScreen, ContainerLayoutHelper, SlotRenderContext, and Mixins.",
						code:
`sequenceDiagram
    participant MC as "Minecraft ContainerScreen"
    participant Screen as "SkyGuiScreen"
    participant Helper as "ContainerLayoutHelper"
    participant Ctx as "SlotRenderContext"
    participant Mixin as "GuiGraphicsExtractorMixin"
    participant Drawer as "GuiDrawer"

    MC->>Screen: "extractRenderState(graphics, mx, my, delta)"
    Screen->>Screen: "syncPanelOrigin()"
    Screen->>Helper: "buildLayout() -> SlotLayout -> syncMenuSlots()"
    MC->>Screen: "extractBackground(graphics, mx, my, delta)"
    Screen->>Drawer: "drawPanelBackground() & drawPlayerInventoryBackground()"
    Screen->>Screen: "drawContentExtras()"
    loop For Each Visible Container Slot
        MC->>Screen: "extractSlot(graphics, slot, mx, my)"
        Screen->>Ctx: "begin(entry, graphics)"
        MC->>Mixin: "GuiGraphicsExtractor.item / itemDecorations"
        Mixin->>Ctx: "adjustX() / adjustY()"
        Screen->>Ctx: "end()"
    end`
					}
				},
				{
					heading: "4. Complete Inheritance & Template Hierarchy",
					paragraphs: [
						"Six generic templates handle 25+ SkyBlock menus purely through immutable `Spec` records in `ScreenDefinitions`, while specialized feature screens extend `SkyGuiScreen` directly when custom interaction rules or multi-panel geometry are needed."
					],
					mermaid: {
						title: "SkyGuiScreen Subclass Hierarchy",
						caption: "Template and feature screen classes inheriting unified slot/input management from SkyGuiScreen.",
						code:
`classDiagram
    ContainerScreen <|-- SkyGuiScreen
    SkyGuiScreen <|-- SimpleGridScreen
    SkyGuiScreen <|-- CardScreen
    SkyGuiScreen <|-- SearchGridScreen
    SkyGuiScreen <|-- PerkTreeScreen
    SkyGuiScreen <|-- BrowserScreen
    SkyGuiScreen <|-- UniversalScreen
    SkyGuiScreen <|-- SkyblockMenuScreen
    SkyGuiScreen <|-- BankScreen
    SkyGuiScreen <|-- ForgeScreen
    SkyGuiScreen <|-- LoadoutsScreen
    SkyGuiScreen <|-- LoadoutEditScreen
    SkyGuiScreen <|-- ArmorSetsScreen
    SkyGuiScreen <|-- StatsEquipmentScreen
    SkyGuiScreen <|-- LevelingScreen
    SkyGuiScreen <|-- SkillDetailScreen
    SkyGuiScreen <|-- CraftItemScreen
    SkyGuiScreen <|-- AnvilScreen
    SkyGuiScreen <|-- BrewingStandScreen
    SkyGuiScreen <|-- EnchantItemScreen
    SkyGuiScreen <|-- ExperimentationScreen
    SkyGuiScreen <|-- MinionScreen
    SkyGuiScreen <|-- MinionSubScreen
    SkyGuiScreen <|-- RecipeViewScreen
    SkyGuiScreen <|-- StorageBagScreen
    SkyGuiScreen <|-- CalendarScreen`
					}
				},
				{
					heading: "5. Deep-Dive Architecture Guides",
					cards: [
						{ target: "arch-slots", title: "Slot Roles & Mixin Pipeline", desc: "SlotRole permissions, cursor-grab protection, and Mixin injection points." },
						{ target: "arch-catalog", title: "API Sync, Catalogs & Sign Search", desc: "Hypixel gzip sync, CUSTOM_DATA/ITEM_MODEL hydration, and SignSearchBridge." },
						{ target: "SkyGuiScreen", title: "SkyGuiScreen Class Docs", desc: "Full API reference and collaboration diagram for the V2 base screen." },
						{ target: "ScreenRegistry", title: "ScreenRegistry Class Docs", desc: "Detailed route matching, scope lifecycle, and fallback architecture." }
					]
				}
			]
		},
		{
			id: "arch-slots",
			kind: "guide",
			title: "Slot Layout, Roles & Mixin Pipeline",
			navLabel: "Slots & Mixins Pipeline",
			summary: "How SkyGuiScreen prevents accidental cursor grabs, hides unused glass panes, handles Catharsis/resource-pack slot positioning, and suppresses noisy scroll click sounds.",
			sections: [
				{
					heading: "1. SlotRole Click & Visibility Matrix",
					mermaid: {
						title: "SlotRole Behavior State Flow",
						code:
`flowchart LR
    Slot["Container Slot"] --> Hidden["HIDDEN (-10000, not drawn, not clickable)"]
    Slot --> Display["DISPLAY (drawn at layout XY, click ignored)"]
    Slot --> Button["BUTTON (drawn at layout XY, blocksCursorGrab)"]
    Slot --> Utility["UTILITY (utility bar, raised plate, blocksCursorGrab)"]
    Slot --> Input["INPUT (normal vanilla item transfer allowed)"]`
					}
				},
				{
					heading: "2. Coordinated Client Mixins",
					mermaid: {
						title: "Mixin Touchpoints Across Minecraft UI & Sound",
						code:
`flowchart TB
    CSM["ContainerScreenMixin"] -->|"Skips generic_54 blit on SkyGuiScreen"| CS["ContainerScreen.extractBackground"]
    GGM["GuiGraphicsExtractorMixin"] -->|"Pins x/y to SlotRenderContext"| GG["GuiGraphicsExtractor.item / itemDecorations"]
    ISM["InventoryScreenMixin"] -->|"Renders cached armor/pet overlay"| IS["InventoryScreen.extractRenderState"]
    ARBM["AbstractRecipeBookScreenMixin"] -->|"Handles equipment/pet clicks"| ARB["AbstractRecipeBookScreen.mouseClicked"]
    ASEM["AbstractSignEditScreenMixin"] -->|"Cancels sign packet double-close"| AS["AbstractSignEditScreen.removed"]
    SMM["SoundManagerMixin"] -->|"Silences server click during scroll"| SM["SoundManager.play"]`
					}
				}
			]
		},
		{
			id: "arch-catalog",
			kind: "guide",
			title: "Data, Local Catalog Database & Sign Search",
			navLabel: "Catalogs & Sign Search",
			summary: "How SkyGUI bundles pre-extracted official Hypixel SkyBlock Bazaar and Auction House JSON databases inside the JAR for instant autocomplete with real textures, plus live in-game lore upgrades and SignSearchBridge submission.",
			sections: [
				{
					heading: "1. Bundled Local Database & Resource-Pack Hydration",
					mermaid: {
						title: "Bazaar & Auction Local Database Flow",
						code:
`flowchart LR
    Script["scripts/update_catalog_db.py + catalog_overrides.json"] -->|"Extracts /items & /bazaar"| Res["assets/skygui/catalogs/*.json"]
    Res -->|"Classpath Read"| DB["CatalogDatabase"]
    DB -->|"CUSTOM_DATA id + ITEM_MODEL + PROFILE + DYED_COLOR"| Stack["Hydrated ItemStacks"]
    DB --> BZ["BazaarCatalog"]
    DB --> AH["AuctionCatalog"]
    BZ -->|"dbVersion Check -> Purge Old Non-Lore"| Catalog["ItemCatalog"]
    AH -->|"dbVersion Check"| Catalog
    InGame["Hovered In-Game Slot (Has LORE)"] -->|"record() Always Preserved"| Catalog`
					}
				},
				{
					heading: "2. Automated Sign Search Sequence",
					mermaid: {
						title: "SearchPopup -> SignSearchBridge -> Hypixel Server",
						code:
`sequenceDiagram
    participant User as "Player"
    participant Screen as "BrowserScreen / SearchGridScreen"
    participant Ctrl as "SearchPopupController"
    participant Bridge as "SignSearchBridge"
    participant Server as "Hypixel Server"

    User->>Screen: "Selects query from SearchPopup"
    Screen->>Ctrl: "submitSignSearch(query)"
    Ctrl->>Bridge: "queueSearch(query)"
    Ctrl->>Server: "Click Search Sign slot (server opens Sign GUI)"
    Server->>Bridge: "ClientboundOpenSignEditorPacket handled on tick"
    Bridge->>Server: "ServerboundSignUpdatePacket(query, empty, empty, empty)"
    Bridge->>Bridge: "armSuppressRemoved() for AbstractSignEditScreenMixin"`
					}
				}
			]
		}
	]
});

window.SKYGUI_DOCS.registerGroup({
	id: "entry-and-mixins",
	title: "Entrypoints, Core Helpers & Mixins",
	pages: [
		{
			id: "SkyGUI",
			kind: "api",
			title: "SkyGUI",
			signature: "public class mc.warden.SkyGUI implements ModInitializer",
			source: "src/main/java/mc/warden/SkyGUI.java",
			summary: "Common Fabric entrypoint defining the canonical mod ID (\"skygui\"), SLF4J logger, and namespaced Identifier factory.",
			fields: [
				{ name: "MOD_ID", type: "String (\"skygui\")", desc: "Canonical Fabric mod namespace." },
				{ name: "LOGGER", type: "Logger", desc: "Shared mod SLF4J logger." }
			],
			methods: [
				{ name: "onInitialize / id", sig: "public static Identifier id(String path)", mods: "static", desc: "Initializes common logging and builds skygui:<path> Identifiers for sprites and assets.", returns: "Identifier" }
			]
		},
		{
			id: "SkyGUIClient",
			kind: "api",
			title: "SkyGUIClient",
			signature: "public class mc.warden.client.SkyGUIClient implements ClientModInitializer",
			source: "src/client/java/mc/warden/client/SkyGUIClient.java",
			summary: "Client initializer bootstrapping SkyGuiConfig, ProfileCache, UpdateChecker, SignSearchBridge, debug dumpers, global ScreenRegistry routes, /skygui commands, and periodic catalog sync.",
			methods: [
				{ name: "onInitializeClient", sig: "public void onInitializeClient()", mods: "override", desc: "Wires listeners, registers /skygui [dump|gallery|debug [true|false]], and ticks catalog syncing once client.player joins." }
			]
		},
		{
			id: "SkyGUIHubDataGenerator",
			kind: "api",
			title: "SkyGUIHubDataGenerator",
			signature: "public class mc.warden.client.SkyGUIHubDataGenerator implements DataGeneratorEntrypoint",
			source: "src/client/java/mc/warden/client/SkyGUIHubDataGenerator.java",
			summary: "Fabric DataGenerator entrypoint hook registered in fabric.mod.json for future resource/data generation.",
			methods: [
				{ name: "onInitializeDataGenerator", sig: "public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator)", mods: "override", desc: "Fabric Loom datagen entrypoint callback." }
			]
		},
		{
			id: "ConfigEntry",
			kind: "api",
			title: "ConfigEntry",
			signature: "abstract class mc.warden.client.config.ConfigEntry",
			source: "src/client/java/mc/warden/client/config/ConfigEntry.java",
			summary: "Package-private UI row model for SkyGuiConfigScreen representing collapsible Section headers and clickable Option toggle rows.",
			methods: [
				{ name: "buildList / totalHeight", sig: "static List<ConfigEntry> buildList(Category selected, String query, Set<String> collapsedSections)", mods: "package-private static", desc: "Filters options across categories on search or builds sectioned entries for the active category tab." },
				{ name: "height / render / onClick", sig: "abstract boolean onClick(Set<String> collapsedSections)", mods: "abstract", desc: "Polymorphic row rendering, click handling, and style cycling." }
			]
		},
		{
			id: "CatalogDatabase",
			kind: "api",
			title: "CatalogDatabase",
			signature: "public final class mc.warden.client.data.CatalogDatabase",
			source: "src/client/java/mc/warden/client/data/CatalogDatabase.java",
			summary: "Classpath JSON loader reading bundled Bazaar and Auction House databases (assets/skygui/catalogs/*.json) generated by scripts/update_catalog_db.py and materializing ItemStacks with CUSTOM_DATA, ITEM_MODEL, PROFILE, and DYED_COLOR components.",
			methods: [
				{ name: "loadResource / parse / materializeStacks", sig: "public static LoadedDatabase loadResource(String resourcePath)", mods: "static", desc: "Parses bundled catalog database JSON into EntryRecord entries and converts them to full ItemStacks.", returns: "LoadedDatabase" }
			]
		},
		{
			id: "BazaarCatalog",
			kind: "api",
			title: "BazaarCatalog",
			signature: "public final class mc.warden.client.data.BazaarCatalog",
			source: "src/client/java/mc/warden/client/data/BazaarCatalog.java",
			summary: "Local database-backed and disk-cached Bazaar product catalog loading assets/skygui/catalogs/bazaar_catalog.json instantaneously with dbVersion cache cleanup and live in-game LORE preservation.",
			fields: [
				{ name: "DATABASE_RESOURCE", type: "String", desc: "assets/skygui/catalogs/bazaar_catalog.json bundled inside the mod JAR." },
				{ name: "INSTANCE", type: "ItemCatalog", desc: "Backed by config/skygui/catalogs/skygui-catalog-cache.json with legacy reversed-name pruning." }
			],
			methods: [
				{ name: "ensureSynced / search / record", sig: "public static List<SearchPopup.Entry> search(String query)", mods: "static", desc: "Loads bundled Bazaar entries into ItemCatalog on registry ready and queries matching stacks." },
				{ name: "formatFallbackProductName / isStaleLegacyApiName", sig: "public static String formatFallbackProductName(String productId)", mods: "static", desc: "Pure-Java converter formatting SHARD_WUMPA -> Wumpa Shard, ESSENCE_WITHER -> Wither Essence, ENCHANTMENT_* -> clean enchant title, *_GEM -> * Gemstone.", returns: "String" }
			]
		},
		{
			id: "AuctionCatalog",
			kind: "api",
			title: "AuctionCatalog",
			signature: "public final class mc.warden.client.data.AuctionCatalog",
			source: "src/client/java/mc/warden/client/data/AuctionCatalog.java",
			summary: "Local database-backed and disk-cached Auction House catalog loading assets/skygui/catalogs/auction_catalog.json instantaneously with skulls, glint, CUSTOM_DATA, ITEM_MODEL, and dyed leather colors.",
			fields: [
				{ name: "DATABASE_RESOURCE", type: "String", desc: "assets/skygui/catalogs/auction_catalog.json bundled inside the mod JAR." },
				{ name: "INSTANCE", type: "ItemCatalog", desc: "Backed by config/skygui/catalogs/skygui-ah-catalog-cache.json." }
			],
			methods: [
				{ name: "ensureSynced / search / record / addRecentSearch / removeRecentSearch", sig: "public static List<SearchPopup.Entry> search(String query)", mods: "static", desc: "Loads bundled Auction House items into ItemCatalog on registry ready with zero startup HTTP latency." }
			]
		},
		{
			id: "ContainerLayoutHelper",
			kind: "api",
			title: "ContainerLayoutHelper",
			signature: "public final class mc.warden.client.gui.core.ContainerLayoutHelper",
			source: "src/client/java/mc/warden/client/gui/core/ContainerLayoutHelper.java",
			summary: "Reusable container slot collection, pagination button classification, utility bar alignment, trimmed grid centering, and Slot.x/y synchronization extracted from SkyGuiScreen.",
			methods: [
				{ name: "isValidActionSlot / collectRange / collectValidSlots / collectBottomRow", sig: "public static List<Integer> collectBottomRow(AbstractContainerMenu menu, int containerSlots)", mods: "static", desc: "Filters usable action slots excluding air, glass panes, and barriers." },
				{ name: "placeUtilitySlots / layoutTrimmedRows / syncMenuSlots", sig: "public static void syncMenuSlots(AbstractContainerMenu menu, SlotLayout layout, int containerSlots, int invYOffset)", mods: "static", desc: "Places utility bars with corner pagination arrows, centers trimmed rows, and syncs container + 36 player inventory slots." }
			]
		},
		{
			id: "SearchPopupController",
			kind: "api",
			title: "SearchPopupController",
			signature: "public final class mc.warden.client.gui.core.SearchPopupController",
			source: "src/client/java/mc/warden/client/gui/core/SearchPopupController.java",
			summary: "Controller encapsulating optional SearchPopup attachment, panel shifting, event forwarding, search-sign slot lookup, and SignSearchBridge query submission.",
			methods: [
				{ name: "attach / computeAdjustedPanelLeft / updateBounds / initWidget / render", sig: "public int computeAdjustedPanelLeft(int screenWidth, int minPanelX)", desc: "Manages docked popup bounds and shifts panel left when open to prevent right-edge clipping." },
				{ name: "handleSearchSignClick / submitSignSearch / findSearchSignSlot / isSearchSignSlot", sig: "public boolean submitSignSearch(...)", desc: "Finds the server Sign slot, closes the popup, queues SignSearchBridge, and clicks the sign button cleanly." }
			]
		},
		{
			id: "SkyGuiDebugOverlay",
			kind: "api",
			title: "SkyGuiDebugOverlay",
			signature: "public final class mc.warden.client.gui.core.SkyGuiDebugOverlay",
			source: "src/client/java/mc/warden/client/gui/core/SkyGuiDebugOverlay.java",
			summary: "Renders and handles clicks for the conditional /skygui debug [D] fixture export button in SkyGuiScreen headers.",
			methods: [
				{ name: "draw / handleClick / buttonX / buttonY", sig: "public static void draw(GuiGraphicsExtractor graphics, Font font, int upperPanelX, int upperPanelWidth, int topPos, int mouseX, int mouseY)", mods: "static", desc: "Draws the 10x10 [D] toggle button only when SkyGuiConfig.isDebugMode() is true and exports menu JSON on click." }
			]
		},
		{
			id: "SlotRenderContext",
			kind: "api",
			title: "SlotRenderContext",
			signature: "public final class mc.warden.client.gui.core.SlotRenderContext",
			source: "src/client/java/mc/warden/client/gui/core/SlotRenderContext.java",
			summary: "Thread-confined render state holding the currently extracting SlotEntry and pose translation so GuiGraphicsExtractorMixin keeps slot icons locked to SkyGUI coordinates.",
			methods: [
				{ name: "begin / end / adjustX / adjustY", sig: "public static int adjustX(GuiGraphicsExtractor graphics, int fallbackX)", mods: "static", desc: "Pushes active SlotEntry pose context before super.extractSlot and computes pinned screen/matrix coordinates." }
			]
		},
		{
			id: "ContainerScreenMixin",
			kind: "api",
			title: "ContainerScreenMixin",
			signature: "@Mixin(ContainerScreen.class) public abstract class mc.warden.client.mixin.ContainerScreenMixin",
			source: "src/client/java/mc/warden/client/mixin/ContainerScreenMixin.java",
			summary: "Redirects vanilla generic_54.png background blits inside ContainerScreen.extractBackground to no-ops when rendering any SkyGuiScreen subclass.",
			methods: [
				{ name: "skygui$skipVanillaChestBackground", sig: "private void skygui$skipVanillaChestBackground(...)", mods: "@Redirect", desc: "Prevents vanilla double-chest background overlap behind custom SkyGUI layouts." }
			]
		},
		{
			id: "GuiGraphicsExtractorMixin",
			kind: "api",
			title: "GuiGraphicsExtractorMixin",
			signature: "@Mixin(value = GuiGraphicsExtractor.class, priority = 2000) public abstract class mc.warden.client.mixin.GuiGraphicsExtractorMixin",
			source: "src/client/java/mc/warden/client/mixin/GuiGraphicsExtractorMixin.java",
			summary: "High-priority Mixin modifying x/y arguments on item() and itemDecorations() using SlotRenderContext/SkyGuiScreen so custom pack slot offsets (e.g. Catharsis) stay pinned inside SkyGUI slots.",
			methods: [
				{ name: "skygui$pinItemX / skygui$pinItemY / skygui$pinDecorationsX / skygui$pinDecorationsY", sig: "private int skygui$pinItemX(int x)", mods: "@ModifyVariable", desc: "Pins rendered ItemStack and count/bar overlay coordinates back to the active SlotLayout entry." }
			]
		},
		{
			id: "InventoryScreenMixin",
			kind: "api",
			title: "InventoryScreenMixin",
			signature: "@Mixin(InventoryScreen.class) public abstract class mc.warden.client.mixin.InventoryScreenMixin",
			source: "src/client/java/mc/warden/client/mixin/InventoryScreenMixin.java",
			summary: "Tail-injects into InventoryScreen.extractRenderState to draw SkyGUI's cached Equipment column and Active Pet badge via InventoryOverlayHelper.",
			methods: [
				{ name: "skygui$renderEquipmentAndPet", sig: "private void skygui$renderEquipmentAndPet(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci)", mods: "@Inject(TAIL)", desc: "Draws interactive equipment & pet slots beside the player preview." }
			]
		},
		{
			id: "AbstractRecipeBookScreenMixin",
			kind: "api",
			title: "AbstractRecipeBookScreenMixin",
			signature: "@Mixin(AbstractRecipeBookScreen.class) public abstract class mc.warden.client.mixin.AbstractRecipeBookScreenMixin",
			source: "src/client/java/mc/warden/client/mixin/AbstractRecipeBookScreenMixin.java",
			summary: "Head-injects into AbstractRecipeBookScreen.mouseClicked to route Equipment/Pet overlay clicks on InventoryScreen through InventoryOverlayHelper.",
			methods: [
				{ name: "skygui$handleInventoryOverlayClick", sig: "private void skygui$handleInventoryOverlayClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir)", mods: "@Inject(HEAD)", desc: "Consumes click and sends /equipment or /pets when an overlay slot is clicked." }
			]
		},
		{
			id: "AbstractSignEditScreenMixin",
			kind: "api",
			title: "AbstractSignEditScreenMixin",
			signature: "@Mixin(AbstractSignEditScreen.class) public class mc.warden.client.mixin.AbstractSignEditScreenMixin",
			source: "src/client/java/mc/warden/client/mixin/AbstractSignEditScreenMixin.java",
			summary: "Cancels AbstractSignEditScreen.removed when SignSearchBridge already sent a synthetic ServerboundSignUpdatePacket so Hypixel does not receive duplicate packets.",
			methods: [
				{ name: "skygui$suppressRemovedPacket", sig: "private void skygui$suppressRemovedPacket(CallbackInfo ci)", mods: "@Inject(HEAD)", desc: "Prevents duplicate sign packet submission during automated search." }
			]
		},
		{
			id: "SoundManagerMixin",
			kind: "api",
			title: "SoundManagerMixin",
			signature: "@Mixin(SoundManager.class) public class mc.warden.client.mixin.SoundManagerMixin",
			source: "src/client/java/mc/warden/client/mixin/SoundManagerMixin.java",
			summary: "Silences UI_BUTTON_CLICK playback when SoundSuppressor arms a temporary window during server-backed PerkTreeScreen scrolling.",
			methods: [
				{ name: "skygui$suppressScrollButtonClick", sig: "private void skygui$suppressScrollButtonClick(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir)", mods: "@Inject(HEAD)", desc: "Lets custom amethyst scroll chimes replace repetitive UI click sounds cleanly." }
			]
		}
	]
});
