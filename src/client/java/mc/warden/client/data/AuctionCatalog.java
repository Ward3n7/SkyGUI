package mc.warden.client.data;

import mc.warden.SkyGUI;
import mc.warden.client.gui.base.widgets.SearchPopup;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;

public final class AuctionCatalog {
	public static final String DATABASE_RESOURCE = "assets/skygui/catalogs/auction_catalog.json";
	public static final ItemCatalog INSTANCE =
			new ItemCatalog("skygui-ah-catalog-cache.json", "skygui-ah-recent-searches.json");
	private static final ItemCatalog CATALOG = INSTANCE;

	private static volatile boolean synced = false;

	private AuctionCatalog() {}

	public static void ensureSynced() {
		if (synced || !ItemJsonCodec.isRegistryReady()) {
			return;
		}
		synced = true;
		CatalogDatabase.LoadedDatabase db = CatalogDatabase.loadResource(DATABASE_RESOURCE);
		if (db.isEmpty()) {
			return;
		}
		Map<String, ItemStack> stacks = CatalogDatabase.materializeStacks(db);
		CATALOG.applyBundledDatabase(db.dbVersion(), stacks);
		SkyGUI.LOGGER.info("Loaded {} Auction House items from local database ({})", stacks.size(), db.dbVersion());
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
