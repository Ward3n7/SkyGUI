package mc.warden.client.gui.bazaar;

import com.google.gson.JsonObject;
import mc.warden.SkyGUI;
import mc.warden.client.data.ItemCatalog;
import mc.warden.client.data.SkyblockApiClient;
import mc.warden.client.gui.base.widgets.SearchPopup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public final class BazaarCatalog {
	public static final ItemCatalog INSTANCE =
			new ItemCatalog("skygui-catalog-cache.json", "skygui-recent-searches.json");
	private static final ItemCatalog CATALOG = INSTANCE;

	private static volatile boolean fetchStarted = false;

	public static void ensureSynced() {
		if (fetchStarted) {
			return;
		}
		fetchStarted = true;
		SkyblockApiClient.fetchItems().thenCombine(
				SkyblockApiClient.fetchJsonAsync(SkyblockApiClient.BAZAAR_ENDPOINT),
				(itemsMap, bazaarRoot) -> {
					if (bazaarRoot == null || !bazaarRoot.has("products")) {
						return 0;
					}
					JsonObject products = bazaarRoot.getAsJsonObject("products");
					Map<String, Item> resolved = new LinkedHashMap<>(products.size());
					for (String productId : products.keySet()) {
						SkyblockApiClient.SkyblockItem info = itemsMap.get(productId);
						if (info != null) {
							resolved.put(info.name(), info.icon());
						} else if (productId.startsWith("ENCHANTMENT_")) {
							resolved.put(
									SkyblockApiClient.formatId(productId.substring("ENCHANTMENT_".length())),
									Items.ENCHANTED_BOOK
							);
						} else {
							resolved.put(SkyblockApiClient.formatId(productId), Items.PAPER);
						}
					}
					CATALOG.mergeAll(resolved);
					return resolved.size();
				}
		).thenAccept(count -> {
			if (count > 0) {
				SkyGUI.LOGGER.info("Synced {} Bazaar items from Hypixel API", count);
			}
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
