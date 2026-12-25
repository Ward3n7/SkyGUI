package mc.warden;

import mc.warden.client.gui.ScreenRegistry;
import mc.warden.client.gui.ScreenRegistry.MatchType;
import mc.warden.client.gui.ScreenRegistry.Resolution;
import mc.warden.client.gui.ScreenRegistry.ScopeBehavior;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import mc.warden.client.gui.core.SlotSelectors;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScreenRegistryTest {
	@Test
	void enforcesPriorityOrderExclusionsBeforeExactBeforePattern() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions()
				.pattern("pets_pattern", l -> l.contains("pets"), null, () -> true)
				.exact("offer_pets", "offer pets", null, () -> true)
				.exact("warp_exact", "fast travel", null, () -> true);

		assertEquals(MatchType.EXCLUDED, registry.resolve("Fast Travel", null, null).matchType());
		assertEquals(MatchType.EXCLUDED, registry.resolve("Island Warps", null, null).matchType());
		assertEquals(MatchType.EXCLUDED, registry.resolve("Chocolate Factory", null, null).matchType());

		Resolution offer = registry.resolve("Offer Pets", null, null);
		assertNotNull(offer);
		assertEquals("offer_pets", offer.routeId());
		assertEquals(MatchType.EXACT, offer.matchType());

		Resolution pets = registry.resolve("Pets (1/2)", null, null);
		assertNotNull(pets);
		assertEquals("pets_pattern", pets.routeId());
		assertEquals(MatchType.PATTERN, pets.matchType());
	}

	@Test
	void scopedFlowOnlyMatchesInsideParentScope() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions()
				.exact("forge", "select process", null, () -> true, true)
				.scopedFlow("forge_child", "forge", l -> l.equals("reforge stones"), null, () -> true);

		assertNull(registry.resolve("Reforge Stones", null, null));
		assertNull(registry.resolve("Reforge Stones", null, "bazaar"));

		Resolution child = registry.resolve("Reforge Stones", null, "forge");
		assertNotNull(child);
		assertEquals("forge_child", child.routeId());
		assertEquals(MatchType.SCOPED_FLOW, child.matchType());
		assertEquals("forge", ScreenRegistry.nextScope("forge", child));
	}

	@Test
	void scopeBehaviorPreserveMaintainsParentScopeOrStaysNullOutside() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions()
				.exact("forge", "select process", null, () -> true, ScopeBehavior.ENTER)
				.exact("confirm", "confirm process", null, () -> true, ScopeBehavior.PRESERVE)
				.exact("pets", "pets", null, () -> true, ScopeBehavior.CLEAR);

		Resolution confirmOutside = registry.resolve("Confirm Process", null, null);
		assertNull(ScreenRegistry.nextScope(null, confirmOutside));

		Resolution confirmInside = registry.resolve("Confirm Process", null, "forge");
		assertEquals("forge", ScreenRegistry.nextScope("forge", confirmInside));

		Resolution petsInside = registry.resolve("Pets", null, "forge");
		assertNull(ScreenRegistry.nextScope("forge", petsInside));
	}

	@Test
	void disabledRouteIsSkippedCleanly() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions()
				.exact("disabled_anvil", "anvil", null, () -> false)
				.pattern("fallback_pattern", l -> l.equals("anvil"), null, () -> true);

		Resolution res = registry.resolve("Anvil", null, null);
		assertNotNull(res);
		assertEquals("fallback_pattern", res.routeId());
		assertEquals(MatchType.PATTERN, res.matchType());
	}

	@Test
	void disabledRegisteredRouteDoesNotLeakIntoFallbackRoutes() {
		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions()
				.exact("skills", "your skills", null, () -> false)
				.fallback("universal_screen", m -> true, null, () -> true);

		net.minecraft.world.inventory.AbstractContainerMenu dummyMenu =
				new net.minecraft.world.inventory.AbstractContainerMenu(null, 0) {
					@Override
					public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int slot) {
						return net.minecraft.world.item.ItemStack.EMPTY;
					}

					@Override
					public boolean stillValid(net.minecraft.world.entity.player.Player player) {
						return true;
					}
				};
		assertNull(registry.resolve("Your Skills", dummyMenu, null));
		assertEquals("universal_screen", registry.resolve("Kat", dummyMenu, null).routeId());
	}

	@Test
	void distinguishesPreviousNextAndGoBackArrows() {
		assertTrue(mc.warden.client.gui.core.SkyGuiScreen.isPreviousPageButton(45, 54, true, "previous page"));
		assertTrue(mc.warden.client.gui.core.SkyGuiScreen.isPreviousPageButton(17, 54, true, "previous page"));
		assertFalse(mc.warden.client.gui.core.SkyGuiScreen.isPreviousPageButton(48, 54, true, "go back"));
		assertFalse(mc.warden.client.gui.core.SkyGuiScreen.isPreviousPageButton(45, 54, false, "previous page"));

		assertTrue(mc.warden.client.gui.core.SkyGuiScreen.isNextPageButton(53, 54, true, "next page"));
		assertTrue(mc.warden.client.gui.core.SkyGuiScreen.isNextPageButton(44, 54, true, "next page"));
		assertFalse(mc.warden.client.gui.core.SkyGuiScreen.isNextPageButton(48, 54, true, "go back"));
	}

	@Test
	void slotLayoutEnforcesRolesAndCoordinates() {
		SlotLayout layout = SlotLayout.builder(54)
				.set(21, SlotRole.BUTTON, 62, 51)
				.set(13, SlotRole.INPUT, 80, 33)
				.set(4, SlotRole.DISPLAY, 80, 15)
				.placeUtilityBar(SlotSelectors.slots(48, 49, 50), 59, 100, 18, 2)
				.build();

		assertEquals(SlotRole.HIDDEN, layout.roleOf(0));
		assertEquals(SlotLayout.HIDDEN_COORD, layout.entryOf(0).x());

		assertEquals(SlotRole.BUTTON, layout.roleOf(21));
		assertTrue(layout.roleOf(21).isVisible());
		assertTrue(layout.roleOf(21).blocksCursorGrab());
		assertFalse(layout.roleOf(21).allowsItemPickup());

		assertEquals(SlotRole.INPUT, layout.roleOf(13));
		assertFalse(layout.roleOf(13).blocksCursorGrab());
		assertTrue(layout.roleOf(13).allowsItemPickup());

		assertEquals(SlotRole.DISPLAY, layout.roleOf(4));
		assertTrue(layout.roleOf(4).blocksCursorGrab());
		assertFalse(layout.roleOf(4).isClickable());

		assertEquals(List.of(48, 49, 50), layout.utilitySlots());
		assertEquals(SlotRole.UTILITY, layout.roleOf(49));
		assertTrue(layout.roleOf(49).blocksCursorGrab());
	}

	@Test
	void normalizesLeadingAndTrailingPageNumbers() {
		assertEquals("skyblock tiered achievements", ScreenRegistry.normalizeTitle("(2/4) SkyBlock Tiered Achievements"));
		assertEquals("skyblock challenge achievements", ScreenRegistry.normalizeTitle("(12/20) SkyBlock Challenge Achievements"));
		assertEquals("pets", ScreenRegistry.normalizeTitle("Pets (1/2)"));
		assertEquals("accessory bag", ScreenRegistry.normalizeTitle("Accessory Bag (3/5)"));
		assertEquals("your skills", ScreenRegistry.normalizeTitle("  Your Skills  "));
	}

	@Test
	void slotSelectorsGenerateExpectedIndices() {
		assertEquals(List.of(10, 11, 19, 20), SlotSelectors.region(1, 1, 2, 2));
		assertEquals(List.of(45, 46, 47, 48, 49, 50, 51, 52, 53), SlotSelectors.bottomRow(54));
		assertEquals(List.of(0, 9, 18, 27), SlotSelectors.col(0, 4));
		assertEquals(45, SlotSelectors.upperSlots(54, true).size());
		assertEquals(54, SlotSelectors.upperSlots(54, false).size());
	}
}
