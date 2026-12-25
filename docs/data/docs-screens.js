/* SkyGUI V2 Documentation — Feature Screens & Overlays */
window.SKYGUI_DOCS.registerGroup({
	id: "screens-general",
	title: "General Screens & Overlays",
	pages: [
		{
			id: "SkyblockMenuScreen",
			kind: "api",
			title: "SkyblockMenuScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.SkyblockMenuScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/SkyblockMenuScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "SkyblockMenuScreen"],
			matchRule: "lowerTitle.contains(\"skyblock menu\")",
			configOption: "ScreenOption.SKYBLOCK_MENU",
			layoutSummary: "Clean 4-row raised-button panel preserving original server columns while stripping unnamed border panes and Barriers, paired with a centered bottom utility bar.",
			summary: "Styled SkyBlock Menu (/sbmenu) organizing top-level navigation icons on crisp raised buttons.",
			methods: [
				{ name: "buildLayout / drawContentExtras / handleCustomClick", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Maps non-empty non-filler upper rows into SlotRole.BUTTON and bottom controls into the utility bar." }
			]
		},

		{
			id: "InventoryOverlayHelper",
			kind: "api",
			title: "InventoryOverlayHelper",
			signature: "public final class mc.warden.client.gui.hud.InventoryOverlayHelper",
			source: "src/client/java/mc/warden/client/gui/hud/InventoryOverlayHelper.java",
			configOption: "ScreenOption.INVENTORY_EQUIPMENT / ScreenOption.INVENTORY_PET",
			layoutSummary: "Draws 4 vertical Equipment slots at (leftPos + 76, topPos + 7) and 1 clickable Active Pet button at (leftPos + 151, topPos + 61) inside vanilla InventoryScreen.",
			summary: "Passive survival inventory overlay reading Equipment and Active Pet from ProfileCache (falling back cleanly to Items.BONE instead of untextured Steve heads).",
			methods: [
				{ name: "render / mouseClicked", sig: "public static void render(GuiGraphicsExtractor graphics, Font font, int leftPos, int topPos, int mouseX, int mouseY)", mods: "static", desc: "Draws cached Equipment/Pet slots with hover tooltips and sends /equipment or /pets on click.", returns: "void" }
			]
		}
	]
});

window.SKYGUI_DOCS.registerGroup({
	id: "screens-profile",
	title: "Profile & Gear Screens",
	pages: [
		{
			id: "StatsEquipmentScreen",
			kind: "api",
			title: "StatsEquipmentScreen",
			signature: "public class mc.warden.client.gui.profile.StatsEquipmentScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/profile/StatsEquipmentScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "StatsEquipmentScreen"],
			matchRule: "lowerTitle.contains(\"stats & equipment\") || lowerTitle.contains(\"your skyblock profile\") || lowerTitle.contains(\"'s profile\")",
			configOption: "ScreenOption.STATS_EQUIPMENT",
			layoutSummary: "6-row boxed grid with 2px vertical padding: Held Item (row 0, col 2), Equipment column (col 1, rows 1..4), Armor column (col 2, rows 1..4), Active Pet slot 47 directly below Boots (row 5, col 2), right 3x3 Stats grid, and bottom utility bar.",
			summary: "Unified profile & gear screen passively syncing your Equipment and Active Pet to ProfileCache while ignoring inspected player profiles.",
			methods: [
				{ name: "containerTick / buildLayout / drawContentExtras", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Aligns armor, equipment, pet, held item, social buttons (for inspected profiles), and 3x3 stats." }
			]
		},

		{
			id: "LoadoutsScreen",
			kind: "api",
			title: "LoadoutsScreen",
			signature: "public class mc.warden.client.gui.profile.LoadoutsScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/profile/LoadoutsScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "LoadoutsScreen"],
			matchRule: "lowerTitle.equals(\"loadouts\") || lowerTitle.endsWith(\" loadouts\")",
			configOption: "ScreenOption.LOADOUTS",
			layoutSummary: "Wide 344px upper panel displaying 4 vertical 74x104 cards per row with SlimScrollbar, 13-slot LoadoutStorage previews, Equip/Edit controls, and corner-pinned pagination arrows.",
			summary: "Visual Loadouts switcher tracking player/slot/name-scoped snapshots and coordinating edited titles cleanly with LoadoutEditScreen.",
			methods: [
				{ name: "isEditingLoadoutTitle / clearEditedTitle", sig: "public static boolean isEditingLoadoutTitle(String lowerTitle)", mods: "static", desc: "Tracks active loadout editor transitions for ScreenDefinitions route matching.", returns: "boolean" }
			]
		},

		{
			id: "LoadoutEditScreen",
			kind: "api",
			title: "LoadoutEditScreen",
			signature: "public class mc.warden.client.gui.profile.LoadoutEditScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/profile/LoadoutEditScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "LoadoutEditScreen"],
			matchRule: "LoadoutsScreen::isEditingLoadoutTitle (ScopeBehavior.PRESERVE)",
			configOption: "ScreenOption.LOADOUTS",
			layoutSummary: "5-row grid exposing all 14 editable gear/pet/power slots (including deselected slot 21 Pet) as cursor-safe SlotRole.BUTTON controls + bottom utility bar.",
			summary: "Dedicated Loadout editor preventing glass-pane clutter while keeping every configurable loadout slot clickable.",
			methods: [
				{ name: "buildLayout", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Maps EDITABLE_SLOTS and real extra items to BUTTON and places bottom utility actions." }
			]
		},

		{
			id: "ArmorSetsScreen",
			kind: "api",
			title: "ArmorSetsScreen",
			signature: "public class mc.warden.client.gui.profile.ArmorSetsScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/profile/ArmorSetsScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "ArmorSetsScreen"],
			matchRule: "lowerTitle.contains(\"armor sets\") || lowerTitle.contains(\"equipment sets\")",
			configOption: "ScreenOption.ARMORSETS",
			layoutSummary: "Rows 0..3 as interactive SlotRole.INPUT gear slots with Armor/Equipment silhouettes; Row 4 toggles rendered as compact horizontal switches; Row 5 utility bar.",
			summary: "Wardrobe screen preserving gear swap interactions while updating ProfileCache from the active Equipment set.",
			methods: [
				{ name: "containerTick / buildLayout / drawContentExtras / extractSlot", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Maps 36 gear slots via inputOrButtonForStack, maps row-4 toggles, and draws switch pills + silhouettes." }
			]
		}
	]
});

window.SKYGUI_DOCS.registerGroup({
	id: "screens-progression",
	title: "Progression & Economy Screens",
	pages: [
		{
			id: "LevelingScreen",
			kind: "api",
			title: "LevelingScreen",
			signature: "public class mc.warden.client.gui.progression.LevelingScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/progression/LevelingScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "LevelingScreen"],
			matchRule: "exact \"skyblock leveling\"",
			configOption: "ScreenOption.LEVELING",
			layoutSummary: "Draws the 5-node reward track across slots 19..23 using NodeTrack segments and numbered GuiDrawer colored nodes, alongside raised center (4, 30) and right-rail (16, 25, 34, 43) buttons.",
			summary: "Clean SkyBlock Leveling progression screen with track progress badges and centered utility actions.",
			methods: [
				{ name: "buildLayout / drawContentExtras / extractSlot", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Maps track, action, right-rail, and bottom utility slots cleanly." }
			]
		},

		{
			id: "SkillDetailScreen",
			kind: "api",
			title: "SkillDetailScreen",
			signature: "public class mc.warden.client.gui.progression.SkillDetailScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/progression/SkillDetailScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "SkillDetailScreen"],
			matchRule: "exact \"bestiary milestones\" || lowerTitle.endsWith(\" skill\") || endsWith(\" class perks\") || endsWith(\" collection\")",
			configOption: "ScreenOption.SKILL_DETAIL / ScreenOption.BESTIARY",
			layoutSummary: "Connects level nodes in ascending level order with NodeTrack segments, optional collection top-row raised buttons, and 1px white outlines on enchanted milestone unlocks.",
			summary: "Progression track screen for individual Skills, Class Perks, Collections, and Bestiary Milestones.",
			methods: [
				{ name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches * Skill, * Class Perks, and * Collection titles.", returns: "boolean" },
				{ name: "drawContentExtras", sig: "protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Draws connected track lines, colored level badges, and white outlines on enchanted milestone nodes." }
			]
		},

		{
			id: "NodeTrack",
			kind: "api",
			title: "NodeTrack",
			signature: "public final class mc.warden.client.gui.progression.NodeTrack",
			source: "src/client/java/mc/warden/client/gui/progression/NodeTrack.java",
			summary: "Shared progression track constants and helpers used by PerkTreeScreen, LevelingScreen, and SkillDetailScreen.",
			fields: [
				{ name: "STATE_UNLOCKED / STATE_IN_PROGRESS / STATE_LOCKED", type: "int (0 / 1 / 2)", desc: "Track completion state values." }
			],
			methods: [
				{ name: "paneState / trackColor / drawSegment", sig: "public static int paneState(ItemStack stack)", mods: "static", desc: "Maps stained glass pane colors to track states and draws 2px horizontal/vertical track lines.", returns: "int" }
			]
		},

		{
			id: "ForgeScreen",
			kind: "api",
			title: "ForgeScreen",
			signature: "public class mc.warden.client.gui.mining.ForgeScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/mining/ForgeScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "ForgeScreen"],
			matchRule: "exact \"the forge\"",
			configOption: "ScreenOption.FORGE",
			layoutSummary: "212px-wide scrollable viewport showing up to 7 182x25 forge cards, live progress bars parsed from duration lore, and green finish!! badges.",
			summary: "Dwarven Forge status dashboard with scissored card items and SlimScrollbar.",
			methods: [
				{ name: "buildLayout / drawContentExtras / extractSlot", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Maps forge slots 10..16 inside scrolled card bounds and delegates card rendering under scissor." }
			]
		},

		{
			id: "BankScreen",
			kind: "api",
			title: "BankScreen",
			signature: "public class mc.warden.client.gui.economy.BankScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/economy/BankScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "BankScreen"],
			matchRule: "lowerTitle.equals(\"bank\") || lowerTitle.contains(\"bank account\") || lowerTitle.startsWith(\"bank \")",
			configOption: "ScreenOption.BANK",
			summary: "Clean Bank & Personal/Co-op Bank sub-menu screen drawing action slots on raised Minecraft buttons above the bottom utility bar.",
			methods: [
				{ name: "buildLayout / drawContentExtras", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Preserves original button positions with raised plates and centers bottom navigation." }
			]
		}
	]
});

window.SKYGUI_DOCS.registerGroup({
	id: "screens-utility",
	title: "Utility & Island Screens",
	pages: [
		{
			id: "CraftItemScreen",
			kind: "api",
			title: "CraftItemScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.utility.CraftItemScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/CraftItemScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "CraftItemScreen"],
			matchRule: "exact \"craft item\"",
			configOption: "ScreenOption.CRAFT_ITEM",
			layoutSummary: "Vanilla Crafting Table 3x3 layout (CRAFTING_TEXTURE) + top-right Back arrow and docked 28x66 VIP Quick Craft right panel.",
			summary: "Authentic vanilla Crafting Table interface mapped to Hypixel's Craft Item chest slots.",
			methods: [
				{ name: "buildLayout / drawUpperFrame / drawContentExtras", sig: "protected void drawUpperFrame(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Draws crafting chrome, Recipe Book toggle button, and docked 3-slot Quick Craft panel." }
			]
		},

		{
			id: "AnvilScreen",
			kind: "api",
			title: "AnvilScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.utility.AnvilScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/AnvilScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "AnvilScreen"],
			matchRule: "lowerTitle.equals(\"anvil\") || lowerTitle.equals(\"drill anvil\")",
			configOption: "ScreenOption.ANVIL",
			layoutSummary: "Vanilla Anvil header (drawAnvilTop) + Combine raised button + Drill Anvil 3-slot left extension panel and utility bar.",
			summary: "Styled Anvil and Drill Anvil screen keeping input, combine, and result slots cleanly positioned.",
			methods: [
				{ name: "buildLayout / drawUpperFrame / extractSlot", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Maps slots 29, 33, 22, 13 (plus 9, 18, 27 for Drill Anvil)." }
			]
		},

		{
			id: "BrewingStandScreen",
			kind: "api",
			title: "BrewingStandScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.utility.BrewingStandScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/BrewingStandScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "BrewingStandScreen"],
			matchRule: "exact \"brewing stand\"",
			configOption: "ScreenOption.BREWING_STAND",
			layoutSummary: "Supports both 5-slot vanilla Brewing Stands (BrewingStandMenu ticks) and Hypixel's 54-slot Brewing Stand (live lore countdown & animated arrow/bubbles).",
			summary: "Authentic Brewing Stand interface for both vanilla and SkyBlock brewing menus.",
			methods: [
				{ name: "buildLayout / drawUpperFrame / extractSlot", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Maps ingredient & 3 bottle slots cleanly onto GuiDrawer.drawBrewingTop." }
			]
		},

		{
			id: "EnchantItemScreen",
			kind: "api",
			title: "EnchantItemScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.utility.EnchantItemScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/EnchantItemScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "EnchantItemScreen"],
			matchRule: "lowerTitle.equals(\"enchant item\") || lowerTitle.startsWith(\"enchant item \")",
			configOption: "ScreenOption.ENCHANT_ITEM",
			summary: "Enchanting Table UI placing the target item and info button on the left beside a scissored scrollable list of enchantment cards (with XP level cost & Applied status) + utility bar.",
			methods: [
				{ name: "buildLayout / drawContentExtras / handleCustomClick", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Maps item slot 19, info slot 28, paginated/utility slots, and interactive enchantment card clicks." }
			]
		},

		{
			id: "ExperimentationScreen",
			kind: "api",
			title: "ExperimentationScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.utility.ExperimentationScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/ExperimentationScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "ExperimentationScreen"],
			matchRule: "lowerTitle.equals(\"experimentation table\") || startsWith(\"ultrasequencer\") || startsWith(\"chronomatron\") || startsWith(\"superpairs\")",
			configOption: "ScreenOption.EXPERIMENTATION",
			summary: "Solver-safe Experimentation Table & minigame screen hiding unnamed decorative/purple panes while retaining exact grid positions for puzzle items and bottom utility buttons.",
			methods: [
				{ name: "buildLayout", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Preserves original 9-column grid coordinates for puzzle items while stripping background border glass." }
			]
		},

		{
			id: "RecipeViewScreen",
			kind: "api",
			title: "RecipeViewScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.utility.RecipeViewScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/RecipeViewScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "RecipeViewScreen"],
			matchRule: "FALLBACK isRecipeMenu(menu)",
			configOption: "ScreenOption.RECIPE_BOOK",
			summary: "Structural fallback preview rendering SkyBlock item recipes inside a vanilla 3x3 Crafting Table grid with bottom Supercraft and navigation controls.",
			methods: [
				{ name: "isRecipeMenu", sig: "public static boolean isRecipeMenu(AbstractContainerMenu menu)", mods: "static", desc: "Matches 54-slot menus containing CRAFTING_TABLE at slot 23, a non-pane result at 25, and barrier/arrow navigation.", returns: "boolean" }
			]
		},

		{
			id: "StorageBagScreen",
			kind: "api",
			title: "StorageBagScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.utility.StorageBagScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/StorageBagScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "StorageBagScreen"],
			matchRule: "lowerTitle.equals(\"sack of sacks\") || equals(\"quiver\") || equals(\"potion bag\") || contains(\"accessory bag\")",
			configOption: "ScreenOption.BAGS",
			summary: "Real-slot bag & Accessory Bag screen preserving interactive storage slots and attaching a docked SearchPopup with top-row action buttons for Accessory Bags.",
			methods: [
				{ name: "buildLayout / drawContentExtras / handleCustomClick", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Maps Accessory Bag top controls & interior grid, or flat storage slots, above the bottom utility bar." }
			]
		},

		{
			id: "MinionScreen",
			kind: "api",
			title: "MinionScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.utility.MinionScreen extends MinionSubScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/MinionScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "MinionSubScreen", "MinionScreen"],
			matchRule: "!lowerTitle.contains(\"crafted minions\") && (contains(\" minion \") || endsWith(\" minion\"))",
			configOption: "ScreenOption.MINION",
			summary: "Custom Minion console organizing header actions, left upgrade/fuel/shipping placeholders, 3x5 storage grid, and utility controls—switching cleanly to MinionSubScreen on Next Tier Previews.",
			methods: [
				{ name: "buildLayout / drawContentExtras / extractSlot", sig: "protected void buildLayout(SlotLayout.Builder builder)", mods: "override", desc: "Detects Next Tier Barrier or renders Minion controls, placeholders, and storage slots." }
			]
		},

		{
			id: "MinionSubScreen",
			kind: "api",
			title: "MinionSubScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.utility.MinionSubScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/MinionSubScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "MinionSubScreen"],
			matchRule: "lowerTitle.contains(\"ideal layout\")",
			configOption: "ScreenOption.MINION",
			summary: "Minion sub-screen layout stripping dark gray/black outer filler panes while keeping colored footprint panes and bottom controls intact.",
			methods: [
				{ name: "layoutSubGridAndUtility / isDarkFillerPane", sig: "protected final void layoutSubGridAndUtility(SlotLayout.Builder builder)", mods: "final", desc: "Shared sub-grid layout helper reused by MinionScreen during tier previews." }
			]
		},

		{
			id: "CalendarScreen",
			kind: "api",
			title: "CalendarScreen",
			signature: "public class mc.warden.client.gui.skyblockmenu.utility.CalendarScreen extends SkyGuiScreen",
			source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/CalendarScreen.java",
			inherits: ["ContainerScreen", "SkyGuiScreen", "CalendarScreen"],
			matchRule: "lowerTitle.contains(\", year \")",
			configOption: "ScreenOption.CALENDAR",
			summary: "Interactive 5x7 monthly SkyBlock Calendar with smooth 140ms slide-in and a 140px-wide right Event Details popup when clicking any day.",
			methods: [
				{ name: "syncPanelOrigin / drawContentExtras / extractRenderState / handleCustomClick", sig: "protected void syncPanelOrigin()", mods: "override", desc: "Animates smooth panel shifting when toggling day event popups." }
			]
		}
	]
});
