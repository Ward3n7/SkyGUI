/* SkyGUI V2 Documentation — Config-Driven Template Screens (6 templates) */
window.SKYGUI_DOCS.registerGroup({
	id: "template-screens",
	title: "Template Screen Classes",
	pages: [
		{
			id: "SimpleGridScreen",
			kind: "api",
			title: "SimpleGridScreen",
			signature: "public class mc.warden.client.gui.templates.SimpleGridScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/templates/SimpleGridScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "SimpleGridScreen"],
			layoutSummary: "Declarative Spec driving either centered trimmed rows (Spec.trimmed()) or exact 9xN grid positions (Spec.originalGrid()), with configurable utility bar, interior panes, input slots, and explicit button slots.",
			summary: "Config-driven V2 template for clean grid sub-menus, Confirm Process, Offer Pets, and SkyBlock Achievements without extra subclasses.",
			parameters: [
				{ name: "menu / playerInventory / title", type: "AbstractContainerMenu / Inventory / Component", desc: "Standard container screen arguments." },
				{ name: "spec", type: "SimpleGridScreen.Spec", desc: "Immutable layout configuration record." }
			],
			fields: [
				{ name: "Spec (record)", type: "(boolean useUtilityBar, boolean preserveOriginalGrid, boolean hideOnlyFillerPanes, boolean keepInteriorPanes, Set<Integer> inputSlots, Set<Integer> buttonSlots)", desc: "Factories: Spec.trimmed(), Spec.originalGrid(); withers: withUtilityBar(), withKeepInteriorPanes(), withInputSlots(), withButtonSlots()." }
			],
			examples: [
				{
					caption: "Declarative registration in ScreenDefinitions (Offer Pets with slot 13 kept interactive):",
					code:
`SimpleGridScreen.Spec offerPetsSpec = SimpleGridScreen.Spec.originalGrid().withInputSlots(13);
registry.exact(
    "offer_pets",
    "offer pets",
    (m, inv, t) -> new SimpleGridScreen(m, inv, t, offerPetsSpec),
    () -> SkyGuiConfig.isStyled(ScreenOption.NPC_SHOPS)
);`
				}
			],
			methods: [
				{ name: "computeRows", sig: "public static int computeRows(AbstractContainerMenu menu, boolean useUtilityBar)", mods: "static", desc: "Computes 1..5 content rows when reserving a bottom utility row, or 1..6 otherwise.", returns: "int" },
				{ name: "matchesSimpleMenu", sig: "public static boolean matchesSimpleMenu(String lowerTitle)", mods: "static", desc: "Matches Achievements, Challenge Achievements, Collections, Rewards, Crafted Minions, Quests, Emblems, Ways to Level Up, Your Bags, and inspected player overview menus.", returns: "boolean" }
			]
		},

		{
			id: "CardScreen",
			kind: "api",
			title: "CardScreen",
			signature: "public class mc.warden.client.gui.templates.CardScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/templates/CardScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "CardScreen"],
			layoutSummary: "Fixed 5-row height + utility bar rendering 2-column scrollable 74x20 raised cards, SlimScrollbar, two-line scaled text, and optional progress fill bar.",
			summary: "Config-driven V2 template replacing StatsBreakdownScreen, ActiveEffectsScreen, and SkillsScreen through CardScreen.Spec records.",
			fields: [
				{ name: "DEFAULT_CARD_COLS / CARD_W / CARD_H / CARD_GAP / DEFAULT_VISIBLE_ROWS", type: "int (2 / 74 / 20 / 2 / 4)", desc: "Default 2x4 card viewport geometry." },
				{ name: "SCROLLBAR_W / SCROLLBAR_GAP / TEXT_SCALE", type: "int / int / float (6 / 3 / 0.72F)", desc: "Scrollbar size and scaled card label typography." },
				{ name: "NAME_TEXT_COLOR / VALUE_TEXT_COLOR", type: "int (0xFFD0D0D0 / 0xFFFFFFFF)", desc: "Primary and secondary text colors inside cards." },
				{ name: "Spec (record)", type: "(List<Integer> cardSlots, boolean includeTopRowUtility, int cardCols, int visibleRows, Function<ItemStack, String[]> textSplitter, ProgressExtractor progressExtractor)", desc: "Factories/withers: Spec.defaults(), withCardSlots(), withTopRowUtility(), withGrid(), withTextSplitter(), withProgress()." }
			],
			examples: [
				{
					caption: "Skills cards configured declaratively in ScreenDefinitions:",
					code:
`CardScreen.Spec skillsCardSpec = CardScreen.Spec.defaults()
    .withTopRowUtility(true)
    .withTextSplitter(CardScreen::splitLastWord)
    .withProgress(stack -> SlotItemHelper.hasLoreContaining(stack, "max skill level")
        ? 1.0F : SlotItemHelper.parseLorePercent(stack));`
				}
			],
			methods: [
				{ name: "defaultSplitText / splitLastWord", sig: "public static String[] defaultSplitText(ItemStack stack)", mods: "static", desc: "Splits card hover names into [title, trailingValue] for numeric/signed values or unconditionally on the final space.", returns: "String[]" },
				{ name: "mouseScrolled / mouseDragged / mouseReleased", sig: "public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)", mods: "override", desc: "Scrolls card rows via SlimScrollbar and dispatches clicks to underlying server card slots.", returns: "boolean" }
			]
		},

		{
			id: "SearchGridScreen",
			kind: "api",
			title: "SearchGridScreen",
			signature: "public class mc.warden.client.gui.templates.SearchGridScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/templates/SearchGridScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "SearchGridScreen"],
			layoutSummary: "Combines TRIMMED, ORIGINAL_GRID, or PETS_GRID layouts with an attached right-side SearchPopup and SignSearchBridge autocomplete.",
			summary: "Config-driven V2 template powering Pets (with top-row controls and 4x7 interior grid), Bestiary, Recipe Book, Enchantment Guide, RNG Meter, and Forge Select Process.",
			fields: [
				{ name: "LayoutMode (enum)", type: "TRIMMED, ORIGINAL_GRID, PETS_GRID", desc: "Selects row packing, exact coordinates, or 1+4 pet layout." },
				{ name: "Spec (record)", type: "(LayoutMode layoutMode, List<String> recentSearches, UnaryOperator<String> nameNormalizer)", desc: "Factories: Spec.trimmed(), Spec.originalGrid(), Spec.petsGrid()." }
			],
			methods: [
				{ name: "handleCustomClick", sig: "protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick)", mods: "override", desc: "Toggles the docked SearchPopup when clicking a Sign/Search slot.", returns: "boolean" }
			]
		},

		{
			id: "PerkTreeScreen",
			kind: "api",
			title: "PerkTreeScreen",
			signature: "public class mc.warden.client.gui.templates.PerkTreeScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/templates/PerkTreeScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "PerkTreeScreen"],
			layoutSummary: "204px-wide upper frame (drawContentTray = true) with scissored 10-tier sliding viewport, left tier badge rail (T1..T10), orthogonal unlock edges, node level badges, SlimScrollbar, SoundSuppressor click muting, and soft amethyst chime scrolling.",
			summary: "Config-driven V2 template for server-paged Heart of the Mountain (HOTM) and Heart of the Forest (HOTF) trees.",
			fields: [
				{ name: "NodeStyle (enum)", type: "LOCKED, UNLOCKED, GOLD", desc: "Visual state of perk frames, mapped to node_locked / node_unlocked / node_gold." },
				{ name: "Spec (record)", type: "(String spritePrefix, int viewportRows, int upperWidth, int visibleTiers, int totalTiers, int pageUpSlot, int pageDownSlot, int[] utilitySlots)", desc: "Factories: Spec.hotm(), Spec.hotf() (both 204px wide, 6 rows, 5 visible of 10 tiers)." }
			],
			methods: [
				{ name: "extractSlot", sig: "protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY)", mods: "override", desc: "Calls super.extractSlot(...) and overlays extracted perk level numbers on unlocked/gold nodes." },
				{ name: "mouseScrolled / handleCustomClick", sig: "public boolean mouseScrolled(double mx, double my, double horizontalAmount, double verticalAmount)", mods: "override", desc: "Dispatches server page up/down clicks (slot 8 / 53) every 120ms while muting server click sounds via SoundSuppressor and playing AMETHYST_BLOCK_CHIME.", returns: "boolean" }
			]
		},

		{
			id: "BrowserScreen",
			kind: "api",
			title: "BrowserScreen",
			signature: "public class mc.warden.client.gui.templates.BrowserScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/templates/BrowserScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "BrowserScreen"],
			layoutSummary: "Switches dynamically between full 4x6 category browser + left/right SideTabs + ItemCatalog SearchPopup, and centered trimmed rows for child order, item, and BIN sub-menus.",
			summary: "Config-driven V2 template driving Bazaar and Auction House multi-screen flows.",
			fields: [
				{ name: "Spec (record)", type: "(ItemCatalog catalog, int[] leftTabSlots, int rightTabSlot, int[] utilitySlots, int sixRowGridRows, BiPredicate<AbstractContainerMenu, Component> browserActive)", desc: "Factories: Spec.bazaar(BazaarCatalog.INSTANCE), Spec.auction(AuctionCatalog.INSTANCE)." }
			],
			methods: [
				{ name: "Spec.isBazaarCategoryBrowserMenu", sig: "public static boolean isBazaarCategoryBrowserMenu(AbstractContainerMenu menu)", mods: "static", desc: "Checks category tab items in slots 0 & 9 and divider pane in slot 10 so paginated Bazaar sub-menus route into browser mode with bottom Next Page buttons.", returns: "boolean" },
				{ name: "extractRenderState / containerTick / drawUpperFrame", sig: "protected void drawUpperFrame(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Renders unselected SideTabs behind and selected SideTab in front of the panel frame, syncs tabs lazily, and records catalog entries into ItemCatalog." }
			]
		},

		{
			id: "UniversalScreen",
			kind: "api",
			title: "UniversalScreen",
			signature: "public class mc.warden.client.gui.templates.UniversalScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/templates/UniversalScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "UniversalScreen"],
			layoutSummary: "Preserves exact original (col, row) positions for all 1..6 chest rows with no custom bottom utility bar; hides blank stained/clear glass panes while treating empty interior air slots (e.g. Kat) as SlotRole.INPUT.",
			summary: "Lowest-priority FALLBACK screen in ScreenRegistry for unregistered server chest menus (NPC shops, exchanges, Kat) so no registered or disabled route is ever shadowed.",
			methods: [
				{ name: "computeRows", sig: "public static int computeRows(AbstractContainerMenu menu)", mods: "static", desc: "Clamps chest container row count between 1 and 6.", returns: "int" },
				{ name: "isUniversalMenu", sig: "public static boolean isUniversalMenu(AbstractContainerMenu menu)", mods: "static", desc: "Structural fallback detector requiring a ChestMenu (>= 27 container slots, multiple of 9), non-recipe menu, and either blank glass corner panes or bottom Barrier/Hopper.", returns: "boolean" },
				{ name: "isGuiFillerGlass / isGuiFillerGlassNameAndPath", sig: "public static boolean isGuiFillerGlassNameAndPath(String itemPath, String displayName)", mods: "static", desc: "Pure-Java predicate matching *_stained_glass_pane or glass_pane with blank or whitespace-only display name.", returns: "boolean" }
			]
		}
	]
});
