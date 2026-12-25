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
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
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
import java.util.function.Predicate;

public final class ItemCatalog {
	private static final int MAX_RECENT_SEARCHES = 20;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type LIST_TYPE = new TypeToken<List<String>>() {}.getType();

	private final Path catalogFile;
	private final Path recentFile;
	private final Predicate<String> staleApiNameFilter;
	private final Map<String, SearchPopup.Entry> entries = java.util.Collections.synchronizedMap(new LinkedHashMap<>());
	private final List<String> recentSearches = new ArrayList<>();
	private final List<Runnable> updateListeners = new ArrayList<>();
	private volatile boolean catalogLoaded = false;
	private volatile boolean recentLoaded = false;

	public ItemCatalog(String catalogFileName, String recentFileName) {
		this(catalogFileName, recentFileName, null);
	}

	public ItemCatalog(String catalogFileName, String recentFileName, Predicate<String> staleApiNameFilter) {
		this.staleApiNameFilter = staleApiNameFilter;
		Path configDir = resolveConfigDir();
		if (configDir == null) {
			this.catalogFile = null;
			this.recentFile = null;
		} else {
			Path targetDir = configDir.resolve("skygui").resolve("catalogs");
			this.catalogFile = migrateIfNeeded(configDir.resolve(catalogFileName), targetDir.resolve(catalogFileName));
			this.recentFile = migrateIfNeeded(configDir.resolve(recentFileName), targetDir.resolve(recentFileName));
		}
	}

	private static Path resolveConfigDir() {
		try {
			FabricLoader loader = FabricLoader.getInstance();
			return loader != null ? loader.getConfigDir() : null;
		} catch (Throwable ignored) {
			return null;
		}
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
		ItemStack stack = new ItemStack(item);
		if (name != null && !name.isBlank()) {
			stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
		}
		this.entries.putIfAbsent(name.toLowerCase(Locale.ROOT), new SearchPopup.Entry(name, stack));
	}

	public void mergeAll(Map<String, Item> nameToItem) {
		Map<String, ItemStack> converted = new LinkedHashMap<>(nameToItem.size());
		for (Map.Entry<String, Item> e : nameToItem.entrySet()) {
			ItemStack stack = new ItemStack(e.getValue());
			stack.set(DataComponents.CUSTOM_NAME, Component.literal(e.getKey()));
			converted.put(e.getKey(), stack);
		}
		mergeStacks(converted);
	}

	public void applyBundledDatabase(String bundledVersion, Map<String, ItemStack> bundledItems) {
		ensureCatalogLoaded();
		boolean changed = false;

		synchronized (this.entries) {
			for (Map.Entry<String, ItemStack> e : bundledItems.entrySet()) {
				String name = e.getKey();
				ItemStack candidate = e.getValue();
				if (name == null || name.isBlank() || candidate == null || candidate.isEmpty()) {
					continue;
				}
				String key = name.toLowerCase(Locale.ROOT);
				SearchPopup.Entry existing = this.entries.get(key);
				if (existing == null || shouldUpgradeEntry(existing.icon(), candidate)) {
					ItemStack copy = candidate.copy();
					if (!copy.has(DataComponents.CUSTOM_NAME)) {
						copy.set(DataComponents.CUSTOM_NAME, Component.literal(name));
					}
					this.entries.put(key, new SearchPopup.Entry(name, copy));
					changed = true;
				}
			}
		}

		if (changed) {
			notifyUpdated();
		}
	}

	public void mergeStacks(Map<String, ItemStack> nameToStack) {
		ensureCatalogLoaded();
		boolean changed = false;
		synchronized (this.entries) {
			for (Map.Entry<String, ItemStack> e : nameToStack.entrySet()) {
				String name = e.getKey();
				ItemStack candidate = e.getValue();
				if (name == null || name.isBlank() || candidate == null || candidate.isEmpty()) {
					continue;
				}
				String key = name.toLowerCase(Locale.ROOT);
				SearchPopup.Entry existing = this.entries.get(key);
				if (existing == null || shouldUpgradeEntry(existing.icon(), candidate)) {
					ItemStack copy = candidate.copy();
					if (!copy.has(DataComponents.CUSTOM_NAME)) {
						copy.set(DataComponents.CUSTOM_NAME, Component.literal(name));
					}
					this.entries.put(key, new SearchPopup.Entry(name, copy));
					changed = true;
				}
			}
		}
		if (changed) {
			saveCatalog();
			notifyUpdated();
		}
	}

