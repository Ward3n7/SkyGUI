package mc.warden.client.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mc.warden.SkyGUI;
import mc.warden.client.gui.ScreenRegistry;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class ProfileCache {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path LEGACY_CACHE_FILE = resolvePath("skygui-profile-cache.json");
	private static final Path CACHE_FILE = resolveSubPath("skygui", "profile-cache.json");

	private static Path resolvePath(String file) {
		Path dir = resolveConfigDir();
		return dir != null ? dir.resolve(file) : null;
	}

	private static Path resolveSubPath(String sub, String file) {
		Path dir = resolveConfigDir();
		return dir != null ? dir.resolve(sub).resolve(file) : null;
	}

	private static Path resolveConfigDir() {
		try {
			FabricLoader loader = FabricLoader.getInstance();
			return loader != null ? loader.getConfigDir() : null;
		} catch (Throwable ignored) {
			return null;
		}
	}

	private static final ItemStack[] EQUIPMENT = {
			ItemStack.EMPTY,
			ItemStack.EMPTY,
			ItemStack.EMPTY,
			ItemStack.EMPTY
	};
	private static final Map<String, ItemStack> KNOWN_PETS = new HashMap<>();
	private static ItemStack activePet = ItemStack.EMPTY;
	private static boolean loaded = false;

	private ProfileCache() {}

	public static void registerListeners() {
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (overlay) return;
			String text = stripFormatting(message.getString()).trim();
			if (text.startsWith("You summoned your ") && text.endsWith("!")) {
				String petName = text.substring("You summoned your ".length(), text.length() - 1).trim();
				applyPetByName(petName);
			} else if (text.startsWith("Autopet equipped your ") && text.contains("!")) {
				int end = text.indexOf('!');
				String petName = text.substring("Autopet equipped your ".length(), end).trim();
				applyPetByName(petName);
			} else if (text.startsWith("You despawned your ")) {
				setActivePet(ItemStack.EMPTY);
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.gui.screen() instanceof ContainerScreen cs
					&& isOwnPetsMenuTitle(cs.getTitle().getString())) {
				syncFromPetsMenu(cs.getMenu());
			}
		});
	}

	public static boolean isOwnPetsMenuTitle(String rawTitle) {
		String lower = ScreenRegistry.normalizeTitle(rawTitle);
		if (lower.isEmpty() || lower.equals("offer pets") || lower.endsWith("'s pets")) {
			return false;
		}
		return lower.equals("pets") || lower.endsWith(" pets") || lower.startsWith("pets ");
	}

	public static String normalizePetKey(String rawName) {
		if (rawName == null) {
			return "";
		}
		String clean = MenuTextParsers.stripLevelPrefix(stripFormatting(rawName));
		int end = clean.length();
		while (end > 0) {
			char ch = clean.charAt(end - 1);
			if (Character.isWhitespace(ch) || ch == '✦' || ch == '✪' || ch == '✿' || ch == '★' || ch == '☆' || ch == '*') {
				end--;
			} else {
				break;
			}
		}
		return clean.substring(0, end).trim().toLowerCase(Locale.ROOT);
	}

	public static boolean hasRealPetIcon(ItemStack stack) {
		if (stack == null || stack.isEmpty() || stack.is(Items.BONE)) {
			return false;
		}
		return !stack.is(Items.PLAYER_HEAD) || stack.has(DataComponents.PROFILE);
	}

	private static String stripFormatting(String s) {
		if (s == null || s.indexOf('§') < 0) {
			return s == null ? "" : s;
		}
		StringBuilder sb = new StringBuilder(s.length());
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c == '§' && i + 1 < s.length()) {
				i++;
				continue;
			}
			sb.append(c);
		}
		return sb.toString();
	}

	private static void applyPetByName(String rawName) {
		if (rawName == null || rawName.isEmpty()) return;
		ensureLoaded();
		String key = normalizePetKey(rawName);
		if (key.isEmpty()) return;

		ItemStack known = KNOWN_PETS.get(key);
		if (hasRealPetIcon(known)) {
			ItemStack updated = known.copy();
			if (rawName.startsWith("[Lvl ")) {
				updated.set(DataComponents.CUSTOM_NAME, Component.literal(rawName));
			}
			setActivePet(updated);
			return;
		}

		if (hasRealPetIcon(activePet) && normalizePetKey(activePet.getHoverName().getString()).equals(key)) {
			return;
		}

		ItemStack fallback = new ItemStack(Items.BONE);
		fallback.set(DataComponents.CUSTOM_NAME, Component.literal(rawName));
		setActivePet(fallback);
	}

	private static void syncFromPetsMenu(AbstractContainerMenu menu) {
		ensureLoaded();
		int containerSlots = Math.max(0, menu.slots.size() - 36);
		if (containerSlots < 45) {
			return;
		}
		boolean petsChanged = false;
		for (int r = 1; r <= 4; r++) {
			for (int c = 1; c <= 7; c++) {
				int slotIdx = r * 9 + c;
				if (slotIdx >= containerSlots) continue;
				ItemStack stack = menu.getSlot(slotIdx).getItem();
				if (stack.isEmpty() || SlotItemHelper.isGlassPane(stack) || !hasRealPetIcon(stack)) {
					continue;
				}
				String key = normalizePetKey(stack.getHoverName().getString());
				if (!key.isEmpty()) {
					ItemStack prev = KNOWN_PETS.get(key);
					if (prev == null || !ItemStack.matches(prev, stack)) {
						KNOWN_PETS.put(key, stack.copy());
						petsChanged = true;
					}
				}
				if (stack.hasFoil() || SlotItemHelper.hasLoreContaining(stack, "click to despawn")) {
					setActivePet(stack);
				}
			}
		}
		if (petsChanged) {
			save();
		}
	}

	public static void setEquipment(int index, ItemStack stack) {
		ensureLoaded();
		if (index >= 0 && index < EQUIPMENT.length) {
			ItemStack next = stack == null ? ItemStack.EMPTY : stack.copy();
			if (!ItemStack.matches(EQUIPMENT[index], next)) {
				EQUIPMENT[index] = next;
				save();
			}
		}
	}

	public static ItemStack getEquipment(int index) {
		ensureLoaded();
		return (index >= 0 && index < EQUIPMENT.length) ? EQUIPMENT[index] : ItemStack.EMPTY;
	}

	public static void setActivePet(ItemStack stack) {
		ensureLoaded();
		ItemStack next = stack == null ? ItemStack.EMPTY : stack.copy();
		if (!ItemStack.matches(activePet, next)) {
			activePet = next;
			String key = normalizePetKey(next.getHoverName().getString());
			if (!key.isEmpty() && hasRealPetIcon(next)) {
				KNOWN_PETS.put(key, next.copy());
			}
			save();
		}
	}

	public static ItemStack getActivePet() {
		ensureLoaded();
		return activePet;
	}

	private static void ensureLoaded() {
		if (loaded || CACHE_FILE == null || !ItemJsonCodec.isRegistryReady()) {
			return;
		}
		loaded = true;
		if (LEGACY_CACHE_FILE != null && !Files.exists(CACHE_FILE) && Files.exists(LEGACY_CACHE_FILE)) {
			try {
				Files.createDirectories(CACHE_FILE.getParent());
				Files.move(LEGACY_CACHE_FILE, CACHE_FILE);
			} catch (IOException e) {
				SkyGUI.LOGGER.warn("Failed migrating legacy skygui-profile-cache.json", e);
			}
		}
		if (!Files.exists(CACHE_FILE)) {
			return;
		}
		try {
			JsonObject root = JsonParser.parseString(Files.readString(CACHE_FILE)).getAsJsonObject();
			if (root.has("equipment") && root.get("equipment").isJsonArray()) {
				ItemStack[] decoded = ItemJsonCodec.decodeArray(root.getAsJsonArray("equipment"), EQUIPMENT.length);
				System.arraycopy(decoded, 0, EQUIPMENT, 0, EQUIPMENT.length);
			}
			if (root.has("knownPets") && root.get("knownPets").isJsonObject()) {
				for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("knownPets").entrySet()) {
					ItemStack pet = ItemJsonCodec.decode(e.getValue());
					String normalizedKey = normalizePetKey(e.getKey());
					if (!normalizedKey.isEmpty() && hasRealPetIcon(pet)) {
						KNOWN_PETS.put(normalizedKey, pet);
					}
				}
			}
			if (root.has("activePet")) {
				activePet = ItemJsonCodec.decode(root.get("activePet"));
				if (!activePet.isEmpty() && !hasRealPetIcon(activePet)) {
					String key = normalizePetKey(activePet.getHoverName().getString());
					ItemStack known = KNOWN_PETS.get(key);
					if (hasRealPetIcon(known)) {
						ItemStack upgraded = known.copy();
						upgraded.set(DataComponents.CUSTOM_NAME, activePet.getHoverName());
						activePet = upgraded;
					}
				}
			}
		} catch (Exception e) {
			SkyGUI.LOGGER.warn("Failed to load profile cache", e);
		}
	}

	private static void save() {
		if (CACHE_FILE == null || !ItemJsonCodec.isRegistryReady()) {
			return;
		}
		try {
			JsonObject root = new JsonObject();
			root.add("equipment", ItemJsonCodec.encodeArray(EQUIPMENT));
			root.add("activePet", ItemJsonCodec.encode(activePet));
			JsonObject pets = new JsonObject();
			for (Map.Entry<String, ItemStack> e : KNOWN_PETS.entrySet()) {
				JsonElement encoded = ItemJsonCodec.encode(e.getValue());
				if (!encoded.isJsonNull()) {
					pets.add(e.getKey(), encoded);
				}
			}
			root.add("knownPets", pets);
			Files.createDirectories(CACHE_FILE.getParent());
			Files.writeString(CACHE_FILE, GSON.toJson(root));
		} catch (IOException e) {
			SkyGUI.LOGGER.warn("Failed to save profile cache", e);
		}
	}
}
