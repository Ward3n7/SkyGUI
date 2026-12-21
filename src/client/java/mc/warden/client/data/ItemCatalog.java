package mc.warden.client.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import mc.warden.SkyGUI;
import mc.warden.client.gui.base.widgets.SearchPopup;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Catalog of item for search.
 */
public final class ItemCatalog {
	private static final int MAX_RECENT_SEARCHES = 20;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type LIST_TYPE = new TypeToken<List<String>>() {}.getType();
	private static final Type MAP_TYPE = new TypeToken<Map<String, String>>() {}.getType();

	private final Path catalogFile;
	private final Path recentFile;
	private final Map<String, SearchPopup.Entry> entries = java.util.Collections.synchronizedMap(new LinkedHashMap<>());
	private final List<String> recentSearches = new ArrayList<>();
	private volatile boolean catalogLoaded = false;
	private volatile boolean recentLoaded = false;

	public ItemCatalog(String catalogFileName, String recentFileName) {
		Path configDir = FabricLoader.getInstance().getConfigDir();
		Path targetDir = configDir.resolve("skygui").resolve("catalogs");
		this.catalogFile = migrateIfNeeded(configDir.resolve(catalogFileName), targetDir.resolve(catalogFileName));
		this.recentFile = migrateIfNeeded(configDir.resolve(recentFileName), targetDir.resolve(recentFileName));
	}

	private static Path migrateIfNeeded(Path legacyPath, Path targetPath) {
		if (!Files.exists(targetPath) && Files.exists(legacyPath)) {
			try {
				Files.createDirectories(targetPath.getParent());
				Files.move(legacyPath, targetPath);
			} catch (IOException e) {
				SkyGUI.LOGGER.warn("Failed migrating {} to {}", legacyPath, targetPath, e);
			}
		}
		return targetPath;
	}

	public void seed(Item item, String name) {
		ensureCatalogLoaded();
		this.entries.putIfAbsent(name.toLowerCase(Locale.ROOT), new SearchPopup.Entry(name, new ItemStack(item)));
	}

	public void mergeAll(Map<String, Item> nameToItem) {
		ensureCatalogLoaded();
		boolean added = false;
		synchronized (this.entries) {
			for (Map.Entry<String, Item> e : nameToItem.entrySet()) {
				String key = e.getKey().toLowerCase(Locale.ROOT);
				if (!this.entries.containsKey(key)) {
					this.entries.put(key, new SearchPopup.Entry(e.getKey(), new ItemStack(e.getValue())));
					added = true;
				}
			}
		}
		if (added) {
			saveCatalog();
		}
	}

	public void record(ItemStack stack) {
		ensureCatalogLoaded();
		if (stack == null || stack.isEmpty()) {
			return;
		}
		String name = stack.getHoverName().getString().trim();
		if (name.isEmpty()) {
			return;
		}
		String key = name.toLowerCase(Locale.ROOT);
		SearchPopup.Entry prev = this.entries.get(key);
		boolean shouldSave = prev == null || prev.icon().getComponentsPatch().isEmpty();
		this.entries.put(key, new SearchPopup.Entry(name, stack.copy()));
		if (shouldSave) {
			saveCatalog();
		}
	}

	public void addRecentSearch(String query) {
		ensureRecentLoaded();
		String trimmed = query == null ? "" : query.trim();
		if (trimmed.isEmpty()) {
			return;
		}
		this.recentSearches.removeIf(s -> s.equalsIgnoreCase(trimmed));
		this.recentSearches.addFirst(trimmed);
		while (this.recentSearches.size() > MAX_RECENT_SEARCHES) {
			this.recentSearches.removeLast();
		}
		saveRecentSearches();
	}

	public void removeRecentSearch(String query) {
		ensureRecentLoaded();
		if (query == null) {
			return;
		}
		if (this.recentSearches.removeIf(s -> s.equalsIgnoreCase(query.trim()))) {
			saveRecentSearches();
		}
	}

