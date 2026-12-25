/* SkyGUI V2 Documentation — Widgets, Drawing, Routing, Config, Debug, Data & Mixins */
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
			summary: "Stateless 2D rendering helper centralizing 9-sliced panel backgrounds, resource-pack-aware bevel dividers, vanilla station chrome, recessed slots, raised buttons, toggle switches, scrollbars, optional skygui:* sprites, and side tabs.",
			fields: [
				{ name: "COLOR_SLOT_HOVER / COLOR_ENCHANTED_OUTLINE", type: "int (0x80FFFFFF / 0xFFFFFFFF)", desc: "Hover tint and white milestone unlock border color." },
				{ name: "CONTAINER_TEXTURE / CRAFTING_TEXTURE / ANVIL_TEXTURE / BREWING_STAND_SPRITE", type: "Identifier", desc: "Vanilla container textures for resource-pack-safe blitting." }
			],
			methods: [
				{ name: "drawPanelBackground / drawPlayerInventoryBackground", sig: "public static void drawPanelBackground(GuiGraphicsExtractor graphics, int x, int y, int w, int h)", mods: "static", desc: "Draws a clean 9-sliced upper window frame and aligned 83px player inventory chrome from generic_54.png.", returns: "void" },
				{ name: "drawHorizontalDivider", sig: "public static void drawHorizontalDivider(GuiGraphicsExtractor graphics, int x, int y, int width)", mods: "static", desc: "Draws a 2px etched divider sampled from generic_54.png slot bevel rows (v=17 and v=34) so light, dark, and custom resource packs match automatically.", returns: "void" },
				{ name: "drawCraftingTableTop / drawAnvilTop / drawBrewingTop / drawBrewingProgress / drawRecipeBookButton", sig: "public static void drawBrewingProgress(GuiGraphicsExtractor graphics, int panelX, int panelY, int arrowHeight, int bubbleHeight)", mods: "static", desc: "Draws vanilla Crafting, Anvil, Brewing Stand textures, animated brew arrow/bubbles, and Recipe Book button.", returns: "void" },
				{ name: "drawRecessedBox / drawRaisedButton / drawToggleSwitch", sig: "public static void drawRaisedButton(GuiGraphicsExtractor graphics, int x, int y, int w, int h, boolean hovered)", mods: "static", desc: "Draws 9-sliced recessed boxes from generic_54.png, widget/button[_highlighted] plates, and compact toggle pills.", returns: "void" },
				{ name: "drawSlotHighlightBack / drawSlotHighlightFront / drawSlotPlaceholder / drawSlotPlaceholderItem", sig: "public static void drawSlotPlaceholderItem(GuiGraphicsExtractor graphics, ItemStack stack, int itemX, int itemY)", mods: "static", desc: "Draws vanilla slot highlight sprites, empty-slot sprite outlines, or dimmed placeholder stacks.", returns: "void" },
				{ name: "drawSlimScrollbar / drawHorizontalSlimScrollbar", sig: "public static void drawSlimScrollbar(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int scrollOffset, int maxScroll, int visibleCount, int totalCount)", mods: "static", desc: "Draws vertical or horizontal scrollbars using widget/scroller_background and widget/scroller.", returns: "void" },
				{ name: "drawScaledText / drawCenteredScaledText / drawScaledItem", sig: "public static void drawScaledText(GuiGraphicsExtractor graphics, Font font, String text, float x, float y, float scale, int color, boolean shadow)", mods: "static", desc: "Draws scaled typography (String or FormattedCharSequence) and scaled ItemStacks cleanly.", returns: "void" },
				{ name: "hasGuiSprite / drawOptionalSprite / drawColoredNode / drawSideTab", sig: "public static void drawSideTab(GuiGraphicsExtractor graphics, int x, int y, int w, int h, boolean leftSide, boolean selected, ItemStack icon)", mods: "static", desc: "Probes optional skygui:* sprites, draws track node badges, and draws left/right side tabs.", returns: "void" }
			]
		},

		{
			id: "SlotItemHelper",
			kind: "api",
			title: "SlotItemHelper",
			signature: "public final class mc.warden.client.gui.base.draw.SlotItemHelper",
			source: "src/client/java/mc/warden/client/gui/base/draw/SlotItemHelper.java",
			summary: "ItemStack inspection helpers backed by MenuTextParsers, providing glass pane classification, placeholder sprite identifiers, explicit enchantment/glint checks, and lore helpers.",
			fields: [
				{ name: "HELD_ITEM_PLACEHOLDER", type: "Identifier (container/slot/sword)", desc: "Held item slot silhouette on StatsEquipmentScreen." },
				{ name: "ARMOR_PLACEHOLDERS / EQUIPMENT_PLACEHOLDERS", type: "Identifier[4]", desc: "Vanilla helmet..boots silhouettes and skygui:container/slot/{necklace,cloak,belt,gloves} sprites." }
			],
			methods: [
				{ name: "itemPath / isGlassPane / isFillerPane", sig: "public static boolean isFillerPane(ItemStack stack)", mods: "static", desc: "Identifies stained/clear glass panes and gray/black/light_gray/clear filler panes.", returns: "boolean" },
				{ name: "isExplicitlyEnchanted", sig: "public static boolean isExplicitlyEnchanted(ItemStack stack)", mods: "static", desc: "Detects ENCHANTMENT_GLINT_OVERRIDE, non-empty ENCHANTMENTS, or glint without false positives on naturally-foil vanilla items (enchanted_book, written_book, nether_star, experience_bottle, enchanted_golden_apple, end_crystal, debug_stick).", returns: "boolean" },
				{ name: "parseLorePercent / hasLoreContaining / extractLevel / parseRoman / stripLevelPrefix", sig: "public static float parseLorePercent(ItemStack stack)", mods: "static", desc: "Extracts lore percentages, case-insensitive lore needles, Roman/Arabic levels, and [Lvl N] prefixes.", returns: "float" }
			]
		},

		{
			id: "SlimScrollbar",
			kind: "api",
			title: "SlimScrollbar",
			signature: "public final class mc.warden.client.gui.base.widgets.SlimScrollbar",
			source: "src/client/java/mc/warden/client/gui/base/widgets/SlimScrollbar.java",
			summary: "Stateful vertical/horizontal scrollbar tracker managing offset clamping, pointer hit/drag math, and proportional rendering via GuiDrawer.",
			parameters: [{ name: "horizontal", type: "boolean", desc: "False for vertical scrollbars; true for horizontal." }],
			methods: [
				{ name: "offset / setOffset / clamp / scrollBy", sig: "public void scrollBy(int delta, int maxScroll)", desc: "Updates and clamps offset to [0, Math.max(0, maxScroll)].", returns: "void" },
				{ name: "handleMouseDown / handleMouseDrag / handleMouseUp / render", sig: "public boolean handleMouseDown(double mx, double my, int x, int y, int w, int h, int maxScroll)", desc: "Handles track clicks, thumb dragging, and conditional rendering when maxScroll > 0.", returns: "boolean" }
			]
		},

		{
			id: "SearchPopup",
			kind: "api",
			title: "SearchPopup",
			signature: "public final class mc.warden.client.gui.base.widgets.SearchPopup",
			source: "src/client/java/mc/warden/client/gui/base/widgets/SearchPopup.java",
			summary: "Floating autocomplete search popup docked alongside SearchGridScreen, BrowserScreen, and StorageBagScreen (Accessory Bag).",
			fields: [
				{ name: "Entry (record)", type: "(String name, ItemStack icon)", desc: "Result row icon + display label." },
				{ name: "DEFAULT_WIDTH / DEFAULT_HEIGHT / GAP", type: "int (132 / 148 / 2)", desc: "Default popup frame dimensions and separation gap." }
			],
			methods: [
				{ name: "isOpen / setOpen / toggle / init / updateBounds / refreshResults / render / mouseClicked / mouseReleased / mouseDragged / mouseScrolled / keyPressed", sig: "public void setOpen(Screen owner, boolean open)", desc: "Manages popup visibility, EditBox lifecycle, 6-row virtual scrolling, recent search deletion, and click/Enter submission.", returns: "void" }
			]
		},

		{
			id: "NumberInputScreen",
			kind: "api",
			title: "NumberInputScreen",
			signature: "public class mc.warden.client.gui.base.widgets.NumberInputScreen extends Screen",
			source: "src/client/java/mc/warden/client/gui/base/widgets/NumberInputScreen.java",
			inherits: ["Screen", "NumberInputScreen"],
			summary: "Compact prompt replacing vanilla sign editing for Hypixel quantity, price, and search prompts with live MathEvaluator previews, preset amount chips (1, 64, 160, 512, 1024), and clipboard chip.",
			methods: [
				{ name: "textSearch", sig: "public static NumberInputScreen textSearch(String prompt, Consumer<String> onSubmit)", mods: "static", desc: "Creates a compact 44px-tall text search modal without numeric amount presets.", returns: "NumberInputScreen" }
			]
		},

		{
			id: "SideTab",
			kind: "api",
			title: "SideTab",
			signature: "public record mc.warden.client.gui.base.widgets.SideTab(String id, ItemStack icon, Component label, List<String> keywords)",
			source: "src/client/java/mc/warden/client/gui/base/widgets/SideTab.java",
			summary: "Immutable side tab descriptor storing an ID, icon stack, label Component, and lowercase title-matching keywords.",
			methods: [
				{ name: "matches", sig: "public boolean matches(String text)", desc: "Returns true if any keyword appears in lowercased text.", returns: "boolean" }
			]
		}
	]
});

