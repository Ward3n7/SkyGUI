package mc.warden.client.gui;

import mc.warden.client.config.SkyGuiConfig;
import mc.warden.client.config.SkyGuiConfig.ScreenOption;
import mc.warden.client.data.AuctionCatalog;
import mc.warden.client.data.BazaarCatalog;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.economy.BankScreen;
import mc.warden.client.gui.mining.ForgeScreen;
import mc.warden.client.gui.profile.ArmorSetsScreen;
import mc.warden.client.gui.profile.LoadoutEditScreen;
import mc.warden.client.gui.profile.LoadoutsScreen;
import mc.warden.client.gui.profile.StatsEquipmentScreen;
import mc.warden.client.gui.progression.LevelingScreen;
import mc.warden.client.gui.progression.SkillDetailScreen;
import mc.warden.client.gui.skyblockmenu.SkyblockMenuScreen;
import mc.warden.client.gui.skyblockmenu.utility.AnvilScreen;
import mc.warden.client.gui.skyblockmenu.utility.BrewingStandScreen;
import mc.warden.client.gui.skyblockmenu.utility.CalendarScreen;
import mc.warden.client.gui.skyblockmenu.utility.CraftItemScreen;
import mc.warden.client.gui.skyblockmenu.utility.EnchantItemScreen;
import mc.warden.client.gui.skyblockmenu.utility.ExperimentationScreen;
import mc.warden.client.gui.skyblockmenu.utility.MinionScreen;
import mc.warden.client.gui.skyblockmenu.utility.MinionSubScreen;
import mc.warden.client.gui.skyblockmenu.utility.RecipeViewScreen;
import mc.warden.client.gui.skyblockmenu.utility.StorageBagScreen;
import mc.warden.client.gui.templates.BrowserScreen;
import mc.warden.client.gui.templates.CardScreen;
import mc.warden.client.gui.templates.PerkTreeScreen;
import mc.warden.client.gui.templates.SearchGridScreen;
import mc.warden.client.gui.templates.SimpleGridScreen;
import mc.warden.client.gui.templates.UniversalScreen;

public final class ScreenDefinitions {
	private ScreenDefinitions() {}

