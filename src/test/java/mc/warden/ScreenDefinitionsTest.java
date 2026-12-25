package mc.warden;

import mc.warden.client.gui.ScreenDefinitions;
import mc.warden.client.gui.ScreenRegistry;
import mc.warden.client.gui.ScreenRegistry.MatchType;
import mc.warden.client.gui.ScreenRegistry.Resolution;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScreenDefinitionsTest {
	@Test
	void milestone2RoutesAndLeavesUnbuiltMenusVanilla() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions();
		ScreenDefinitions.registerAll(registry);

		Resolution confirm = registry.resolve("Confirm Process", null, null);
		assertNotNull(confirm);
		assertEquals("confirm_process", confirm.routeId());
		assertEquals(MatchType.EXACT, confirm.matchType());

		Resolution offerPets = registry.resolve("Offer Pets", null, null);
		assertNotNull(offerPets);
		assertEquals("offer_pets", offerPets.routeId());
		assertEquals(MatchType.EXACT, offerPets.matchType());

		Resolution collections = registry.resolve("Mining Collections", null, null);
		assertNotNull(collections);
		assertEquals("simple_menus", collections.routeId());
		assertEquals(MatchType.PATTERN, collections.matchType());

		assertEquals(MatchType.EXCLUDED, registry.resolve("Fast Travel", null, null).matchType());
		assertEquals(MatchType.EXCLUDED, registry.resolve("Chocolate Factory", null, null).matchType());
		assertEquals(MatchType.EXCLUDED, registry.resolve("Island Warps", null, null).matchType());

		assertNull(registry.resolve("Random NPC Merchant", null, null));
		assertNull(registry.resolve("Unknown Shopkeeper", null, null));
	}

	@Test
	void milestone3CardScreensRouteDeclaratively() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions();
		ScreenDefinitions.registerAll(registry);

		Resolution stats = registry.resolve("Stats Breakdown", null, null);
		assertNotNull(stats);
		assertEquals("stats_breakdown", stats.routeId());

		Resolution effects = registry.resolve("Active Effects", null, null);
		assertNotNull(effects);
		assertEquals("active_effects", effects.routeId());

		Resolution skills = registry.resolve("Your Skills", null, null);
		assertNotNull(skills);
		assertEquals("skills", skills.routeId());

		Resolution tieredP1 = registry.resolve("SkyBlock Tiered Achievements", null, null);
		assertNotNull(tieredP1);
		assertEquals("tiered_achievements", tieredP1.routeId());

		Resolution tieredP2 = registry.resolve("(2/4) SkyBlock Tiered Achievements", null, null);
		assertNotNull(tieredP2);
		assertEquals("tiered_achievements", tieredP2.routeId());

		Resolution tieredP10 = registry.resolve("(10/12) SkyBlock Tiered Achievements", null, null);
		assertNotNull(tieredP10);
		assertEquals("tiered_achievements", tieredP10.routeId());

		Resolution challengeP2 = registry.resolve("(3/12) SkyBlock Challenge Achievements", null, null);
		assertNotNull(challengeP2);
		assertEquals("simple_menus", challengeP2.routeId());

		Resolution challengeP10 = registry.resolve("(10/12) SkyBlock Challenge Achievements", null, null);
		assertNotNull(challengeP10);
		assertEquals("simple_menus", challengeP10.routeId());

		Resolution challengeP10Short = registry.resolve("(10/12) SkyBlock Challenge Ac...", null, null);
		assertNotNull(challengeP10Short);
		assertEquals("simple_menus", challengeP10Short.routeId());

		Resolution mainAchievements = registry.resolve("SkyBlock Achievements", null, null);
		assertNotNull(mainAchievements);
		assertEquals("simple_menus", mainAchievements.routeId());
	}

	@Test
	void milestone4SearchGridScreensRouteAndIsolateFlows() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions();
		ScreenDefinitions.registerAll(registry);

		assertEquals("pets", registry.resolve("Pets", null, null).routeId());
		assertEquals("pets", registry.resolve("Pets (1/2)", null, null).routeId());
		assertEquals("offer_pets", registry.resolve("Offer Pets", null, null).routeId());

		assertEquals("bestiary", registry.resolve("Bestiary", null, null).routeId());
		assertEquals("bestiary", registry.resolve("Deep Caverns Bestiary", null, null).routeId());
		assertEquals("bestiary_milestones", registry.resolve("Bestiary Milestones", null, null).routeId());

		assertEquals("recipe_book", registry.resolve("Recipe Book", null, null).routeId());
		assertEquals("recipe_book", registry.resolve("(2/5) Mining Recipes", null, null).routeId());
		assertEquals("enchantment_guide", registry.resolve("Enchantment Guide", null, null).routeId());
		assertEquals("rng_meter", registry.resolve("Crystal Nucleus RNG Meter", null, null).routeId());

		Resolution forgeSelect = registry.resolve("Select Process (Slot #1)", null, null);
		assertNotNull(forgeSelect);
		assertEquals("forge_select_process", forgeSelect.routeId());
		assertTrue(forgeSelect.opensScope());

		Resolution forgeSelectPlain = registry.resolve("Select Process", null, null);
		assertNotNull(forgeSelectPlain);
		assertEquals("forge_select_process", forgeSelectPlain.routeId());

		assertNull(registry.resolve("Refine Mithril", null, null));
		assertEquals("forge_select_child", registry.resolve("Refine Mithril", null, "forge_select_process").routeId());

		Resolution confirmInFlow = registry.resolve("Confirm Process", null, "forge_select_process");
		assertNotNull(confirmInFlow);
		assertEquals("confirm_process", confirmInFlow.routeId());
		assertEquals("forge_select_process", ScreenRegistry.nextScope("forge_select_process", confirmInFlow));

		String scopeAfterBack = ScreenRegistry.nextScope("forge_select_process", confirmInFlow);
		assertEquals("forge_select_child", registry.resolve("Perfect Gemstones", null, scopeAfterBack).routeId());
		assertEquals("forge_select_child", registry.resolve("Drill Parts", null, scopeAfterBack).routeId());

		Resolution pets = registry.resolve("Pets", null, scopeAfterBack);
		assertEquals("pets", pets.routeId());
		assertNull(ScreenRegistry.nextScope(scopeAfterBack, pets));
		assertNull(ScreenRegistry.nextScope(scopeAfterBack, registry.resolve("The Forge", null, scopeAfterBack)));
	}

	@Test
	void milestone5ProfileAndGearRoutesAndConflicts() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions();
		ScreenDefinitions.registerAll(registry);

		Resolution loadouts = registry.resolve("Loadouts", null, null);
		assertNotNull(loadouts);
		assertEquals("loadouts", loadouts.routeId());
		assertTrue(loadouts.opensScope());

		Resolution armorSets = registry.resolve("Armor Sets (1/2)", null, null);
		assertNotNull(armorSets);
		assertEquals("armor_sets", armorSets.routeId());

		Resolution equipSets = registry.resolve("Equipment Sets", null, null);
		assertNotNull(equipSets);
		assertEquals("armor_sets", equipSets.routeId());

		Resolution statsEquip = registry.resolve("Stats & Equipment", null, null);
		assertNotNull(statsEquip);
		assertEquals("stats_equipment", statsEquip.routeId());

		Resolution ownProfile = registry.resolve("Your SkyBlock Profile", null, null);
		assertNotNull(ownProfile);
		assertEquals("stats_equipment", ownProfile.routeId());

		Resolution otherProfile = registry.resolve("Warden7's Profile", null, null);
		assertNotNull(otherProfile);
		assertEquals("stats_equipment", otherProfile.routeId());

		assertEquals("simple_menus", registry.resolve("Warden7's Wardrobe", null, null).routeId());
	}

	@Test
	void milestone6ProgressionAndMiningRoutesWorkCleanly() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions();
		ScreenDefinitions.registerAll(registry);

		assertEquals("hotm", registry.resolve("Heart of the Mountain", null, null).routeId());
		assertEquals("hotf", registry.resolve("Heart of the Forest", null, null).routeId());
		assertEquals("forge", registry.resolve("The Forge", null, null).routeId());
		assertEquals("leveling", registry.resolve("SkyBlock Leveling", null, null).routeId());
		assertEquals("bestiary_milestones", registry.resolve("Bestiary Milestones", null, null).routeId());

		assertEquals("skills", registry.resolve("Your Skills", null, null).routeId());
		assertEquals("skill_detail", registry.resolve("Combat Skill", null, null).routeId());
		assertEquals("skill_detail", registry.resolve("Mage Class Perks", null, null).routeId());
		assertEquals("skill_detail", registry.resolve("(2/3) Cobblestone Collection", null, null).routeId());
		assertEquals("simple_menus", registry.resolve("Mining Collections", null, null).routeId());
	}

	@Test
	void milestone7EconomyRoutesAndScopedFlowsIsolateCleanly() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions();
		ScreenDefinitions.registerAll(registry);

		Resolution bz = registry.resolve("Bazaar", null, null);
		assertNotNull(bz);
		assertEquals("bazaar", bz.routeId());
		assertTrue(bz.opensScope());
		assertEquals("bazaar_child", registry.resolve("Mining -> Enchanted Diamond", null, "bazaar").routeId());
		assertEquals("bazaar_child", registry.resolve("Confirm Buy Order", null, "bazaar").routeId());
		assertNull(registry.resolve("Confirm Buy Order", null, null));

		Resolution ah = registry.resolve("Auctions Browser", null, null);
		assertNotNull(ah);
		assertEquals("auction", ah.routeId());
		assertTrue(ah.opensScope());
		assertEquals("auction", registry.resolve("BIN Auction View", null, "auction").routeId());
		assertEquals("auction_child", registry.resolve("Confirm Purchase", null, "auction").routeId());
		assertNull(registry.resolve("Confirm Purchase", null, null));

		Resolution pets = registry.resolve("Pets", null, "bazaar");
		assertEquals("pets", pets.routeId());
		assertNull(ScreenRegistry.nextScope("bazaar", pets));
		Resolution sbMenuFromAh = registry.resolve("SkyBlock Menu", null, "auction");
		assertEquals("skyblock_menu", sbMenuFromAh.routeId());
		assertNull(ScreenRegistry.nextScope("auction", sbMenuFromAh));

		Resolution bank = registry.resolve("Personal Bank Account", null, null);
		assertNotNull(bank);
		assertEquals("bank", bank.routeId());
		assertTrue(bank.opensScope());
		assertEquals("bank", registry.resolve("Bank Deposit", null, "bank").routeId());
		assertEquals("bank_child", registry.resolve("Recent Transactions", null, "bank").routeId());
		assertNull(registry.resolve("Recent Transactions", null, null));
	}

	@Test
	void milestone8StationsUtilitiesAndNoUniversalCatchAll() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions();
		ScreenDefinitions.registerAll(registry);

		assertEquals("skyblock_menu", registry.resolve("SkyBlock Menu", null, null).routeId());
		assertEquals("craft_item", registry.resolve("Craft Item", null, null).routeId());
		assertEquals("anvil", registry.resolve("Anvil", null, null).routeId());
		assertEquals("anvil", registry.resolve("Drill Anvil", null, null).routeId());
		assertEquals("brewing_stand", registry.resolve("Brewing Stand", null, null).routeId());
		assertEquals("enchant_item", registry.resolve("Enchant Item", null, null).routeId());
		assertEquals("enchant_item", registry.resolve("Enchant Item -> Sharpness", null, null).routeId());

		Resolution exp = registry.resolve("Experimentation Table", null, null);
		assertNotNull(exp);
		assertEquals("experimentation", exp.routeId());
		assertTrue(exp.opensScope());
		assertEquals("experimentation", registry.resolve("Ultrasequencer (Round 1)", null, "experimentation").routeId());
		assertEquals("experimentation_child", registry.resolve("Experiment Over", null, "experimentation").routeId());
		assertNull(ScreenRegistry.nextScope("experimentation", registry.resolve("SkyBlock Menu", null, "experimentation")));

		assertEquals("simple_menus", registry.resolve("Your Bags", null, null).routeId());
		assertEquals("bags", registry.resolve("Sack of Sacks", null, null).routeId());
		assertEquals("bags", registry.resolve("Quiver", null, null).routeId());
		assertEquals("bags", registry.resolve("Potion Bag", null, null).routeId());
		assertEquals("bags", registry.resolve("Accessory Bag (1/3)", null, null).routeId());

		assertEquals("minion", registry.resolve("Cobblestone Minion XI", null, null).routeId());
		assertEquals("minion_sub", registry.resolve("Ideal Layout", null, null).routeId());
		assertEquals("simple_menus", registry.resolve("Crafted Minions", null, null).routeId());

		assertEquals("calendar", registry.resolve("Early Spring, Year 350", null, null).routeId());
	}
}