window.SKYGUI_DOCS.registerGroup({
	id: "routing-config",
	title: "Routing, Config & Testing",
	pages: [
		{
			id: "ScreenRegistry",
			kind: "api",
			title: "ScreenRegistry",
			signature: "public final class mc.warden.client.gui.ScreenRegistry",
			source: "src/client/java/mc/warden/client/gui/ScreenRegistry.java",
			summary: "Priority screen router managing exclusions, EXACT / PATTERN / SCOPED_FLOW / FALLBACK tiers, ScopeBehavior transitions, session resets, fixture instantiation, and crash-safe vanilla fallback.",
			fields: [
				{ name: "MatchType (enum)", type: "EXCLUDED, EXACT, PATTERN, SCOPED_FLOW, FALLBACK", desc: "Strict routing resolution precedence." },
				{ name: "ScopeBehavior (enum)", type: "CLEAR, ENTER, PRESERVE", desc: "Explicit scope lifecycle replacing legacy sticky boolean flags." },
				{ name: "Resolution (record)", type: "(String routeId, MatchType matchType, ScreenFactory factory, ScopeBehavior scopeBehavior)", desc: "Resolved route match with helper opensScope()." }
			],
			methods: [
				{ name: "createWithDefaultExclusions / setGlobal / isGlobalInFlow / createGlobalForFixture", sig: "public static ScreenRegistry createWithDefaultExclusions()", mods: "static", desc: "Creates a registry preconfigured to exclude chocolate, fast travel, travel, and warp menus.", returns: "ScreenRegistry" },
				{ name: "exclude / exact / pattern / scopedFlow / fallback / onSessionReset", sig: "public ScreenRegistry exact(String id, String exactTitle, ScreenFactory factory, BooleanSupplier enabled, ScopeBehavior scopeBehavior)", desc: "Fluent registration methods for every priority tier.", returns: "ScreenRegistry" },
				{ name: "resolve / normalizeTitle / nextScope", sig: "public Resolution resolve(String rawTitle, AbstractContainerMenu menu, String currentScopeId)", desc: "Resolves routes in deterministic priority order while blocking disabled registered routes from falling through to FALLBACK.", returns: "Resolution" },
				{ name: "fallbackToVanilla / attachToFabric", sig: "public static void fallbackToVanilla(Minecraft client, AbstractContainerMenu menu, Component title, String screenName, Throwable error)", mods: "static", desc: "Hooks Fabric BEFORE_INIT, AFTER_INIT, and END_CLIENT_TICK, and safely reverts to vanilla ContainerScreen if a custom screen throws.", returns: "void" }
			]
		},

		{
			id: "ScreenDefinitions",
			kind: "api",
			title: "ScreenDefinitions",
			signature: "public final class mc.warden.client.gui.ScreenDefinitions",
			source: "src/client/java/mc/warden/client/gui/ScreenDefinitions.java",
			summary: "Single declarative manifest registering all 20+ SkyGUI V2 templates, custom screens, scoped flows, and lowest-priority UniversalScreen / RecipeViewScreen fallbacks.",
			methods: [
				{ name: "registerAll", sig: "public static void registerAll(ScreenRegistry registry)", mods: "static", desc: "Registers session reset hooks (LoadoutsScreen::clearEditedTitle), exact/pattern/scoped routes, and structural fallbacks.", returns: "void" }
			]
		},

		{
			id: "SignSearchBridge",
			kind: "api",
			title: "SignSearchBridge",
			signature: "public final class mc.warden.client.gui.core.SignSearchBridge",
			source: "src/client/java/mc/warden/client/gui/core/SignSearchBridge.java",
			summary: "Bridges server-opened AbstractSignEditScreens to SearchPopup autocomplete queries and NumberInputScreen modals, suppressing duplicate remove-screen packets via AbstractSignEditScreenMixin.",
			methods: [
				{ name: "register / queueSearch / hasPendingSearch / consumeSuppressRemoved / tick / clearAwaitingResult", sig: "public static void queueSearch(String query)", mods: "static", desc: "Manages queued sign search submission and modal replacement.", returns: "void" }
			]
		},

		{
			id: "SoundSuppressor",
			kind: "api",
			title: "SoundSuppressor",
			signature: "public final class mc.warden.client.gui.core.SoundSuppressor",
			source: "src/client/java/mc/warden/client/gui/core/SoundSuppressor.java",
			summary: "Timed one-shot click/button sound suppressor used by SoundManagerMixin and PerkTreeScreen during HotM/HotF scroll paging.",
			methods: [
				{ name: "suppressNextClick / shouldSuppress", sig: "public static void suppressNextClick(long durationMs)", mods: "static", desc: "Arms or consumes suppression of the next matching click/button SoundInstance.", returns: "void" }
			]
		},

		{
			id: "SkyGuiConfig",
			kind: "api",
			title: "SkyGuiConfig",
			signature: "public final class mc.warden.client.config.SkyGuiConfig",
			source: "src/client/java/mc/warden/client/config/SkyGuiConfig.java",
			summary: "Categorized configuration manager storing per-screen GuiStyle (STYLED / VANILLA) and debugMode in config/skygui/config.json (auto-migrating legacy config/skygui.json).",
			fields: [
				{ name: "MOD_NAME / MOD_VERSION", type: "String (\"SkyGUI\" / metadata or \"0.0.4\")", desc: "Dynamic version resolved from Fabric mod container metadata." },
				{ name: "Category (enum)", type: "GENERAL, PROFILE_GEAR, PROGRESSION, MINING, FORAGING, ECONOMY_SHOPS, STATIONS_UTILITIES", desc: "7 UI categories shown in SkyGuiConfigScreen." },
				{ name: "ScreenOption (enum)", type: "31 screen/HUD options", desc: "Includes SKYBLOCK_MENU, UNIVERSAL_MENUS, SIMPLE_MENUS, INVENTORY_EQUIPMENT, INVENTORY_PET, STATS_EQUIPMENT, STATS_BREAKDOWN, ACTIVE_EFFECTS, LOADOUTS, ARMORSETS, SKILLS, SKILL_DETAIL, LEVELING, PETS, BESTIARY, HOTM, FORGE, HOTF, BAZAAR, AUCTION, BANK, NPC_SHOPS, CRAFT_ITEM, ANVIL, BREWING_STAND, ENCHANT_ITEM, EXPERIMENTATION, RECIPE_BOOK, BAGS, MINION, CALENDAR." }
			],
			methods: [
				{ name: "getStyle / isStyled / setStyle / isCategoryAllStyled / setCategoryStyle", sig: "public static boolean isStyled(ScreenOption option)", mods: "static", desc: "Reads or updates screen styles and saves JSON cleanly.", returns: "boolean" },
				{ name: "isDebugMode / setDebugMode / toggleDebugMode", sig: "public static boolean toggleDebugMode()", mods: "static", desc: "Controls visibility of the [D] Copy Debug Info header button toggled by /skygui debug.", returns: "boolean" },
				{ name: "load / save", sig: "public static void load()", mods: "static", desc: "Safely loads and writes config/skygui/config.json (no-op when headless FabricLoader is absent).", returns: "void" }
			]
		},

		{
			id: "SkyGuiConfigScreen",
			kind: "api",
			title: "SkyGuiConfigScreen",
			signature: "public class mc.warden.client.config.SkyGuiConfigScreen extends Screen",
			source: "src/client/java/mc/warden/client/config/SkyGuiConfigScreen.java",
			inherits: ["Screen", "SkyGuiConfigScreen"],
			summary: "Categorized configuration GUI opened by /skygui with sidebar category tabs, search EditBox, collapsible sections (ConfigEntry), bulk Enable All / Set Vanilla button, and SlimScrollbar.",
			parameters: [{ name: "parent", type: "Screen", desc: "Parent screen restored on Done / ESC." }],
			methods: [
				{ name: "init / extractRenderState / mouseClicked / mouseDragged / mouseReleased / mouseScrolled / keyPressed / onClose", sig: "public SkyGuiConfigScreen(Screen parent)", desc: "Interactive config lifecycle managing search filtering, category switching, and section collapsing." }
			]
		},

		{
			id: "MenuFixtureDumper",
			kind: "api",
			title: "MenuFixtureDumper",
			signature: "public final class mc.warden.client.debug.MenuFixtureDumper",
			source: "src/client/java/mc/warden/client/debug/MenuFixtureDumper.java",
			summary: "Records real chest menus (title, containerSize, slot ids, names, counts, scrubbed lore) to config/skygui/dumps/*.json or clipboard via /skygui dump and the [D] debug button.",
			fields: [
				{ name: "LoadedFixture (record)", type: "(Path path, String title, int containerSize, ChestMenu menu)", desc: "In-memory ChestMenu fixture reconstructed from JSON for offline testing." }
			],
			methods: [
				{ name: "registerListeners / buildJson / dumpMenu / dumpLastMenu / copyToClipboard / loadAllFixtures / getDumpsDir", sig: "public static void copyToClipboard(Minecraft client, AbstractContainerMenu menu, Component title)", mods: "static", desc: "Captures snapshots, scrubs player usernames, writes JSON fixtures, or loads them back as ChestMenus.", returns: "void" }
			]
		},

		{
			id: "MenuGalleryManager",
			kind: "api",
			title: "MenuGalleryManager",
			signature: "public final class mc.warden.client.debug.MenuGalleryManager",
			source: "src/client/java/mc/warden/client/debug/MenuGalleryManager.java",
			summary: "Offline visual fixture browser launched via /skygui gallery allowing Left/Right or P/N cycling across all saved JSON menu fixtures through ScreenRegistry.",
			methods: [
				{ name: "registerListeners / openGallery / isActive", sig: "public static void openGallery(Minecraft client)", mods: "static", desc: "Loads saved fixtures and opens each mapped screen offline without connecting to Hypixel.", returns: "void" }
			]
		}
	]
});

