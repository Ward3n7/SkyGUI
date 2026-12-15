package mc.warden.client.gui.auction;

import mc.warden.client.gui.base.screens.templates.TabbedBrowserScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.Locale;


public class AuctionScreen extends TabbedBrowserScreen {
	private static final int[] LEFT_TAB_SLOTS = {0, 9, 18, 27, 36, 45};
	private static final int RIGHT_SEARCH_SLOT = 48;
	private static final int[] UTILITY_SLOTS = {46, 49, 50, 51, 52, 53};

	public AuctionScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(
				menu,
				playerInventory,
				title,
				hasSixRowChest(menu) ? 3 : computeFallbackRows(menu),
				isBrowserMenu(menu, title),
				AuctionCatalog.INSTANCE,
				LEFT_TAB_SLOTS,
				RIGHT_SEARCH_SLOT,
				UTILITY_SLOTS
		);
		AuctionCatalog.ensureSynced();
	}

	public static boolean matchesTitle(String lowerTitle) {
		// TODO: This can be improved with sub catagories.
		return lowerTitle.contains("auction house")
				|| lowerTitle.contains("auctions browser")
				|| lowerTitle.contains("auctions:")
				|| lowerTitle.contains("manage auctions")
				|| lowerTitle.contains("your bids")
				|| lowerTitle.contains("create auction")
				|| lowerTitle.contains("bin auction view")
				|| lowerTitle.contains("auction view");
	}

	private static boolean isBrowserMenu(AbstractContainerMenu menu, Component title) {
		if (!hasSixRowChest(menu)) {
			return false;
		}
		String lower = title.getString().toLowerCase(Locale.ROOT);
		return lower.contains("auctions browser") || lower.contains("auctions:");
	}
}
