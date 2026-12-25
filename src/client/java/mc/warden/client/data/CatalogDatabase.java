package mc.warden.client.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mc.warden.SkyGUI;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CatalogDatabase {
	public record EntryRecord(
			String id,
			String name,
			String material,
			int durability,
			String itemModel,
			String skin,
			boolean glowing,
			String color
	) {
		public SkyblockApiClient.SkyblockItem toSkyblockItem() {
			Item item = SkyblockApiClient.resolveMaterial(this.material, this.durability);
			return new SkyblockApiClient.SkyblockItem(
					this.id,
					this.name,
					item,
					"",
					this.skin,
					this.glowing,
					this.itemModel,
					this.color
			);
		}
	}

	public record LoadedDatabase(String dbVersion, List<EntryRecord> entries) {
		public static final LoadedDatabase EMPTY = new LoadedDatabase("", List.of());

		public boolean isEmpty() {
			return this.entries.isEmpty();
		}
	}

	private CatalogDatabase() {}

	public static LoadedDatabase loadResource(String resourcePath) {
		String normalized = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
		try (InputStream in = CatalogDatabase.class.getResourceAsStream(normalized)) {
			if (in == null) {
				SkyGUI.LOGGER.warn("Bundled SkyGUI catalog resource not found: {}", normalized);
				return LoadedDatabase.EMPTY;
			}
			String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
			return parse(json);
		} catch (Exception e) {
			SkyGUI.LOGGER.warn("Failed loading bundled SkyGUI catalog resource: {}", normalized, e);
			return LoadedDatabase.EMPTY;
		}
	}

	public static LoadedDatabase parse(String json) {
		if (json == null || json.isBlank()) {
			return LoadedDatabase.EMPTY;
		}
		JsonObject root = JsonParser.parseString(json).getAsJsonObject();
		String dbVersion = root.has("dbVersion") && root.get("dbVersion").isJsonPrimitive()
				? root.get("dbVersion").getAsString()
				: "";
		JsonArray arr = root.getAsJsonArray("entries");
		if (arr == null || arr.isEmpty()) {
			return new LoadedDatabase(dbVersion, List.of());
		}

		List<EntryRecord> entries = new ArrayList<>(arr.size());
		for (JsonElement el : arr) {
			if (!el.isJsonObject()) continue;
			JsonObject obj = el.getAsJsonObject();
			String id = str(obj, "id", "");
			String name = str(obj, "name", "");
			if (id.isEmpty() || name.isEmpty()) continue;

			String material = str(obj, "material", "PAPER");
			int durability = obj.has("durability") && obj.get("durability").isJsonPrimitive()
					? obj.get("durability").getAsInt()
					: 0;
			String itemModel = str(obj, "itemModel", "");
			String skin = str(obj, "skin", "");
			boolean glowing = obj.has("glowing") && obj.get("glowing").isJsonPrimitive()
					&& obj.get("glowing").getAsBoolean();
			String color = str(obj, "color", "");
			entries.add(new EntryRecord(id, name, material, durability, itemModel, skin, glowing, color));
		}
		return new LoadedDatabase(dbVersion, List.copyOf(entries));
	}

	public static Map<String, ItemStack> materializeStacks(LoadedDatabase db) {
		Map<String, ItemStack> map = new LinkedHashMap<>(db.entries().size());
		for (EntryRecord entry : db.entries()) {
			ItemStack stack = entry.toSkyblockItem().toItemStack();
			if (!stack.isEmpty()) {
				map.put(entry.name(), stack);
			}
		}
		return map;
	}

	private static String str(JsonObject obj, String key, String fallback) {
		return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsString() : fallback;
	}
}
