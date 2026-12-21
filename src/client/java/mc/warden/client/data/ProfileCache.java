package mc.warden.client.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mc.warden.SkyGUI;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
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

/**
 *  caching for equipped equipment (necklace,cloak,belt,gloves)
 */
public final class ProfileCache {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path LEGACY_CACHE_FILE =
			FabricLoader.getInstance().getConfigDir().resolve("skygui-profile-cache.json");
	private static final Path CACHE_FILE =
			FabricLoader.getInstance().getConfigDir().resolve("skygui").resolve("profile-cache.json");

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
			String text = message.getString();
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

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof ContainerScreen cs
					&& cs.getTitle().getString().toLowerCase(Locale.ROOT).contains("pets")) {
				syncFromPetsMenu(cs.getMenu());
			}
		});
	}

	private static void applyPetByName(String rawName) {
		if (rawName == null || rawName.isEmpty()) return;
		ensureLoaded();
		String key = SlotItemHelper.stripLevelPrefix(rawName).toLowerCase(Locale.ROOT);
		ItemStack known = KNOWN_PETS.get(key);
		if (known != null && !known.isEmpty()) {
			setActivePet(known);
			return;
		}
		ItemStack fallback = new ItemStack(Items.PLAYER_HEAD);
		fallback.set(DataComponents.CUSTOM_NAME, Component.literal(rawName));
		setActivePet(fallback);
	}

	private static void syncFromPetsMenu(AbstractContainerMenu menu) {
		ensureLoaded();
		int containerSlots = Math.max(0, menu.slots.size() - 36);
		boolean petsChanged = false;
		for (int i = 0; i < containerSlots; i++) {
			ItemStack stack = menu.getSlot(i).getItem();
			if (stack.isEmpty() || SlotItemHelper.isGlassPane(stack)) continue;
			String name = SlotItemHelper.stripLevelPrefix(stack.getHoverName().getString().trim());
			if (!name.isEmpty()) {
				String key = name.toLowerCase(Locale.ROOT);
				ItemStack prev = KNOWN_PETS.get(key);
				if (prev == null || !ItemStack.matches(prev, stack)) {
					KNOWN_PETS.put(key, stack.copy());
					petsChanged = true;
				}
			}
			if (stack.hasFoil()) {
				setActivePet(stack);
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
			String name = SlotItemHelper.stripLevelPrefix(next.getHoverName().getString().trim());
			if (!next.isEmpty() && !name.isEmpty() && next.getItem() != Items.BONE) {
				KNOWN_PETS.put(name.toLowerCase(Locale.ROOT), next);
			}
			save();
		}
	}

	public static ItemStack getActivePet() {
		ensureLoaded();
		return activePet;
	}

	private static void ensureLoaded() {
		if (loaded || !ItemJsonCodec.isRegistryReady()) {
			return;
		}
		loaded = true;
		if (!Files.exists(CACHE_FILE) && Files.exists(LEGACY_CACHE_FILE)) {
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
			if (root.has("activePet")) {
				activePet = ItemJsonCodec.decode(root.get("activePet"));
			}
			if (root.has("knownPets") && root.get("knownPets").isJsonObject()) {
				for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("knownPets").entrySet()) {
					ItemStack pet = ItemJsonCodec.decode(e.getValue());
					if (!pet.isEmpty()) {
						KNOWN_PETS.put(e.getKey().toLowerCase(Locale.ROOT), pet);
					}
				}
			}
		} catch (Exception e) {
			SkyGUI.LOGGER.warn("Failed to load profile cache", e);
		}
	}

	private static void save() {
		if (!ItemJsonCodec.isRegistryReady()) {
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
