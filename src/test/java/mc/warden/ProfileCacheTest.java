package mc.warden;

import mc.warden.client.data.ProfileCache;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProfileCacheTest {
	@Test
	void normalizesPetKeysAcrossLevelsSkinsAndFormatting() {
		assertEquals("enderman", ProfileCache.normalizePetKey("[Lvl 93] Enderman ✦"));
		assertEquals("enderman", ProfileCache.normalizePetKey("Enderman"));
		assertEquals("enderman", ProfileCache.normalizePetKey("§5[Lvl 100] §6Enderman §b✦"));
		assertEquals("golden dragon", ProfileCache.normalizePetKey("[Lvl 200] Golden Dragon ✪"));
		assertEquals("", ProfileCache.normalizePetKey(""));
		assertEquals("", ProfileCache.normalizePetKey(null));
	}

	@Test
	void matchesOnlyOwnPetsMenus() {
		assertTrue(ProfileCache.isOwnPetsMenuTitle("Pets"));
		assertTrue(ProfileCache.isOwnPetsMenuTitle("Pets (1/2)"));
		assertTrue(ProfileCache.isOwnPetsMenuTitle("(2/3) Pets"));

		assertFalse(ProfileCache.isOwnPetsMenuTitle("Offer Pets"));
		assertFalse(ProfileCache.isOwnPetsMenuTitle("Warden7's Pets"));
		assertFalse(ProfileCache.isOwnPetsMenuTitle("Game Menu"));
	}
}
