package mc.warden;

import mc.warden.client.data.AuctionCatalog;
import mc.warden.client.data.BazaarCatalog;
import mc.warden.client.data.CatalogDatabase;
import mc.warden.client.data.SkyblockApiClient;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class SkyblockCatalogTest {
	@Test
	void loadsBundledBazaarAndAuctionDatabasesWithoutMalformedShardNames() {
		CatalogDatabase.LoadedDatabase bz = CatalogDatabase.loadResource(BazaarCatalog.DATABASE_RESOURCE);
		CatalogDatabase.LoadedDatabase ah = CatalogDatabase.loadResource(AuctionCatalog.DATABASE_RESOURCE);

		assertFalse(bz.isEmpty());
		assertFalse(ah.isEmpty());
		assertTrue(bz.dbVersion().contains("-bz-"));
		assertTrue(ah.dbVersion().contains("-ah-"));

		Map<String, CatalogDatabase.EntryRecord> bzById = bz.entries().stream()
				.collect(Collectors.toMap(CatalogDatabase.EntryRecord::id, e -> e, (a, b) -> a));

		assertEquals("Wumpa Shard", bzById.get("SHARD_WUMPA").name());
		assertEquals("Booster Cookie", bzById.get("BAZAAR_COOKIE").name());
		assertEquals("COOKIE", bzById.get("BAZAAR_COOKIE").material());
		assertTrue(bzById.get("BAZAAR_COOKIE").glowing());
		assertEquals("Fine Topaz Gemstone", bzById.get("FINE_TOPAZ_GEM").name());
		assertEquals("hypixel_skyblock:item/collections/gemstone/topaz/fine_topaz_gem", bzById.get("FINE_TOPAZ_GEM").itemModel());
		assertEquals("minecraft:honeycomb", bzById.get("ENCHANTED_HONEYCOMB").itemModel());
		assertTrue(bz.entries().stream().noneMatch(e -> BazaarCatalog.isStaleLegacyApiName(e.name())));
		assertTrue(ah.entries().stream().anyMatch(e -> e.id().startsWith("PET_") && !e.skin().isEmpty()));
	}

	@Test
	void preservesPrettyPrintedHypixelMojangSkinBase64WithoutDoubleWrapping() {
		String prettyMojang = Base64.getEncoder().encodeToString(
				"{\n  \"timestamp\": 1709664166911,\n  \"textures\": {\"SKIN\": {\"url\": \"http://textures.minecraft.net/texture/57ccd36dc\"}}\n}"
						.getBytes(StandardCharsets.UTF_8)
		);
		assertTrue(prettyMojang.startsWith("ewog"));
		assertEquals(prettyMojang, SkyblockApiClient.encodeSkinPropertyValue(prettyMojang));

		String bareHash = SkyblockApiClient.encodeSkinPropertyValue("57ccd36dc8f72adcb1f8c8e61ee82cd96ead140cf2a16a1366be9b5a8e3cc3f2");
		assertNotNull(bareHash);
		String decoded = new String(Base64.getDecoder().decode(bareHash), StandardCharsets.UTF_8);
		assertTrue(decoded.contains("http://textures.minecraft.net/texture/57ccd36dc8f72adcb1f8c8e61ee82cd96ead140cf2a16a1366be9b5a8e3cc3f2"));
	}

	@Test
	void parsesRgbColorStringsForDyedArmor() {
		assertEquals(0x0E666D, SkyblockApiClient.parseRgbString("14,102,109"));
		assertEquals(0xFF007F, SkyblockApiClient.parseRgbString("255, 0, 127"));
		assertEquals(-1, SkyblockApiClient.parseRgbString("invalid"));
		assertEquals(-1, SkyblockApiClient.parseRgbString(""));
	}

	@Test
	void formatsBazaarFallbackProductNamesCleanly() {
		assertEquals("Wumpa Shard", BazaarCatalog.formatFallbackProductName("SHARD_WUMPA"));
		assertEquals("Miner Zombie Shard", BazaarCatalog.formatFallbackProductName("SHARD_MINER_ZOMBIE"));
		assertEquals("Wither Essence", BazaarCatalog.formatFallbackProductName("ESSENCE_WITHER"));
		assertEquals("Soul Eater", BazaarCatalog.formatFallbackProductName("ENCHANTMENT_ULTIMATE_SOUL_EATER_5"));
		assertEquals("One For All", BazaarCatalog.formatFallbackProductName("ENCHANTMENT_ULTIMATE_ONE_FOR_ALL_1"));
		assertEquals("Ultimate Wise", BazaarCatalog.formatFallbackProductName("ENCHANTMENT_ULTIMATE_WISE_5"));
		assertEquals("Sharpness", BazaarCatalog.formatFallbackProductName("ENCHANTMENT_SHARPNESS_7"));
		assertEquals("Rough Ruby Gemstone", BazaarCatalog.formatFallbackProductName("ROUGH_RUBY_GEM"));
		assertEquals("Enchanted Honeycomb", BazaarCatalog.formatFallbackProductName("ENCHANTED_HONEYCOMB"));
	}

	@Test
	void mapsLegacyMaterialsAndDamageVariantsToModernItemIds() {
		assertEquals("cocoa_beans", SkyblockApiClient.mapLegacyMaterialPath("INK_SACK", 3));
		assertEquals("lapis_lazuli", SkyblockApiClient.mapLegacyMaterialPath("INK_SACK", 4));
		assertEquals("bone_meal", SkyblockApiClient.mapLegacyMaterialPath("INK_SACK", 15));
		assertEquals("salmon", SkyblockApiClient.mapLegacyMaterialPath("RAW_FISH", 1));
		assertEquals("pufferfish", SkyblockApiClient.mapLegacyMaterialPath("RAW_FISH", 3));
		assertEquals("spruce_log", SkyblockApiClient.mapLegacyMaterialPath("LOG", 1));
		assertEquals("dark_oak_log", SkyblockApiClient.mapLegacyMaterialPath("LOG_2", 1));
		assertEquals("gunpowder", SkyblockApiClient.mapLegacyMaterialPath("SULPHUR", 0));
		assertEquals("ender_eye", SkyblockApiClient.mapLegacyMaterialPath("EYE_OF_ENDER", 0));
		assertEquals("golden_sword", SkyblockApiClient.mapLegacyMaterialPath("GOLD_SWORD", 0));
		assertEquals("diamond_shovel", SkyblockApiClient.mapLegacyMaterialPath("DIAMOND_SPADE", 0));
		assertEquals("golden_shovel", SkyblockApiClient.mapLegacyMaterialPath("GOLD_SPADE", 0));
		assertEquals("player_head", SkyblockApiClient.mapLegacyMaterialPath("SKULL_ITEM", 3));
		assertEquals("honeycomb", SkyblockApiClient.mapLegacyMaterialPath("HONEYCOMB", 0));
	}

	@Test
	void identifiesStaleLegacyBazaarNamesWithoutAffectingRealNames() {
		assertTrue(BazaarCatalog.isStaleLegacyApiName("Shard Wumpa"));
		assertTrue(BazaarCatalog.isStaleLegacyApiName("Essence Wither"));
		assertTrue(BazaarCatalog.isStaleLegacyApiName("Enchantment Sharpness 7"));
		assertFalse(BazaarCatalog.isStaleLegacyApiName("Wumpa Shard"));
		assertFalse(BazaarCatalog.isStaleLegacyApiName("Wither Essence"));
		assertFalse(BazaarCatalog.isStaleLegacyApiName("Fine Topaz Gemstone"));
	}
}