	public void removeStaleApiEntries(Iterable<String> staleNames) {
		ensureCatalogLoaded();
		boolean removed = false;
		synchronized (this.entries) {
			for (String raw : staleNames) {
				if (raw == null || raw.isBlank()) continue;
				String key = raw.toLowerCase(Locale.ROOT);
				SearchPopup.Entry existing = this.entries.get(key);
				if (existing != null && !existing.icon().has(DataComponents.LORE)) {
					this.entries.remove(key);
					removed = true;
				}
			}
		}
		if (removed) {
			saveCatalog();
			notifyUpdated();
		}
	}

	public void addUpdateListener(Runnable listener) {
		if (listener != null && !this.updateListeners.contains(listener)) {
			this.updateListeners.add(listener);
		}
	}

	public void removeUpdateListener(Runnable listener) {
		this.updateListeners.remove(listener);
	}

	private void notifyUpdated() {
		for (Runnable listener : List.copyOf(this.updateListeners)) {
			listener.run();
		}
	}

	private static boolean shouldUpgradeEntry(ItemStack existing, ItemStack candidate) {
		if (existing == null || existing.isEmpty()) {
			return true;
		}
		if (existing.has(DataComponents.LORE)) {
			return false;
		}
		if (!existing.has(DataComponents.CUSTOM_NAME) && candidate.has(DataComponents.CUSTOM_NAME)) {
			return true;
		}
		if (!existing.has(DataComponents.CUSTOM_DATA) && candidate.has(DataComponents.CUSTOM_DATA)) {
			return true;
		}
		if (!existing.has(DataComponents.ITEM_MODEL) && candidate.has(DataComponents.ITEM_MODEL)) {
			return true;
		}
		if (existing.is(Items.PAPER) && !candidate.is(Items.PAPER)) {
			return true;
		}
		if (existing.is(Items.PLAYER_HEAD) && !existing.has(DataComponents.PROFILE)
				&& candidate.is(Items.PLAYER_HEAD) && candidate.has(DataComponents.PROFILE)) {
			return true;
		}
		return !existing.hasFoil() && candidate.hasFoil();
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
		if (this.catalogFile == null || !Files.exists(this.catalogFile)) {
			return;
		}
		boolean purgedOnLoad = false;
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
				if (stack.isEmpty() || !stack.has(DataComponents.LORE)
						|| (this.staleApiNameFilter != null && this.staleApiNameFilter.test(name))) {
					purgedOnLoad = true;
					continue;
				}
				if (!stack.has(DataComponents.CUSTOM_NAME)) {
					stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
				}
				this.entries.putIfAbsent(name.toLowerCase(Locale.ROOT), new SearchPopup.Entry(name, stack));
			}
		} catch (Exception e) {
			SkyGUI.LOGGER.warn("Failed reading catalog cache: {}", this.catalogFile, e);
		}
		if (purgedOnLoad) {
			saveCatalog();
		}
	}

	private void saveCatalog() {
		if (this.catalogFile == null || !ItemJsonCodec.isRegistryReady()) {
			return;
		}
		try {
			JsonObject toSave = new JsonObject();
			synchronized (this.entries) {
				for (SearchPopup.Entry entry : this.entries.values()) {
					if (!entry.icon().has(DataComponents.LORE)) {
						continue;
					}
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
		if (this.recentFile == null || !Files.exists(this.recentFile)) {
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
		if (this.recentFile == null) {
			return;
		}
		try {
			Files.createDirectories(this.recentFile.getParent());
			Files.writeString(this.recentFile, GSON.toJson(this.recentSearches));
		} catch (IOException e) {
			SkyGUI.LOGGER.warn("Failed saving recent searches cache: {}", this.recentFile, e);
		}
	}
}
