package mc.warden.client.data;

import com.google.common.collect.ImmutableMultimap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import mc.warden.SkyGUI;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ResolvableProfile;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.zip.GZIPInputStream;

public final class SkyblockApiClient {
	public static final String ITEMS_ENDPOINT = "https://api.hypixel.net/v2/resources/skyblock/items";
	public static final String BAZAAR_ENDPOINT = "https://api.hypixel.net/v2/skyblock/bazaar";

	public record SkyblockItem(
			String id,
			String name,
			Item icon,
			String category,
			String skinValue,
			boolean glowing,
			String itemModel,
			String color
	) {
		public SkyblockItem(String id, String name, Item icon, String category, String skinValue, boolean glowing) {
			this(id, name, icon, category, skinValue, glowing, "", "");
		}

		public SkyblockItem(String id, String name, Item icon, String category, String skinValue, boolean glowing, String itemModel) {
			this(id, name, icon, category, skinValue, glowing, itemModel, "");
		}

		public ItemStack toItemStack() {
			ItemStack stack = new ItemStack(this.icon);
			applySkyblockId(stack, this.id);
			if (this.name != null && !this.name.isBlank()) {
				stack.set(DataComponents.CUSTOM_NAME, Component.literal(this.name));
			}
			applyItemModelIfAvailable(stack, this.itemModel);
			applyDyedColor(stack, this.color);
			if (this.glowing) {
				stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
			}
			if (this.icon == Items.PLAYER_HEAD && this.skinValue != null && !this.skinValue.isEmpty()) {
				String encoded = encodeSkinPropertyValue(this.skinValue);
				if (encoded != null) {
					PropertyMap props = new PropertyMap(
							ImmutableMultimap.of("textures", new Property("textures", encoded))
					);
					UUID uuid = UUID.nameUUIDFromBytes(("SkyGUI:" + this.id).getBytes(StandardCharsets.UTF_8));
					GameProfile profile = new GameProfile(uuid, "", props);
					stack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile));
				}
			}
			return stack;
		}
	}

	public static int parseRgbString(String rgbColor) {
		if (rgbColor == null || rgbColor.isBlank()) {
			return -1;
		}
		String[] parts = rgbColor.trim().split(",");
		if (parts.length != 3) {
			return -1;
		}
		try {
			int r = Math.clamp(Integer.parseInt(parts[0].trim()), 0, 255);
			int g = Math.clamp(Integer.parseInt(parts[1].trim()), 0, 255);
			int b = Math.clamp(Integer.parseInt(parts[2].trim()), 0, 255);
			return (r << 16) | (g << 8) | b;
		} catch (NumberFormatException ignored) {
			return -1;
		}
	}

	public static void applyDyedColor(ItemStack stack, String rgbColor) {
		int rgb = parseRgbString(rgbColor);
		if (rgb >= 0 && stack != null && !stack.isEmpty()) {
			stack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb));
		}
	}

	public static void applySkyblockId(ItemStack stack, String skyblockId) {
		if (stack == null || stack.isEmpty() || skyblockId == null || skyblockId.isBlank()) {
			return;
		}
		CompoundTag tag = new CompoundTag();
		tag.putString("id", skyblockId);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
	}

	private static void applyItemModelIfAvailable(ItemStack stack, String itemModel) {
		if (stack == null || stack.isEmpty() || itemModel == null || itemModel.isBlank()) {
			return;
		}
		Identifier modelId = Identifier.tryParse(itemModel.trim());
		if (modelId == null) {
			return;
		}
		if ("minecraft".equals(modelId.getNamespace())) {
			stack.set(DataComponents.ITEM_MODEL, modelId);
			return;
		}
		try {
			Minecraft mc = Minecraft.getInstance();
			if (mc != null && mc.getResourceManager() != null) {
				Identifier itemDefId = Identifier.fromNamespaceAndPath(
						modelId.getNamespace(),
						"items/" + modelId.getPath() + ".json"
				);
				if (mc.getResourceManager().getResource(itemDefId).isPresent()) {
					stack.set(DataComponents.ITEM_MODEL, modelId);
				}
			}
		} catch (Throwable ignored) {
		}
	}

	private static final HttpClient HTTP = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(10))
			.followRedirects(HttpClient.Redirect.NORMAL)
			.build();

	private static final String[] DYE_BY_DAMAGE = {
			"ink_sac", "red_dye", "green_dye", "cocoa_beans",
			"lapis_lazuli", "purple_dye", "cyan_dye", "light_gray_dye",
			"gray_dye", "pink_dye", "lime_dye", "yellow_dye",
			"light_blue_dye", "magenta_dye", "orange_dye", "bone_meal"
	};
	private static final String[] FISH_BY_DAMAGE = {"cod", "salmon", "tropical_fish", "pufferfish"};
	private static final String[] WOOD_BY_DAMAGE = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
	private static final String[] SKULL_BY_DAMAGE = {
			"skeleton_skull", "wither_skeleton_skull", "zombie_head",
			"player_head", "creeper_head", "dragon_head"
	};
	private static final String[] DOUBLE_PLANT_BY_DAMAGE = {
			"sunflower", "lilac", "tall_grass", "large_fern", "rose_bush", "peony"
	};

	private static final Map<String, String> LEGACY_MATERIAL_MAP = Map.ofEntries(
			Map.entry("MELON", "melon_slice"),
			Map.entry("MELON_BLOCK", "melon"),
			Map.entry("SPECKLED_MELON", "glistering_melon_slice"),
			Map.entry("RED_ROSE", "poppy"),
			Map.entry("YELLOW_FLOWER", "dandelion"),
			Map.entry("WATER_LILY", "lily_pad"),
			Map.entry("EXP_BOTTLE", "experience_bottle"),
			Map.entry("EYE_OF_ENDER", "ender_eye"),
			Map.entry("ENDER_PORTAL_FRAME", "end_portal_frame"),
			Map.entry("SULPHUR", "gunpowder"),
			Map.entry("QUARTZ_ORE", "nether_quartz_ore"),
			Map.entry("NETHER_STALK", "nether_wart"),
			Map.entry("NETHER_WARTS", "nether_wart"),
			Map.entry("SNOW_BALL", "snowball"),
			Map.entry("FIREBALL", "fire_charge"),
			Map.entry("FIREWORK", "firework_rocket"),
			Map.entry("FIREWORK_CHARGE", "firework_star"),
			Map.entry("WATCH", "clock"),
			Map.entry("WORKBENCH", "crafting_table"),
			Map.entry("STORAGE_MINECART", "chest_minecart"),
			Map.entry("POWERED_MINECART", "furnace_minecart"),
			Map.entry("EXPLOSIVE_MINECART", "tnt_minecart"),
			Map.entry("HOPPER_MINECART", "hopper_minecart"),
			Map.entry("RAW_FISH", "cod"),
			Map.entry("COOKED_FISH", "cooked_cod"),
			Map.entry("RAW_BEEF", "beef"),
			Map.entry("RAW_CHICKEN", "chicken"),
			Map.entry("PORK", "porkchop"),
			Map.entry("GRILLED_PORK", "cooked_porkchop"),
			Map.entry("MUSHROOM_SOUP", "mushroom_stew"),
			Map.entry("CARROT_ITEM", "carrot"),
			Map.entry("POTATO_ITEM", "potato"),
			Map.entry("SEEDS", "wheat_seeds"),
			Map.entry("REEDS", "sugar_cane"),
			Map.entry("SUGAR_CANE_BLOCK", "sugar_cane"),
			Map.entry("CLAY_BRICK", "brick"),
			Map.entry("NETHER_BRICK_ITEM", "nether_brick"),
			Map.entry("HARD_CLAY", "terracotta"),
			Map.entry("STAINED_CLAY", "terracotta"),
			Map.entry("WOOL", "white_wool"),
			Map.entry("CARPET", "white_carpet"),
			Map.entry("STEP", "smooth_stone_slab"),
			Map.entry("WOOD_STEP", "oak_slab"),
			Map.entry("SMOOTH_BRICK", "stone_bricks"),
			Map.entry("MYCEL", "mycelium"),
			Map.entry("ENDER_STONE", "end_stone"),
			Map.entry("EMPTY_MAP", "map"),
			Map.entry("MAP", "filled_map"),
			Map.entry("BOOK_AND_QUILL", "writable_book"),
			Map.entry("DRAGONS_BREATH", "dragon_breath"),
			Map.entry("TOTEM", "totem_of_undying"),
			Map.entry("DIAMOND_BARDING", "diamond_horse_armor"),
			Map.entry("IRON_BARDING", "iron_horse_armor"),
			Map.entry("GOLD_BARDING", "golden_horse_armor"),
			Map.entry("GOLD_SWORD", "golden_sword"),
			Map.entry("GOLD_PICKAXE", "golden_pickaxe"),
			Map.entry("GOLD_AXE", "golden_axe"),
			Map.entry("GOLD_SPADE", "golden_shovel"),
			Map.entry("GOLD_HOE", "golden_hoe"),
			Map.entry("GOLD_HELMET", "golden_helmet"),
			Map.entry("GOLD_CHESTPLATE", "golden_chestplate"),
			Map.entry("GOLD_LEGGINGS", "golden_leggings"),
			Map.entry("GOLD_BOOTS", "golden_boots"),
			Map.entry("GOLD_PLATE", "light_weighted_pressure_plate"),
			Map.entry("IRON_PLATE", "heavy_weighted_pressure_plate"),
			Map.entry("WOOD_SWORD", "wooden_sword"),
			Map.entry("WOOD_PICKAXE", "wooden_pickaxe"),
			Map.entry("WOOD_AXE", "wooden_axe"),
			Map.entry("WOOD_SPADE", "wooden_shovel"),
			Map.entry("WOOD_HOE", "wooden_hoe"),
			Map.entry("WOOD_DOOR", "oak_door"),
			Map.entry("IRON_DOOR_BLOCK", "iron_door"),
			Map.entry("SIGN", "oak_sign"),
			Map.entry("BOAT", "oak_boat"),
			Map.entry("SLIME_BLOCK", "slime_block"),
			Map.entry("MOSSY_COBBLESTONE", "mossy_cobblestone"),
			Map.entry("STAINED_GLASS", "glass"),
			Map.entry("STAINED_GLASS_PANE", "glass_pane"),
			Map.entry("MONSTER_EGG", "pig_spawn_egg")
	);

	private static volatile CompletableFuture<Map<String, SkyblockItem>> itemsFuture;

	private SkyblockApiClient() {}

	public static CompletableFuture<Map<String, SkyblockItem>> fetchItems() {
		CompletableFuture<Map<String, SkyblockItem>> current = itemsFuture;
		if (current != null) {
			return current;
		}
		CompletableFuture<Map<String, SkyblockItem>> created = CompletableFuture.supplyAsync(() -> {
			try {
				String json = getJson(ITEMS_ENDPOINT);
				Map<String, SkyblockItem> parsed = parseItems(json);
				if (parsed.isEmpty()) {
					itemsFuture = null;
				}
				return parsed;
			} catch (Exception e) {
				SkyGUI.LOGGER.warn("Failed to fetch SkyBlock items from Hypixel API", e);
				itemsFuture = null;
				return Map.of();
			}
		});
		itemsFuture = created;
		return created;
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
		if (id == null || id.isBlank()) {
			return "";
		}
		String[] parts = id.toLowerCase(Locale.ROOT).split("_");
		StringBuilder sb = new StringBuilder();
		for (String part : parts) {
			if (part.isEmpty()) continue;
			if (!sb.isEmpty()) sb.append(' ');
			sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
		}
		return sb.toString();
	}

	public static String mapLegacyMaterialPath(String material, int durability) {
		if (material == null || material.isBlank()) {
			return "paper";
		}
		String upper = material.trim().toUpperCase(Locale.ROOT);
		int dmg = Math.max(0, durability);

		switch (upper) {
			case "INK_SACK":
				return dmg < DYE_BY_DAMAGE.length ? DYE_BY_DAMAGE[dmg] : "ink_sac";
			case "RAW_FISH":
				return dmg < FISH_BY_DAMAGE.length ? FISH_BY_DAMAGE[dmg] : "cod";
			case "COOKED_FISH":
				return dmg == 1 ? "cooked_salmon" : "cooked_cod";
			case "LOG":
				return dmg < 4 ? WOOD_BY_DAMAGE[dmg] + "_log" : "oak_log";
			case "LOG_2":
				return (dmg & 1) == 1 ? "dark_oak_log" : "acacia_log";
			case "WOOD":
				return dmg < WOOD_BY_DAMAGE.length ? WOOD_BY_DAMAGE[dmg] + "_planks" : "oak_planks";
			case "SAPLING":
				return dmg < WOOD_BY_DAMAGE.length ? WOOD_BY_DAMAGE[dmg] + "_sapling" : "oak_sapling";
			case "LEAVES":
				return dmg < 4 ? WOOD_BY_DAMAGE[dmg] + "_leaves" : "oak_leaves";
			case "LEAVES_2":
				return (dmg & 1) == 1 ? "dark_oak_leaves" : "acacia_leaves";
			case "COAL":
				return dmg == 1 ? "charcoal" : "coal";
			case "GOLDEN_APPLE":
				return dmg == 1 ? "enchanted_golden_apple" : "golden_apple";
			case "SKULL_ITEM":
				return dmg < SKULL_BY_DAMAGE.length ? SKULL_BY_DAMAGE[dmg] : "player_head";
			case "DOUBLE_PLANT":
				return dmg < DOUBLE_PLANT_BY_DAMAGE.length ? DOUBLE_PLANT_BY_DAMAGE[dmg] : "sunflower";
			case "QUARTZ_BLOCK":
				return switch (dmg) {
					case 1 -> "chiseled_quartz_block";
					case 2 -> "quartz_pillar";
					default -> "quartz_block";
				};
			case "SMOOTH_BRICK":
				return switch (dmg) {
					case 1 -> "mossy_stone_bricks";
					case 2 -> "cracked_stone_bricks";
					case 3 -> "chiseled_stone_bricks";
					default -> "stone_bricks";
				};
			case "PRISMARINE":
				return switch (dmg) {
					case 1 -> "prismarine_bricks";
					case 2 -> "dark_prismarine";
					default -> "prismarine";
				};
			case "SAND":
				return dmg == 1 ? "red_sand" : "sand";
			case "STONE":
				return switch (dmg) {
					case 1 -> "granite";
					case 2 -> "polished_granite";
					case 3 -> "diorite";
					case 4 -> "polished_diorite";
					case 5 -> "andesite";
					case 6 -> "polished_andesite";
					default -> "stone";
				};
			default:
				break;
		}

		String mapped = LEGACY_MATERIAL_MAP.get(upper);
		if (mapped != null) {
			return mapped;
		}
		if (upper.endsWith("_SPADE")) {
			String prefix = upper.substring(0, upper.length() - "_SPADE".length()).toLowerCase(Locale.ROOT);
			if (prefix.equals("gold")) prefix = "golden";
			if (prefix.equals("wood")) prefix = "wooden";
			return prefix + "_shovel";
		}
		if (upper.equals("GOLD_RECORD")) return "music_disc_13";
		if (upper.equals("GREEN_RECORD")) return "music_disc_cat";
		return upper.toLowerCase(Locale.ROOT);
	}

	public static Item resolveMaterial(String material, int durability) {
		String mapped = mapLegacyMaterialPath(material, durability);
		Identifier id = Identifier.tryParse("minecraft:" + mapped);
		Item item = id != null ? BuiltInRegistries.ITEM.getValue(id) : Items.AIR;
		return item != Items.AIR ? item : Items.PAPER;
	}

	public static Item resolveMaterial(String material) {
		return resolveMaterial(material, 0);
	}

	private static String getJson(String url) throws Exception {
		HttpRequest req = HttpRequest.newBuilder(URI.create(url))
				.timeout(Duration.ofSeconds(45))
				.header("User-Agent", "SkyGUI-Hub/1.0")
				.header("Accept-Encoding", "gzip")
				.GET()
				.build();
		HttpResponse<InputStream> res = HTTP.send(req, HttpResponse.BodyHandlers.ofInputStream());
		try (InputStream raw = res.body()) {
			if (res.statusCode() != 200) {
				throw new IllegalStateException("HTTP " + res.statusCode() + " from " + url);
			}
			String encoding = res.headers().firstValue("Content-Encoding").orElse("");
			InputStream decoded = encoding.toLowerCase(Locale.ROOT).contains("gzip")
					? new GZIPInputStream(raw)
					: raw;
			return new String(decoded.readAllBytes(), StandardCharsets.UTF_8);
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
			if (!el.isJsonObject()) continue;
			JsonObject obj = el.getAsJsonObject();
			if (!obj.has("id") || !obj.has("name")) continue;
			String id = obj.get("id").getAsString();
			String name = stripFormatting(obj.get("name").getAsString()).trim();
			if (name.isEmpty()) continue;

			String material = obj.has("material") && obj.get("material").isJsonPrimitive()
					? obj.get("material").getAsString()
					: "PAPER";
			int durability = obj.has("durability") && obj.get("durability").isJsonPrimitive()
					? obj.get("durability").getAsInt()
					: 0;
			String category = obj.has("category") && obj.get("category").isJsonPrimitive()
					? obj.get("category").getAsString()
					: "";
			String skinValue = extractSkinValue(obj.get("skin"));
			boolean glowing = obj.has("glowing") && obj.get("glowing").isJsonPrimitive()
					&& obj.get("glowing").getAsBoolean();
			String itemModel = obj.has("item_model") && obj.get("item_model").isJsonPrimitive()
					? obj.get("item_model").getAsString()
					: "";
			String color = obj.has("color") && obj.get("color").isJsonPrimitive()
					? obj.get("color").getAsString()
					: "";

			map.put(id, new SkyblockItem(
					id, name, resolveMaterial(material, durability), category, skinValue, glowing, itemModel, color
			));
		}
		return map;
	}

	private static String extractSkinValue(JsonElement skinEl) {
		if (skinEl == null || skinEl.isJsonNull()) {
			return "";
		}
		if (skinEl.isJsonPrimitive()) {
			return skinEl.getAsString().trim();
		}
		if (skinEl.isJsonObject()) {
			JsonObject skinObj = skinEl.getAsJsonObject();
			if (skinObj.has("value") && skinObj.get("value").isJsonPrimitive()) {
				return skinObj.get("value").getAsString().trim();
			}
		}
		return "";
	}

	public static String encodeSkinPropertyValue(String raw) {
		if (raw == null || raw.isBlank()) {
			return null;
		}
		String trimmed = raw.trim();
		if (isEncodedTextureJson(trimmed)) {
			return trimmed;
		}
		String url = trimmed.startsWith("http://") || trimmed.startsWith("https://")
				? trimmed
				: "http://textures.minecraft.net/texture/" + trimmed;
		String json = "{\"textures\":{\"SKIN\":{\"url\":\"" + url + "\"}}}";
		return Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
	}

	private static boolean isEncodedTextureJson(String candidate) {
		if (!candidate.startsWith("e") || candidate.length() < 16) {
			return false;
		}
		try {
			String decoded = new String(Base64.getDecoder().decode(candidate), StandardCharsets.UTF_8).trim();
			return decoded.startsWith("{") && decoded.contains("\"textures\"");
		} catch (IllegalArgumentException ignored) {
			return false;
		}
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
}