	public static void registerAll(ScreenRegistry registry) {
		registry.onSessionReset(LoadoutsScreen::clearEditedTitle);

		SimpleGridScreen.Spec confirmProcessSpec = SimpleGridScreen.Spec.originalGrid();
		registry.exact(
				"confirm_process",
				"confirm process",
				(m, inv, t) -> new SimpleGridScreen(m, inv, t, confirmProcessSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.FORGE),
				ScreenRegistry.ScopeBehavior.PRESERVE
		);

		SimpleGridScreen.Spec offerPetsSpec = SimpleGridScreen.Spec.originalGrid().withInputSlots(13);
		registry.exact(
				"offer_pets",
				"offer pets",
				(m, inv, t) -> new SimpleGridScreen(m, inv, t, offerPetsSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.NPC_SHOPS)
		);

		SimpleGridScreen.Spec tieredAchievementsSpec = SimpleGridScreen.Spec.originalGrid()
				.withKeepInteriorPanes(true);
		registry.pattern(
				"tiered_achievements",
				lower -> lower.startsWith("skyblock tiered"),
				(m, inv, t) -> new SimpleGridScreen(m, inv, t, tieredAchievementsSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.SIMPLE_MENUS)
		);

		SimpleGridScreen.Spec simpleMenuSpec = SimpleGridScreen.Spec.trimmed();
		registry.pattern(
				"simple_menus",
				SimpleGridScreen::matchesSimpleMenu,
				(m, inv, t) -> new SimpleGridScreen(m, inv, t, simpleMenuSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.SIMPLE_MENUS)
		);

		CardScreen.Spec defaultCardSpec = CardScreen.Spec.defaults();
		registry.exact(
				"stats_breakdown",
				"stats breakdown",
				(m, inv, t) -> new CardScreen(m, inv, t, defaultCardSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.STATS_BREAKDOWN)
		);
		registry.exact(
				"active_effects",
				"active effects",
				(m, inv, t) -> new CardScreen(m, inv, t, defaultCardSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.ACTIVE_EFFECTS)
		);

		CardScreen.Spec skillsCardSpec = CardScreen.Spec.defaults()
				.withTopRowUtility(true)
				.withTextSplitter(CardScreen::splitLastWord)
				.withProgress(stack ->
						(SlotItemHelper.hasLoreContaining(stack, "max skill level")
								|| SlotItemHelper.hasLoreContaining(stack, "max level reached"))
								? 1.0F
								: SlotItemHelper.parseLorePercent(stack)
				);
		registry.exact(
				"skills",
				"your skills",
				(m, inv, t) -> new CardScreen(m, inv, t, skillsCardSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.SKILLS)
		);
		SearchGridScreen.Spec petsSpec = SearchGridScreen.Spec.petsGrid();
		registry.pattern(
				"pets",
				lower -> !lower.equals("offer pets")
						&& (lower.equals("pets") || lower.endsWith(" pets") || lower.startsWith("pets ")),
				(m, inv, t) -> new SearchGridScreen(m, inv, t, petsSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.PETS)
		);

		SearchGridScreen.Spec bestiarySpec = SearchGridScreen.Spec.trimmed();
		registry.pattern(
				"bestiary",
				lower -> !lower.equals("bestiary milestones")
						&& (lower.equals("bestiary") || lower.startsWith("bestiary ") || lower.endsWith(" bestiary")),
				(m, inv, t) -> new SearchGridScreen(m, inv, t, bestiarySpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.BESTIARY)
		);

		SearchGridScreen.Spec recipeBookSpec = SearchGridScreen.Spec.trimmed();
		registry.pattern(
				"recipe_book",
				lower -> lower.equals("recipe book") || lower.endsWith(" recipes"),
				(m, inv, t) -> new SearchGridScreen(m, inv, t, recipeBookSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.RECIPE_BOOK)
		);

		SearchGridScreen.Spec enchantGuideSpec = SearchGridScreen.Spec.trimmed();
		registry.pattern(
				"enchantment_guide",
				lower -> lower.contains("enchantment guide"),
				(m, inv, t) -> new SearchGridScreen(m, inv, t, enchantGuideSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.ENCHANT_ITEM)
		);

		SearchGridScreen.Spec rngMeterSpec = SearchGridScreen.Spec.trimmed();
		registry.pattern(
				"rng_meter",
				lower -> lower.contains("rng meter"),
				(m, inv, t) -> new SearchGridScreen(m, inv, t, rngMeterSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.HOTM)
		);

		SearchGridScreen.Spec forgeSelectSpec = SearchGridScreen.Spec.originalGrid();
		registry.pattern(
				"forge_select_process",
				lower -> lower.equals("select process") || lower.startsWith("select process "),
				(m, inv, t) -> new SearchGridScreen(m, inv, t, forgeSelectSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.FORGE),
				true
		);
		registry.scopedFlow(
				"forge_select_child",
				"forge_select_process",
				lower -> !lower.equals("confirm process") && !lower.equals("the forge"),
				(m, inv, t) -> new SearchGridScreen(m, inv, t, forgeSelectSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.FORGE)
		);
		registry.pattern(
				"loadouts",
				lower -> lower.equals("loadouts") || lower.endsWith(" loadouts"),
				LoadoutsScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.LOADOUTS),
				ScreenRegistry.ScopeBehavior.ENTER
		);
		registry.pattern(
				"loadout_edit",
				LoadoutsScreen::isEditingLoadoutTitle,
				LoadoutEditScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.LOADOUTS),
				ScreenRegistry.ScopeBehavior.PRESERVE
		);
		registry.pattern(
				"armor_sets",
				lower -> lower.contains("armor sets") || lower.contains("equipment sets"),
				ArmorSetsScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.ARMORSETS)
		);
		registry.pattern(
				"stats_equipment",
				lower -> lower.contains("stats & equipment")
						|| lower.contains("your skyblock profile")
						|| lower.contains("'s profile"),
				StatsEquipmentScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.STATS_EQUIPMENT)
		);
		PerkTreeScreen.Spec hotmSpec = PerkTreeScreen.Spec.hotm();
		registry.exact(
				"hotm",
				"heart of the mountain",
				(m, inv, t) -> new PerkTreeScreen(m, inv, t, hotmSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.HOTM)
		);
		PerkTreeScreen.Spec hotfSpec = PerkTreeScreen.Spec.hotf();
		registry.exact(
				"hotf",
				"heart of the forest",
				(m, inv, t) -> new PerkTreeScreen(m, inv, t, hotfSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.HOTF)
		);
		registry.exact(
				"forge",
				"the forge",
				ForgeScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.FORGE)
		);
		registry.exact(
				"leveling",
				"skyblock leveling",
				LevelingScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.LEVELING)
		);
		registry.exact(
				"bestiary_milestones",
				"bestiary milestones",
				SkillDetailScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.BESTIARY)
		);
		registry.pattern(
				"skill_detail",
				SkillDetailScreen::matchesTitle,
				SkillDetailScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.SKILL_DETAIL)
		);
		BrowserScreen.Spec bazaarSpec = BrowserScreen.Spec.bazaar(BazaarCatalog.INSTANCE);
		registry.pattern(
				"bazaar",
				lower -> lower.contains("bazaar") || lower.contains("manage orders"),
				(m, inv, t) -> new BrowserScreen(m, inv, t, bazaarSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.BAZAAR),
				ScreenRegistry.ScopeBehavior.ENTER
		);
		registry.scopedFlow(
				"bazaar_child",
				"bazaar",
				lower -> !lower.equals("skyblock menu"),
				(m, inv, t) -> new BrowserScreen(m, inv, t, bazaarSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.BAZAAR)
		);

		BrowserScreen.Spec auctionSpec = BrowserScreen.Spec.auction(AuctionCatalog.INSTANCE);
		registry.pattern(
				"auction",
				lower -> lower.contains("auction house")
						|| lower.contains("auctions browser")
						|| lower.contains("auctions:")
						|| lower.contains("manage auctions")
						|| lower.contains("your bids")
						|| lower.contains("create auction")
						|| lower.contains("bin auction view")
						|| lower.contains("auction view"),
				(m, inv, t) -> new BrowserScreen(m, inv, t, auctionSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.AUCTION),
				ScreenRegistry.ScopeBehavior.ENTER
		);
		registry.scopedFlow(
				"auction_child",
				"auction",
				lower -> !lower.equals("skyblock menu"),
				(m, inv, t) -> new BrowserScreen(m, inv, t, auctionSpec),
				() -> SkyGuiConfig.isStyled(ScreenOption.AUCTION)
		);

		registry.pattern(
				"bank",
				lower -> lower.equals("bank") || lower.contains("bank account") || lower.startsWith("bank "),
				BankScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.BANK),
				ScreenRegistry.ScopeBehavior.ENTER
		);
		registry.scopedFlow(
				"bank_child",
				"bank",
				lower -> !lower.equals("skyblock menu"),
				BankScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.BANK)
		);
		registry.pattern(
				"skyblock_menu",
				lower -> lower.contains("skyblock menu"),
				SkyblockMenuScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.SKYBLOCK_MENU)
		);
		registry.exact(
				"craft_item",
				"craft item",
				CraftItemScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.CRAFT_ITEM)
		);
		registry.pattern(
				"anvil",
				lower -> lower.equals("anvil") || lower.equals("drill anvil"),
				AnvilScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.ANVIL)
		);
		registry.exact(
				"brewing_stand",
				"brewing stand",
				BrewingStandScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.BREWING_STAND)
		);
		registry.pattern(
				"enchant_item",
				lower -> lower.equals("enchant item") || lower.startsWith("enchant item "),
				EnchantItemScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.ENCHANT_ITEM)
		);
		registry.pattern(
				"experimentation",
				lower -> lower.equals("experimentation table")
						|| lower.startsWith("ultrasequencer")
						|| lower.startsWith("chronomatron")
						|| lower.startsWith("superpairs"),
				ExperimentationScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.EXPERIMENTATION),
				ScreenRegistry.ScopeBehavior.ENTER
		);
		registry.scopedFlow(
				"experimentation_child",
				"experimentation",
				lower -> !lower.equals("skyblock menu"),
				ExperimentationScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.EXPERIMENTATION)
		);
		registry.pattern(
				"bags",
				lower -> lower.equals("sack of sacks")
						|| lower.equals("quiver")
						|| lower.equals("potion bag")
						|| lower.contains("accessory bag"),
				StorageBagScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.BAGS)
		);
		registry.pattern(
				"minion_sub",
				lower -> lower.contains("ideal layout"),
				MinionSubScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.MINION)
		);
		registry.pattern(
				"minion",
				lower -> !lower.contains("crafted minions")
						&& (lower.contains(" minion ") || lower.endsWith(" minion")),
				MinionScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.MINION)
		);
		registry.pattern(
				"calendar",
				lower -> lower.contains(", year "),
				CalendarScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.CALENDAR)
		);
		registry.fallback(
				"recipe_view",
				RecipeViewScreen::isRecipeMenu,
				RecipeViewScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.RECIPE_BOOK)
		);
		registry.fallback(
				"universal_screen",
				UniversalScreen::isUniversalMenu,
				UniversalScreen::new,
				() -> SkyGuiConfig.isStyled(ScreenOption.UNIVERSAL_MENUS)
		);
	}
}