	public List<SearchPopup.Entry> getRecentSearches() {
		ensureCatalogLoaded();
		ensureRecentLoaded();
		List<SearchPopup.Entry> result = new ArrayList<>(this.recentSearches.size());
		for (String query : this.recentSearches) {
			SearchPopup.Entry known = this.entries.get(query.toLowerCase(Locale.ROOT));
			result.add(known != null ? known : new SearchPopup.Entry(query, new ItemStack(Items.OAK_SIGN)));
		}
		return result;
	}

	public List<SearchPopup.Entry> search(String query) {
		ensureCatalogLoaded();
		String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
		if (q.isEmpty()) {
			return getRecentSearches();
		}

		List<SearchPopup.Entry> startsWith = new ArrayList<>();
		List<SearchPopup.Entry> contains = new ArrayList<>();
		synchronized (this.entries) {
			for (SearchPopup.Entry entry : this.entries.values()) {
				String lower = entry.name().toLowerCase(Locale.ROOT);
				if (lower.startsWith(q)) {
					startsWith.add(entry);
				} else if (lower.contains(q)) {
					contains.add(entry);
				}
			}
		}
		startsWith.addAll(contains);
		return startsWith;
	}

	private void ensureCatalogLoaded() {
		if (this.catalogLoaded || !ItemJsonCodec.isRegistryReady()) {
			return;
		}
		this.catalogLoaded = true;
		if (!Files.exists(this.catalogFile)) {
			return;
		}
		try {
			JsonElement parsed = JsonParser.parseString(Files.readString(this.catalogFile));
			if (!parsed.isJsonObject()) return;
			for (Map.Entry<String, JsonElement> e : parsed.getAsJsonObject().entrySet()) {
				String name = e.getKey();
				JsonElement val = e.getValue();
				if (name == null || name.isBlank() || val == null || val.isJsonNull()) continue;

				ItemStack stack = ItemStack.EMPTY;
				if (val.isJsonObject()) {
					stack = ItemJsonCodec.decode(val);
				} else if (val.isJsonPrimitive()) {
					Identifier id = Identifier.tryParse(val.getAsString());
					Item item = id != null ? BuiltInRegistries.ITEM.getValue(id) : Items.AIR;
					if (item != Items.AIR) stack = new ItemStack(item);
				}
				if (stack.isEmpty()) stack = new ItemStack(Items.OAK_SIGN);
				this.entries.putIfAbsent(name.toLowerCase(Locale.ROOT), new SearchPopup.Entry(name, stack));
			}
		} catch (Exception e) {
			SkyGUI.LOGGER.warn("Failed reading catalog cache: {}", this.catalogFile, e);
		}
	}

	private void saveCatalog() {
		if (!ItemJsonCodec.isRegistryReady()) {
			return;
		}
		try {
			JsonObject toSave = new JsonObject();
			synchronized (this.entries) {
				for (SearchPopup.Entry entry : this.entries.values()) {
					JsonElement encoded = ItemJsonCodec.encode(entry.icon());
					if (!encoded.isJsonNull()) {
						toSave.add(entry.name(), encoded);
					}
				}
			}
			Files.createDirectories(this.catalogFile.getParent());
			Files.writeString(this.catalogFile, GSON.toJson(toSave));
		} catch (IOException e) {
			SkyGUI.LOGGER.warn("Failed saving catalog cache: {}", this.catalogFile, e);
		}
	}

	private void ensureRecentLoaded() {
		if (this.recentLoaded) {
			return;
		}
		this.recentLoaded = true;
		if (!Files.exists(this.recentFile)) {
			return;
		}
		try {
			String json = Files.readString(this.recentFile);
			List<String> loaded = GSON.fromJson(json, LIST_TYPE);
			if (loaded != null) {
				for (String s : loaded) {
					if (s != null && !s.isBlank() && this.recentSearches.size() < MAX_RECENT_SEARCHES) {
						this.recentSearches.add(s.trim());
					}
				}
			}
		} catch (Exception e) {
			SkyGUI.LOGGER.warn("Failed reading recent searches cache: {}", this.recentFile, e);
		}
	}

	private void saveRecentSearches() {
		try {
			Files.createDirectories(this.recentFile.getParent());
			Files.writeString(this.recentFile, GSON.toJson(this.recentSearches));
		} catch (IOException e) {
			SkyGUI.LOGGER.warn("Failed saving recent searches cache: {}", this.recentFile, e);
		}
	}
}
