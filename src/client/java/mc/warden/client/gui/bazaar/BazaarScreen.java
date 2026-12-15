package mc.warden.client.gui.bazaar;

import mc.warden.client.gui.base.screens.templates.TabbedBrowserScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;


public class BazaarScreen extends TabbedBrowserScreen {
	private static final int[] LEFT_TAB_SLOTS = {0, 9, 18, 27, 36};
	private static final int RIGHT_TAB_SLOT = 45;
	private static final int[] UTILITY_SLOTS = {47, 48, 50, 51, 52};

	public BazaarScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(
				menu,
				playerInventory,
				title,
				hasSixRowChest(menu) ? 5 : computeFallbackRows(menu),
				isCategoryMenu(menu),
				BazaarCatalog.INSTANCE,
				LEFT_TAB_SLOTS,
				RIGHT_TAB_SLOT,
				UTILITY_SLOTS
		);
		BazaarCatalog.ensureSynced();
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.contains("bazaar")
				|| lowerTitle.contains("manage orders");
	}

	private static boolean isCategoryMenu(AbstractContainerMenu menu) {
		return hasSixRowChest(menu)
				&& (isGlassPane(menu.getSlot(1).getItem()) || isGlassPane(menu.getSlot(10).getItem()));
	}

	@Override
	protected boolean isBrowserActive(AbstractContainerMenu menu) {
		return isCategoryMenu(menu);
	}
}
