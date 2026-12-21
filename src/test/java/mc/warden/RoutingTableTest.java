package mc.warden;

import mc.warden.client.gui.auction.AuctionScreen;
import mc.warden.client.gui.base.screens.SimpleMenuScreen;
import mc.warden.client.gui.bazaar.BazaarScreen;
import mc.warden.client.gui.forging.Hotf;
import mc.warden.client.gui.mining.ForgeScreen;
import mc.warden.client.gui.mining.ForgeSubScreen;
import mc.warden.client.gui.mining.Hotm;
import mc.warden.client.gui.mining.RngMeterScreen;
import mc.warden.client.gui.skyblockmenu.SkyblockMenuScreen;
import mc.warden.client.gui.skyblockmenu.profile.ActiveEffectsScreen;
import mc.warden.client.gui.skyblockmenu.profile.ArmorSetsScreen;
import mc.warden.client.gui.skyblockmenu.profile.LoadoutsScreen;
import mc.warden.client.gui.skyblockmenu.profile.StatsBreakdownScreen;
import mc.warden.client.gui.skyblockmenu.profile.StatsEquipmentScreen;
import mc.warden.client.gui.skyblockmenu.progression.BestiaryScreen;
import mc.warden.client.gui.skyblockmenu.progression.LevelingScreen;
import mc.warden.client.gui.skyblockmenu.progression.PetsScreen;
import mc.warden.client.gui.skyblockmenu.progression.SkillDetailScreen;
import mc.warden.client.gui.skyblockmenu.progression.SkillsScreen;
import mc.warden.client.gui.skyblockmenu.utility.AnvilScreen;
import mc.warden.client.gui.skyblockmenu.utility.BankScreen;
import mc.warden.client.gui.skyblockmenu.utility.BrewingStandScreen;
import mc.warden.client.gui.skyblockmenu.utility.CalendarScreen;
import mc.warden.client.gui.skyblockmenu.utility.CraftItemScreen;
import mc.warden.client.gui.skyblockmenu.utility.EnchantItemScreen;
import mc.warden.client.gui.skyblockmenu.utility.EnchantmentGuideScreen;
import mc.warden.client.gui.skyblockmenu.utility.ExperimentationScreen;
import mc.warden.client.gui.skyblockmenu.utility.MinionScreen;
import mc.warden.client.gui.skyblockmenu.utility.MinionSubScreen;
import mc.warden.client.gui.skyblockmenu.utility.RecipeBookScreen;
import mc.warden.client.gui.skyblockmenu.utility.StorageBagScreen;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoutingTableTest {
	private static String routeTitle(String rawTitle) {
		String lower = rawTitle.toLowerCase(Locale.ROOT);
		if (lower.contains("chocolate") || lower.contains("fast travel")
				|| lower.contains("travel") || lower.contains("warp")) {
			return "EXCLUDED";
		}

		Map<String, Predicate<String>> table = new LinkedHashMap<>();
		table.put("BazaarScreen", BazaarScreen::matchesTitle);
		table.put("AuctionScreen", AuctionScreen::matchesTitle);
		table.put("SkyblockMenuScreen", SkyblockMenuScreen::matchesTitle);
		table.put("StatsEquipmentScreen", StatsEquipmentScreen::matchesTitle);
		table.put("StatsBreakdownScreen", StatsBreakdownScreen::matchesTitle);
		table.put("ActiveEffectsScreen", ActiveEffectsScreen::matchesTitle);
		table.put("PetsScreen", PetsScreen::matchesTitle);
		table.put("SkillsScreen", SkillsScreen::matchesTitle);
		table.put("SkillDetailScreen", SkillDetailScreen::matchesTitle);
		table.put("Hotm", Hotm::matchesTitle);
		table.put("Hotf", Hotf::matchesTitle);
		table.put("ForgeScreen", ForgeScreen::matchesTitle);
		table.put("ForgeSubScreen", ForgeSubScreen::matchesTitle);
		table.put("ConfirmProcess", l -> l.equals("confirm process"));
		table.put("RngMeterScreen", RngMeterScreen::matchesTitle);
		table.put("RecipeBookScreen", RecipeBookScreen::matchesTitle);
		table.put("BestiaryMilestones", l -> l.equals("bestiary milestones"));
		table.put("BestiaryScreen", BestiaryScreen::matchesTitle);
		table.put("LevelingScreen", LevelingScreen::matchesTitle);
		table.put("CalendarScreen", CalendarScreen::matchesTitle);
		table.put("StorageBagScreen", StorageBagScreen::matchesTitle);
		table.put("CraftItemScreen", CraftItemScreen::matchesTitle);
		table.put("AnvilScreen", AnvilScreen::matchesTitle);
		table.put("BrewingStandScreen", BrewingStandScreen::matchesTitle);
		table.put("EnchantItemScreen", EnchantItemScreen::matchesTitle);
		table.put("EnchantmentGuideScreen", EnchantmentGuideScreen::matchesTitle);
		table.put("ExperimentationScreen", ExperimentationScreen::matchesTitle);
		table.put("LoadoutsScreen", LoadoutsScreen::matchesTitle);
		table.put("ArmorSetsScreen", ArmorSetsScreen::matchesTitle);
		table.put("BankScreen", BankScreen::matchesTitle);
		table.put("MinionSubScreen", MinionSubScreen::matchesTitle);
		table.put("MinionScreen", MinionScreen::matchesTitle);
		table.put("SimpleMenuScreen", SimpleMenuScreen::matchesTitle);
		table.put("OfferPets", l -> l.equals("offer pets"));

		for (var entry : table.entrySet()) {
			if (entry.getValue().test(lower)) {
				return entry.getKey();
			}
		}
		return "FALLBACK";
	}

	@Test
	void routesRealHypixelTitlesCorrectly() {
		assertEquals("EXCLUDED", routeTitle("Chocolate Factory"));
		assertEquals("EXCLUDED", routeTitle("Fast Travel"));
		assertEquals("EXCLUDED", routeTitle("Island Warps"));
		assertEquals("EXCLUDED", routeTitle("Travel Scroll"));

		assertEquals("BazaarScreen", routeTitle("Bazaar ➜ Mining"));
		assertEquals("BazaarScreen", routeTitle("Manage Orders"));
		assertEquals("AuctionScreen", routeTitle("Auction House"));
		assertEquals("AuctionScreen", routeTitle("BIN Auction View"));

		assertEquals("SkyblockMenuScreen", routeTitle("SkyBlock Menu"));
		assertEquals("StatsEquipmentScreen", routeTitle("Stats & Equipment"));
		assertEquals("StatsBreakdownScreen", routeTitle("Stats Breakdown"));
		assertEquals("ActiveEffectsScreen", routeTitle("Active Effects"));

		assertEquals("PetsScreen", routeTitle("Pets"));
		assertEquals("PetsScreen", routeTitle("Pets (1/2)"));
		assertEquals("OfferPets", routeTitle("Offer Pets"));

		assertEquals("SkillsScreen", routeTitle("Your Skills"));
		assertEquals("SkillDetailScreen", routeTitle("Mining Skill"));
		assertEquals("SkillDetailScreen", routeTitle("Diamond Collection"));
		assertEquals("Hotm", routeTitle("Heart of the Mountain"));
		assertEquals("Hotf", routeTitle("Heart of the Forest"));

		assertEquals("ForgeScreen", routeTitle("The Forge"));
		assertEquals("ForgeSubScreen", routeTitle("Select Process"));
		assertEquals("ConfirmProcess", routeTitle("Confirm Process"));
		assertEquals("RngMeterScreen", routeTitle("Crystal Nucleus RNG Meter"));

		assertEquals("BestiaryMilestones", routeTitle("Bestiary Milestones"));
		assertEquals("BestiaryScreen", routeTitle("Bestiary"));
		assertEquals("LevelingScreen", routeTitle("SkyBlock Leveling"));

		assertEquals("CraftItemScreen", routeTitle("Craft Item"));
		assertEquals("AnvilScreen", routeTitle("Anvil"));
		assertEquals("AnvilScreen", routeTitle("Drill Anvil"));
		assertEquals("BrewingStandScreen", routeTitle("Brewing Stand"));
		assertEquals("EnchantItemScreen", routeTitle("Enchant Item"));
		assertEquals("EnchantItemScreen", routeTitle("Enchant Item ➜ Sharpness"));
		assertEquals("EnchantmentGuideScreen", routeTitle("Enchantment Guide"));
		assertEquals("ExperimentationScreen", routeTitle("Experimentation Table"));
		assertEquals("ExperimentationScreen", routeTitle("Superpairs (High)"));

		assertEquals("LoadoutsScreen", routeTitle("Loadouts"));
		assertEquals("ArmorSetsScreen", routeTitle("Armor Sets"));
		assertEquals("ArmorSetsScreen", routeTitle("Equipment Sets"));
		assertEquals("BankScreen", routeTitle("Bank"));
		assertEquals("CalendarScreen", routeTitle("Early Spring, Year 410"));
		assertEquals("StorageBagScreen", routeTitle("Accessory Bag (1/3)"));
		assertEquals("RecipeBookScreen", routeTitle("Recipe Book"));
		assertEquals("MinionScreen", routeTitle("Wheat Minion XI"));
		assertEquals("MinionSubScreen", routeTitle("Wheat Minion Ideal Layout"));
	}
}
