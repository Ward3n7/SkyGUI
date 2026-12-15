package mc.warden.client.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mc.warden.SkyGUI;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Loadout is don't sync automatically with server,
 * the visuals of the loadouts is set once client wear the loadout
 * with this class it can saved and easly load again when the player sees the loadout.
 */
public final class LoadoutStorage {
	public static final int SLOT_COUNT = 13;
	private static final int FORMAT_VERSION = 3;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path LOADOUTS_DIR =
			FabricLoader.getInstance().getConfigDir().resolve("skygui").resolve("loadouts");

	private static final Map<String, LoadoutSnapshot> CACHE = new HashMap<>();
	private static boolean loadedFromDisk = false;

	public record LoadoutSnapshot(String key, String name, ItemStack[] items) {}

	private LoadoutStorage() {}

	public static String sanitizeKey(String rawName) {
		String cleaned = cleanDisplayName(rawName).toLowerCase(Locale.ROOT)
				.replaceAll("[^a-z0-9_\\-]+", "_")
				.replaceAll("^_+|_+$", "");
		return cleaned.isEmpty() ? "loadout" : cleaned;
	}

	public static String cleanDisplayName(String rawName) {
		if (rawName == null) return "";
		String s = rawName.trim();
		if (s.toLowerCase(Locale.ROOT).startsWith("loadout:")) {
			s = s.substring("loadout:".length()).trim();
		}
		s = s.replaceAll("\\s*\\((?:Equipped|Selected|Active)\\)\\s*$", "").trim();
		return s;
	}

	public static LoadoutSnapshot getByKey(String key) {
		ensureLoaded();
		return CACHE.get(key);
	}

	public static void syncIfChanged(String key, String rawName, ItemStack[] liveItems) {
		if (liveItems == null || liveItems.length < SLOT_COUNT) return;
		ensureLoaded();

		String displayName = cleanDisplayName(rawName);
		LoadoutSnapshot existing = CACHE.get(key);

		if (existing != null && existing.name().equals(displayName) && itemsEqual(existing.items(), liveItems)) {
			return;
		}

		ItemStack[] copy = new ItemStack[SLOT_COUNT];
		for (int i = 0; i < SLOT_COUNT; i++) {
			copy[i] = liveItems[i] == null ? ItemStack.EMPTY : liveItems[i].copy();
		}
		LoadoutSnapshot snapshot = new LoadoutSnapshot(key, displayName, copy);
		CACHE.put(key, snapshot);
		saveSnapshot(snapshot);
	}

	private static void ensureLoaded() {
		if (loadedFromDisk || !ItemJsonCodec.isRegistryReady()) return;
		loadedFromDisk = true;

		if (!Files.isDirectory(LOADOUTS_DIR)) {
			return;
		}
		try (var stream = Files.list(LOADOUTS_DIR)) {
			stream.filter(p -> p.toString().endsWith(".json")).forEach(LoadoutStorage::loadFile);
		} catch (IOException e) {
			SkyGUI.LOGGER.warn("Failed to list loadout files", e);
		}
	}

	private static void loadFile(Path path) {
		try {
			JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
			if (!root.has("formatVersion") || root.get("formatVersion").getAsInt() != FORMAT_VERSION) {
				return;
			}
			String name = root.has("name") ? root.get("name").getAsString() : path.getFileName().toString();
			String fileName = path.getFileName().toString();
			String key = root.has("key") ? root.get("key").getAsString()
					: (fileName.endsWith(".json") ? fileName.substring(0, fileName.length() - 5) : fileName);
			ItemStack[] items = ItemJsonCodec.decodeArray(
					root.has("items") && root.get("items").isJsonArray() ? root.getAsJsonArray("items") : null,
					SLOT_COUNT
			);
			CACHE.put(key, new LoadoutSnapshot(key, name, items));
		} catch (Exception e) {
			SkyGUI.LOGGER.warn("Failed to read loadout file {}", path.getFileName(), e);
		}
	}

	private static void saveSnapshot(LoadoutSnapshot snapshot) {
		if (!ItemJsonCodec.isRegistryReady()) return;
		try {
			Files.createDirectories(LOADOUTS_DIR);
			JsonObject root = new JsonObject();
			root.addProperty("formatVersion", FORMAT_VERSION);
			root.addProperty("key", snapshot.key());
			root.addProperty("name", snapshot.name());
			root.add("items", ItemJsonCodec.encodeArray(snapshot.items()));
			Files.writeString(LOADOUTS_DIR.resolve(snapshot.key() + ".json"), GSON.toJson(root));
		} catch (IOException e) {
			SkyGUI.LOGGER.warn("Failed to save loadout {}", snapshot.key(), e);
		}
	}

	private static boolean itemsEqual(ItemStack[] a, ItemStack[] b) {
		for (int i = 0; i < SLOT_COUNT; i++) {
			ItemStack sa = a[i] == null ? ItemStack.EMPTY : a[i];
			ItemStack sb = b[i] == null ? ItemStack.EMPTY : b[i];
			if (sa.isEmpty() != sb.isEmpty()) return false;
			if (!sa.isEmpty() && !ItemStack.isSameItemSameComponents(sa, sb)) return false;
		}
		return true;
	}
}
