package mc.warden.client.gui.auction;

import mc.warden.SkyGUI;
import mc.warden.client.data.ItemCatalog;
import mc.warden.client.data.SkyblockApiClient;
import mc.warden.client.gui.base.widgets.SearchPopup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Every screen contains catalog for data from skyblock eg. ItemCatalog.
 */
public final class AuctionCatalog {
	public static final ItemCatalog INSTANCE =
			new ItemCatalog("skygui-ah-catalog-cache.json", "skygui-ah-recent-searches.json");
	private static final ItemCatalog CATALOG = INSTANCE;

	private static volatile boolean fetchStarted = false;

	private AuctionCatalog() {}

	public static void ensureSynced() {
		if (fetchStarted) {
			return;
		}
		fetchStarted = true;
		SkyblockApiClient.fetchItems().thenAccept(itemsMap -> {
			if (itemsMap.isEmpty()) {
				return;
			}
			Map<String, Item> resolved = new LinkedHashMap<>(itemsMap.size());
			for (SkyblockApiClient.SkyblockItem item : itemsMap.values()) {
				resolved.put(item.name(), item.icon());
			}
			CATALOG.mergeAll(resolved);
			SkyGUI.LOGGER.info("Synced {} Auction House items from Hypixel API", resolved.size());
		});
	}

	public static void record(ItemStack stack) {
		CATALOG.record(stack);
	}

	public static void addRecentSearch(String query) {
		CATALOG.addRecentSearch(query);
	}

	public static void removeRecentSearch(String query) {
		CATALOG.removeRecentSearch(query);
	}

	public static List<SearchPopup.Entry> search(String query) {
		ensureSynced();
		return CATALOG.search(query);
	}
}
