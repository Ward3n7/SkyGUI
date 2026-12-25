package mc.warden;

import mc.warden.client.gui.ScreenDefinitions;
import mc.warden.client.gui.ScreenRegistry;
import mc.warden.client.gui.ScreenRegistry.MatchType;
import mc.warden.client.gui.ScreenRegistry.Resolution;
import mc.warden.client.gui.templates.UniversalScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UniversalScreenTest {
	private static AbstractContainerMenu dummyMenu() {
		return new AbstractContainerMenu(null, 0) {
			@Override
			public ItemStack quickMoveStack(Player player, int slot) {
				return ItemStack.EMPTY;
			}

			@Override
			public boolean stillValid(Player player) {
				return true;
			}
		};
	}

	@Test
	void identifiesOnlyBlankStainedOrClearGlassPanesAsGuiFiller() {
		assertTrue(UniversalScreen.isGuiFillerGlassNameAndPath("black_stained_glass_pane", " "));
		assertTrue(UniversalScreen.isGuiFillerGlassNameAndPath("gray_stained_glass_pane", ""));
		assertTrue(UniversalScreen.isGuiFillerGlassNameAndPath("light_blue_stained_glass_pane", "   "));
		assertTrue(UniversalScreen.isGuiFillerGlassNameAndPath("glass_pane", " "));
		assertTrue(UniversalScreen.isGuiFillerGlassNameAndPath("red_stained_glass_pane", null));

		assertFalse(UniversalScreen.isGuiFillerGlassNameAndPath("red_stained_glass_pane", "Locked Slot"));
		assertFalse(UniversalScreen.isGuiFillerGlassNameAndPath("lime_stained_glass_pane", "Claim Reward"));
		assertFalse(UniversalScreen.isGuiFillerGlassNameAndPath("stained_glass", " "));
		assertFalse(UniversalScreen.isGuiFillerGlassNameAndPath("diamond", " "));
	}

	@Test
	void registeredAndExcludedScreensTakeStrictPrecedenceOverUniversalFallback() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions()
				.exact("forge", "the forge", null, () -> true)
				.exact("disabled_skills", "your skills", null, () -> false)
				.fallback("universal_screen", m -> true, null, () -> true);

		AbstractContainerMenu menu = dummyMenu();

		Resolution forge = registry.resolve("The Forge", menu, null);
		assertNotNull(forge);
		assertEquals("forge", forge.routeId());
		assertEquals(MatchType.EXACT, forge.matchType());

		assertNull(registry.resolve("Your Skills", menu, null));

		assertEquals(MatchType.EXCLUDED, registry.resolve("Fast Travel", menu, null).matchType());
		assertEquals(MatchType.EXCLUDED, registry.resolve("Chocolate Factory", menu, null).matchType());

		Resolution npc = registry.resolve("Kat", menu, null);
		assertNotNull(npc);
		assertEquals("universal_screen", npc.routeId());
		assertEquals(MatchType.FALLBACK, npc.matchType());
	}

	@Test
	void screenDefinitionsKeepsRegisteredAndExcludedRulesAboveUniversalFallback() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions();
		ScreenDefinitions.registerAll(registry);

		assertEquals("forge", registry.resolve("The Forge", null, null).routeId());
		assertEquals("offer_pets", registry.resolve("Offer Pets", null, null).routeId());
		assertEquals(MatchType.EXCLUDED, registry.resolve("Island Warps", null, null).matchType());
	}
}
