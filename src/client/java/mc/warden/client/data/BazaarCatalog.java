package mc.warden.client.data;

import mc.warden.SkyGUI;
import mc.warden.client.gui.base.widgets.SearchPopup;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class BazaarCatalog {
	public static final String DATABASE_RESOURCE = "assets/skygui/catalogs/bazaar_catalog.json";
	public static final ItemCatalog INSTANCE = new ItemCatalog(
			"skygui-catalog-cache.json",
			"skygui-recent-searches.json",
			BazaarCatalog::isStaleLegacyApiName
	);
	private static final ItemCatalog CATALOG = INSTANCE;

	private static volatile boolean synced = false;

	private BazaarCatalog() {}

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
		SkyGUI.LOGGER.info("Loaded {} Bazaar items from local database ({})", stacks.size(), db.dbVersion());
	}

	public static String formatFallbackProductName(String productId) {
		if (productId == null || productId.isBlank()) {
			return "";
		}
		String upper = productId.trim().toUpperCase(Locale.ROOT);
		if (upper.startsWith("SHARD_")) {
			return SkyblockApiClient.formatId(upper.substring("SHARD_".length())) + " Shard";
		}
		if (upper.startsWith("ESSENCE_")) {
			return SkyblockApiClient.formatId(upper.substring("ESSENCE_".length())) + " Essence";
		}
		if (upper.startsWith("ENCHANTMENT_")) {
			String rest = upper.substring("ENCHANTMENT_".length());
			int lastUnderscore = rest.lastIndexOf('_');
			if (lastUnderscore > 0 && isDigits(rest.substring(lastUnderscore + 1))) {
				rest = rest.substring(0, lastUnderscore);
			}
			if (rest.startsWith("ULTIMATE_")
					&& !rest.equals("ULTIMATE_WISE")
					&& !rest.equals("ULTIMATE_JERRY")) {
				rest = rest.substring("ULTIMATE_".length());
			}
			return SkyblockApiClient.formatId(rest);
		}
		if (upper.endsWith("_GEM")) {
			return SkyblockApiClient.formatId(upper.substring(0, upper.length() - "_GEM".length())) + " Gemstone";
		}
		return SkyblockApiClient.formatId(upper);
	}

	public static boolean isStaleLegacyApiName(String name) {
		if (name == null || name.isBlank()) {
			return false;
		}
		String lower = name.trim().toLowerCase(Locale.ROOT);
		return lower.startsWith("shard ")
				|| lower.startsWith("essence ")
				|| lower.startsWith("enchantment ");
	}

	private static boolean isDigits(String token) {
		if (token.isEmpty()) {
			return false;
		}
		for (int i = 0; i < token.length(); i++) {
			if (!Character.isDigit(token.charAt(i))) {
				return false;
			}
		}
		return true;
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
