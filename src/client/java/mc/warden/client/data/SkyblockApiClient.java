package mc.warden.client.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mc.warden.SkyGUI;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
* Client-side necessary featching for items, bazzar and other important data from skyblock api.
 */
public final class SkyblockApiClient {
	public static final String ITEMS_ENDPOINT = "https://api.hypixel.net/v2/resources/skyblock/items";
	public static final String BAZAAR_ENDPOINT = "https://api.hypixel.net/v2/skyblock/bazaar";

	public record SkyblockItem(String id, String name, Item icon, String category) {}

	private static final Map<String, String> LEGACY_MATERIAL_MAP = Map.ofEntries(
			Map.entry("SKULL_ITEM", "player_head"),
			Map.entry("INK_SACK", "ink_sac"),
			Map.entry("LOG", "oak_log"),
			Map.entry("LOG_2", "acacia_log"),
			Map.entry("MELON", "melon_slice"),
			Map.entry("SPECKLED_MELON", "glistering_melon_slice"),
			Map.entry("RED_ROSE", "poppy"),
			Map.entry("WATER_LILY", "lily_pad"),
			Map.entry("EXP_BOTTLE", "experience_bottle"),
			Map.entry("STAINED_GLASS", "amethyst_shard"),
			Map.entry("STAINED_GLASS_PANE", "amethyst_shard")
	);

	private static volatile CompletableFuture<Map<String, SkyblockItem>> itemsFuture;

	private SkyblockApiClient() {}

	// extracting the item list for rest of the section.
	public static CompletableFuture<Map<String, SkyblockItem>> fetchItems() {
		if (itemsFuture != null) {
			return itemsFuture;
		}
		itemsFuture = CompletableFuture.supplyAsync(() -> {
			try {
				String json = getJson(ITEMS_ENDPOINT);
				return parseItems(json);
			} catch (Exception e) {
				SkyGUI.LOGGER.warn("Failed to fetch SkyBlock items from Hypixel API", e);
				return Map.of();
			}
		});
		return itemsFuture;
	}

	public static CompletableFuture<JsonObject> fetchJsonAsync(String url) {
		return CompletableFuture.supplyAsync(() -> {
			try {
				return JsonParser.parseString(getJson(url)).getAsJsonObject();
			} catch (Exception e) {
				SkyGUI.LOGGER.warn("Failed to fetch Hypixel API endpoint: {}", url, e);
				return null;
			}
		});
	}

	public static String formatId(String id) {
		String[] parts = id.toLowerCase(Locale.ROOT).split("_");
		StringBuilder sb = new StringBuilder();
		for (String part : parts) {
			if (part.isEmpty()) continue;
			if (!sb.isEmpty()) sb.append(' ');
			sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
		}
		return sb.toString();
	}

	private static String getJson(String url) throws Exception {
		try (HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build()) {
			HttpRequest req = HttpRequest.newBuilder(URI.create(url))
					.timeout(Duration.ofSeconds(12))
					.header("User-Agent", "SkyGUI-Hub/1.0")
					.GET()
					.build();
			HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
			if (res.statusCode() != 200) {
				throw new IllegalStateException("HTTP " + res.statusCode() + " from " + url);
			}
			return res.body();
		}
	}

	private static Map<String, SkyblockItem> parseItems(String itemsJson) {
		Map<String, SkyblockItem> map = new HashMap<>();
		JsonObject root = JsonParser.parseString(itemsJson).getAsJsonObject();
		JsonArray items = root.getAsJsonArray("items");
		if (items == null) {
			return map;
		}
		for (JsonElement el : items) {
			JsonObject obj = el.getAsJsonObject();
			if (!obj.has("id") || !obj.has("name")) continue;
			String id = obj.get("id").getAsString();
			String name = obj.get("name").getAsString();
			String material = obj.has("material") ? obj.get("material").getAsString() : "PAPER";
			String category = obj.has("category") ? obj.get("category").getAsString() : "";
			map.put(id, new SkyblockItem(id, name, resolveMaterial(material), category));
		}
		return map;
	}

	private static Item resolveMaterial(String material) {
		if (material == null || material.isBlank()) {
			return Items.PAPER;
		}
		String upper = material.toUpperCase(Locale.ROOT);
		String mapped = LEGACY_MATERIAL_MAP.getOrDefault(upper, material.toLowerCase(Locale.ROOT));
		Identifier id = Identifier.tryParse("minecraft:" + mapped);
		Item item = id != null ? BuiltInRegistries.ITEM.getValue(id) : Items.AIR;
		return item != Items.AIR ? item : Items.PAPER;
	}
}