window.SKYGUI_DOCS.registerGroup({
	id: "data-mixins",
	title: "Data, Persistence & Mixins",
	pages: [
		{
			id: "MenuTextParsers",
			kind: "api",
			title: "MenuTextParsers",
			signature: "public final class mc.warden.client.data.MenuTextParsers",
			source: "src/client/java/mc/warden/client/data/MenuTextParsers.java",
			summary: "Pure-Java text and lore parser library shared across screens and fuzz-tested headlessly in JUnit.",
			methods: [
				{ name: "parseRoman / extractLevel / stripLevelPrefix", sig: "public static int extractLevel(String hoverName)", mods: "static", desc: "Extracts Arabic or Roman levels and strips [Lvl N] prefixes.", returns: "int" },
				{ name: "parsePercent / findTimerToken / parseDurationSeconds", sig: "public static long parseDurationSeconds(String text)", mods: "static", desc: "Parses lore progress percentages (0..1 or -1F), timer strings (2m 30s / 01:20), and duration tokens (d/h/m/s).", returns: "long" },
				{ name: "cleanLoadoutName / sanitizeKey", sig: "public static String sanitizeKey(String rawName)", mods: "static", desc: "Strips Loadout: prefixes and (Equipped)/(Selected)/(Active) suffixes into safe filename keys.", returns: "String" }
			]
		},

		{
			id: "ItemCatalog",
			kind: "api",
			title: "ItemCatalog (BazaarCatalog & AuctionCatalog)",
			signature: "public final class mc.warden.client.data.ItemCatalog",
			source: "src/client/java/mc/warden/client/data/ItemCatalog.java",
			summary: "Disk-backed autocomplete catalog and recent-search store persisted under config/skygui/catalogs/ (with BazaarCatalog and AuctionCatalog instances synced from Hypixel v2 API).",
			methods: [
				{ name: "seed / mergeAll / record / addRecentSearch / removeRecentSearch / getRecentSearches / search", sig: "public List<SearchPopup.Entry> search(String query)", desc: "Prefix-first + substring filtered search returning matching items or recent searches.", returns: "List<SearchPopup.Entry>" }
			]
		},

		{
			id: "SkyblockApiClient",
			kind: "api",
			title: "SkyblockApiClient",
			signature: "public final class mc.warden.client.data.SkyblockApiClient",
			source: "src/client/java/mc/warden/client/data/SkyblockApiClient.java",
			summary: "Async HTTP client fetching Hypixel SkyBlock v2 item definitions and Bazaar products with legacy 1.8 material name mapping.",
			fields: [
				{ name: "ITEMS_ENDPOINT / BAZAAR_ENDPOINT", type: "String", desc: "https://api.hypixel.net/v2/resources/skyblock/items and .../bazaar." }
			],
			methods: [
				{ name: "fetchItems / fetchJsonAsync / formatId", sig: "public static CompletableFuture<Map<String, SkyblockItem>> fetchItems()", mods: "static", desc: "Lazily fetches and caches Hypixel item definitions off the render thread.", returns: "CompletableFuture<Map<String, SkyblockItem>>" }
			]
		},

		{
			id: "LoadoutStorage",
			kind: "api",
			title: "LoadoutStorage",
			signature: "public final class mc.warden.client.data.LoadoutStorage",
			source: "src/client/java/mc/warden/client/data/LoadoutStorage.java",
			summary: "Player/slot/name-scoped JSON cache (formatVersion = 3) stored under config/skygui/loadouts/ caching the 13 preview slots per Loadout card via ItemJsonCodec.",
			fields: [
				{ name: "SLOT_COUNT / LoadoutSnapshot (record)", type: "int (13) / (String key, String name, ItemStack[] items)", desc: "Cached 13-slot snapshot." }
			],
			methods: [
				{ name: "sanitizeKey / cleanDisplayName / getByKey / syncIfChanged", sig: "public static void syncIfChanged(String key, String rawName, ItemStack[] liveItems)", mods: "static", desc: "Persists loadout snapshots on disk whenever slot items or display names change.", returns: "void" }
			]
		},

		{
			id: "ProfileCache",
			kind: "api",
			title: "ProfileCache",
			signature: "public final class mc.warden.client.data.ProfileCache",
			source: "src/client/java/mc/warden/client/data/ProfileCache.java",
			summary: "Disk-backed Equipment (4 slots) and Active/Known Pet cache persisted in config/skygui/profile-cache.json, synced via chat events, StatsEquipmentScreen, ArmorSetsScreen, and END_CLIENT_TICK Pets menu scans.",
			methods: [
				{ name: "registerListeners / setEquipment / getEquipment / setActivePet / getActivePet", sig: "public static ItemStack getActivePet()", mods: "static", desc: "Tracks summoned/autopet chat announcements and Pets chest menus.", returns: "ItemStack" },
				{ name: "isOwnPetsMenuTitle / normalizePetKey / hasRealPetIcon", sig: "public static String normalizePetKey(String rawName)", mods: "static", desc: "Normalizes pet names across § codes, [Lvl N], and cosmetic stars while ignoring Offer Pets and player-inspected pet menus.", returns: "String" }
			]
		},

		{
			id: "ItemJsonCodec",
			kind: "api",
			title: "ItemJsonCodec",
			signature: "public final class mc.warden.client.data.ItemJsonCodec",
			source: "src/client/java/mc/warden/client/data/ItemJsonCodec.java",
			summary: "Registry-backed ItemStack Codec JSON serializer preserving custom names, lore, skulls, components, and glint across restarts.",
			methods: [
				{ name: "isRegistryReady / encode / decode / encodeArray / decodeArray", sig: "public static JsonArray encodeArray(ItemStack[] items)", mods: "static", desc: "Serializes/deserializes ItemStacks via ItemStack.CODEC using client.level.registryAccess().", returns: "JsonArray" }
			]
		},

		{
			id: "MathEvaluator",
			kind: "api",
			title: "MathEvaluator",
			signature: "public final class mc.warden.client.data.MathEvaluator",
			source: "src/client/java/mc/warden/client/data/MathEvaluator.java",
			summary: "Pure-Java arithmetic expression parser supporting +, -, *, /, parentheses, and k/m/b suffixes for NumberInputScreen.",
			methods: [
				{ name: "evaluate / hasOperator", sig: "public static String evaluate(String raw)", mods: "static", desc: "Evaluates math expressions safely with 4-decimal rounding or returns null on invalid syntax / division by zero.", returns: "String" }
			]
		},

		{
			id: "UpdateChecker",
			kind: "api",
			title: "UpdateChecker",
			signature: "public final class mc.warden.client.data.UpdateChecker",
			source: "src/client/java/mc/warden/client/data/UpdateChecker.java",
			summary: "Queries GitHub Releases (Ward3n7/SkyGUI) asynchronously once per session and sends a clickable chat notification when joining Hypixel on an older mod version.",
			fields: [
				{ name: "GITHUB_API_LATEST / RELEASES_PAGE_URL / ReleaseInfo (record)", type: "String / (String version, String htmlUrl)", desc: "Release metadata endpoints and record." }
			],
			methods: [
				{ name: "register / parseLatestRelease / normalizeVersionTag / isNewerVersion / isHypixelAddress", sig: "public static boolean isNewerVersion(String currentRaw, String latestRaw)", mods: "static", desc: "Compares normalized versions (handling skygui-/v prefixes and pre-release tags) and detects *.hypixel.net server addresses.", returns: "boolean" }
			]
		},

		{
			id: "SkyGUIMixins",
			kind: "api",
			title: "Client Mixins",
			signature: "package mc.warden.client.mixin (skygui.client.mixins.json)",
			source: "src/client/resources/skygui.client.mixins.json",
			summary: "Minimal set of client mixins enabling custom SkyGUI panel chrome, resource-pack slot pinning, inventory HUD rendering, sign replacement, and scroll sound muting.",
			fields: [
				{ name: "ContainerScreenMixin", type: "@Redirect on extractBackground blit", desc: "Skips vanilla generic_54.png blit only on SkyGuiScreen instances." },
				{ name: "GuiGraphicsExtractorMixin (priority 2000)", type: "@ModifyVariable on item / itemDecorations", desc: "Pins active SkyGuiScreen slot (x, y) coordinates to SlotLayout while keeping Catharsis/CIT slot textures." },
				{ name: "InventoryScreenMixin & AbstractRecipeBookScreenMixin", type: "@Inject on extractRenderState / mouseClicked", desc: "Draws and handles clicks for Equipment & Active Pet overlays inside vanilla InventoryScreen." },
				{ name: "AbstractSignEditScreenMixin", type: "@Inject on removed", desc: "Cancels duplicate sign update packets when SignSearchBridge or NumberInputScreen handles input." },
				{ name: "SoundManagerMixin", type: "@Inject on play", desc: "Mutes server click/button sounds when SoundSuppressor is armed during PerkTreeScreen scrolling." }
			]
		}
	]
});
