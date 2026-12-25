package mc.warden.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mc.warden.SkyGUI;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SkyGuiConfig {
	public static final String MOD_NAME = "SkyGUI";
	public static final String MOD_VERSION = resolveModVersion();

	private static String resolveModVersion() {
		try {
			FabricLoader loader = FabricLoader.getInstance();
			if (loader != null) {
				return loader.getModContainer("skygui")
						.map(mod -> mod.getMetadata().getVersion().getFriendlyString())
						.orElse("0.0.4");
			}
		} catch (Throwable ignored) {
		}
		return "0.0.4";
	}

	public enum GuiStyle {
		STYLED("Styled"),
		VANILLA("Vanilla");

		private final String label;

		GuiStyle(String label) {
			this.label = label;
		}

		public String label() {
			return this.label;
		}

		public GuiStyle toggled() {
			return this == STYLED ? VANILLA : STYLED;
		}
	}

	public enum Category {
		GENERAL("general", "General"),
		PROFILE_GEAR("profileGear", "Profile & Gear"),
		PROGRESSION("progression", "Progression"),
		MINING("mining", "Mining"),
		FORAGING("foraging", "Foraging"),
		ECONOMY_SHOPS("economyShops", "Economy & Shops"),
		STATIONS_UTILITIES("stationsUtilities", "Stations & Utilities");

		private final String key;
		private final String label;

		Category(String key, String label) {
			this.key = key;
			this.label = label;
		}

		public String key() {
			return this.key;
		}

		public String label() {
			return this.label;
		}
	}

	public enum ScreenOption {

		SKYBLOCK_MENU("skyblock_menu", Category.GENERAL, "", "SkyBlock Menu", "Main SkyBlock menu"),
		UNIVERSAL_MENUS("universal_menus", Category.GENERAL, "", "Universal Menus", "Auto-styled fallback for unbuilt server menus"),
		SIMPLE_MENUS("simple_menus", Category.GENERAL, "", "Sub-Menus", "Achievements, Collections, Rewards, Minions"),
		INVENTORY_EQUIPMENT("inventory_equipment", Category.GENERAL, "Inventory Overlay", "Equipment HUD", "Show Necklace, Cloak, Belt & Gloves in player inventory"),
		INVENTORY_PET("inventory_pet", Category.GENERAL, "Inventory Overlay", "Active Pet Button", "Show clickable Active Pet button in player inventory"),

		STATS_EQUIPMENT("stats_equipment", Category.PROFILE_GEAR, "Profile", "Stats & Equipment", "Profile stats & equipment"),
		STATS_BREAKDOWN("stats_breakdown", Category.PROFILE_GEAR, "Profile", "Stats Breakdown", "Scrollable stat cards"),
		ACTIVE_EFFECTS("active_effects", Category.PROFILE_GEAR, "Profile", "Active Effects", "Potion & booster cards"),
		LOADOUTS("loadouts", Category.PROFILE_GEAR, "Sets & Loadouts", "Loadouts", "Loadout cards & auto-synced presets"),
		ARMORSETS("wardrobe", Category.PROFILE_GEAR, "Sets & Loadouts", "Armor & Equipment Sets", "Wardrobe armor and equipment sets"),

		SKILLS("skills", Category.PROGRESSION, "Skills & Leveling", "Your Skills", "Skills cards & XP bars"),
		SKILL_DETAIL("skill_detail", Category.PROGRESSION, "Skills & Leveling", "Level & Tier Tracks", "Skills, Class Perks & Collections"),
		LEVELING("leveling", Category.PROGRESSION, "Skills & Leveling", "SkyBlock Leveling", "Leveling track & XP guide"),
		PETS("pets", Category.PROGRESSION, "Companions & Mobs", "Pets", "Pets grid & search popup"),
		BESTIARY("bestiary", Category.PROGRESSION, "Companions & Mobs", "Bestiary", "Bestiary, Milestones & mob categories"),

		HOTM("hotm", Category.MINING, "", "Heart of the Mountain", "Vertical advancement-style HOTM tree"),
		FORGE("forge", Category.MINING, "", "The Forge", "Forge slots, progress meters & timers"),

		HOTF("hotf", Category.FORAGING, "", "Heart of the Forest", "Vertical advancement-style HOTF tree"),

		BAZAAR("bazaar", Category.ECONOMY_SHOPS, "", "Bazaar", "Bazaar & order management"),
		AUCTION("auction", Category.ECONOMY_SHOPS, "", "Auction House", "Auction House & browser"),
		BANK("bank", Category.ECONOMY_SHOPS, "", "Bank", "Bank & deposit/withdraw sub-menus"),
		NPC_SHOPS("npc_shops", Category.ECONOMY_SHOPS, "", "NPC Shops", "Auto-styled NPC merchant & trade menus"),

		CRAFT_ITEM("craft_item", Category.STATIONS_UTILITIES, "Crafting & Tables", "Crafting Table", "Vanilla crafting table + VIP quick craft"),
		ANVIL("anvil", Category.STATIONS_UTILITIES, "Crafting & Tables", "Anvil", "Vanilla-style Anvil with combine button"),
		BREWING_STAND("brewing_stand", Category.STATIONS_UTILITIES, "Crafting & Tables", "Brewing Stand", "Vanilla-style Brewing Stand with timer"),
		ENCHANT_ITEM("enchant_item", Category.STATIONS_UTILITIES, "Crafting & Tables", "Enchant Item", "Scrollable enchantment cards & item slot"),
		EXPERIMENTATION("experimentation", Category.STATIONS_UTILITIES, "Crafting & Tables", "Experimentation Table", "Experimentation Table & minigames"),
		RECIPE_BOOK("recipe_book", Category.STATIONS_UTILITIES, "Tools & Island", "Recipe Book", "Recipe Book, category search & recipe previews"),
		BAGS("bags", Category.STATIONS_UTILITIES, "Tools & Island", "Bags & Storage", "Sack of Sacks, Quiver, Potion & Accessory Bag"),
		MINION("minion", Category.STATIONS_UTILITIES, "Tools & Island", "Minions", "Minion storage, upgrades & actions"),
		CALENDAR("calendar", Category.STATIONS_UTILITIES, "Tools & Island", "Calendar", "Monthly calendar & event popup");

		private final String key;
		private final Category category;
		private final String section;
		private final String label;
		private final String description;

		ScreenOption(String key, Category category, String section, String label, String description) {
			this.key = key;
			this.category = category;
			this.section = section;
			this.label = label;
			this.description = description;
		}

		public String key() {
			return this.key;
		}
		public Category category() {
			return this.category;
		}
		public String section() {
			return this.section;
		}
		public String label() {
			return this.label;
		}
		public String description() {
			return this.description;
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Path legacyConfigPath() {
		return resolveConfigPath("skygui.json");
	}
	private static Path configPath() {
		return resolveConfigPath("skygui", "config.json");
	}
	private static Path resolveConfigPath(String first, String... more) {
		try {
			FabricLoader loader = FabricLoader.getInstance();
			if (loader == null) {
				return null;
			}
			Path path = loader.getConfigDir().resolve(first);
			for (String part : more) {
				path = path.resolve(part);
			}
			return path;
		} catch (Throwable ignored) {
			return null;
		}
	}
	private static final Map<ScreenOption, GuiStyle> STYLES = new EnumMap<>(ScreenOption.class);
	private static boolean debugMode = false;

	static {
		for (ScreenOption option : ScreenOption.values()) {
			STYLES.put(option, GuiStyle.STYLED);
		}
	}

	public static GuiStyle getStyle(ScreenOption option) {
		return STYLES.getOrDefault(option, GuiStyle.STYLED);
	}

	public static boolean isStyled(ScreenOption option) {
		return getStyle(option) == GuiStyle.STYLED;
	}

	public static void setStyle(ScreenOption option, GuiStyle style) {
		STYLES.put(option, style);
		save();
	}

	public static boolean isDebugMode() {
		return debugMode;
	}

	public static boolean setDebugMode(boolean enabled) {
		debugMode = enabled;
		save();
		return debugMode;
	}

	public static boolean toggleDebugMode() {
		return setDebugMode(!debugMode);
	}

	public static boolean isCategoryAllStyled(Category category) {
		for (ScreenOption option : ScreenOption.values()) {
			if (option.category() == category && !isStyled(option)) {
				return false;
			}
		}
		return true;
	}

	public static void setCategoryStyle(Category category, GuiStyle style) {
		for (ScreenOption option : ScreenOption.values()) {
			if (option.category() == category) {
				STYLES.put(option, style);
			}
		}
		save();
	}

	public static List<ScreenOption> getOptionsForCategory(Category category) {
		List<ScreenOption> list = new ArrayList<>();
		for (ScreenOption option : ScreenOption.values()) {
			if (option.category() == category) {
				list.add(option);
			}
		}
		return list;
	}

	public static List<String> getSectionsForCategory(Category category) {
		Set<String> sections = new LinkedHashSet<>();
		for (ScreenOption option : ScreenOption.values()) {
			if (option.category() == category) {
				sections.add(option.section());
			}
		}
		return new ArrayList<>(sections);
	}

	public static void load() {
		Path cfgPath = configPath();
		if (cfgPath == null) {
			return;
		}
		Path legacyPath = legacyConfigPath();
		if (!Files.exists(cfgPath) && legacyPath != null && Files.exists(legacyPath)) {
			try {
				Files.createDirectories(cfgPath.getParent());
				Files.move(legacyPath, cfgPath);
			} catch (IOException e) {
				SkyGUI.LOGGER.warn("Failed migrating legacy skygui.json to config/skygui/config.json", e);
			}
		}
		if (!Files.exists(cfgPath)) {
			save();
			return;
		}
		try {
			String raw = Files.readString(cfgPath);
			JsonObject root = JsonParser.parseString(raw).getAsJsonObject();
			if (root.has("debugMode") && root.get("debugMode").isJsonPrimitive()) {
				debugMode = root.get("debugMode").getAsBoolean();
			}

			JsonObject legacyScreens = root.has("screens") && root.get("screens").isJsonObject()
					? root.getAsJsonObject("screens")
					: root;
			for (ScreenOption option : ScreenOption.values()) {
				JsonObject categoryObj = root.has(option.category().key()) && root.get(option.category().key()).isJsonObject()
						? root.getAsJsonObject(option.category().key())
						: null;

				JsonElement elem = categoryObj != null && categoryObj.has(option.key())
						? categoryObj.get(option.key())
						: (legacyScreens.has(option.key()) ? legacyScreens.get(option.key()) : null);

				if (elem != null && elem.isJsonPrimitive()) {
					try {
						STYLES.put(option, GuiStyle.valueOf(elem.getAsString()));
					} catch (IllegalArgumentException ignored) {
						STYLES.put(option, GuiStyle.STYLED);
					}
				}
			}
		} catch (Exception e) {
			SkyGUI.LOGGER.warn("Failed loading the skygui config.", e);
		}
	}

	public static void save() {
		try {
			Path cfgPath = configPath();
			if (cfgPath == null) {
				return;
			}
			Files.createDirectories(cfgPath.getParent());
			JsonObject root = new JsonObject();
			root.addProperty("version", MOD_VERSION);
			root.addProperty("debugMode", debugMode);

			for (Category category : Category.values()) {
				JsonObject catObj = new JsonObject();
				for (ScreenOption option : ScreenOption.values()) {
					if (option.category() == category) {
						catObj.addProperty(option.key(), getStyle(option).name());
					}
				}
				root.add(category.key(), catObj);
			}

			Files.writeString(cfgPath, GSON.toJson(root));
		} catch (IOException e) {
			SkyGUI.LOGGER.warn("Failed saving skygui config.", e);
		}
	}
}
