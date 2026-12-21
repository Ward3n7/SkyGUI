package mc.warden.client.debug;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mc.warden.SkyGUI;
import mc.warden.client.config.SkyGuiConfig;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class MenuFixtureDumper {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Path DUMPS_DIR = FabricLoader.getInstance().getConfigDir().resolve("skygui").resolve("dumps");
	private static final int PLAYER_INV_SLOTS = 36;

	private static String lastTitle = "";
	private static JsonObject lastSnapshot = null;

	public record LoadedFixture(Path path, String title, int containerSize, ChestMenu menu) {}

	private MenuFixtureDumper() {}

	public static void registerListeners() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof AbstractContainerScreen<?> cs && !(screen instanceof mc.warden.client.gui.base.screens.BaseScreen) && cs.getMenu() instanceof ChestMenu) {
				ScreenEvents.remove(screen).register(removed -> captureSnapshot(client, cs.getMenu(), cs.getTitle()));
			}
		});
	}

	public static void captureSnapshot(Minecraft client, AbstractContainerMenu menu, Component title) {
		if (menu == null || title == null) {
			return;
		}
		int containerSize = Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS);
		if (containerSize == 0) {
			return;
		}
		String playerName = getPlayerName(client);
		lastTitle = scrubText(title.getString(), playerName);
		lastSnapshot = buildJson(menu, title, playerName);
	}

	public static JsonObject buildJson(AbstractContainerMenu menu, Component title, String playerName) {
		int containerSize = Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS);
		JsonObject root = new JsonObject();
		root.addProperty("modVersion", SkyGuiConfig.MOD_VERSION);
		root.addProperty("title", scrubText(title != null ? title.getString() : "", playerName));
		root.addProperty("containerSize", containerSize);

		JsonArray slotsArr = new JsonArray();
		for (int i = 0; i < containerSize; i++) {
			ItemStack stack = menu.getSlot(i).getItem();
			if (stack.isEmpty()) {
				continue;
			}
			JsonObject slotObj = new JsonObject();
			slotObj.addProperty("index", i);
			slotObj.addProperty("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
			if (stack.getCount() != 1) {
				slotObj.addProperty("count", stack.getCount());
			}
			slotObj.addProperty("name", scrubText(stack.getHoverName().getString(), playerName));

			ItemLore lore = stack.get(DataComponents.LORE);
			if (lore != null && !lore.lines().isEmpty()) {
				JsonArray loreArr = new JsonArray();
				for (Component line : lore.lines()) {
					loreArr.add(scrubText(line.getString(), playerName));
				}
				slotObj.add("lore", loreArr);
			}
			slotsArr.add(slotObj);
		}
		root.add("slots", slotsArr);
		return root;
	}

	public static Path dumpMenu(Minecraft client, AbstractContainerMenu menu, Component title) throws IOException {
		String playerName = getPlayerName(client);
		JsonObject json = buildJson(menu, title, playerName);
		return writeJson(json.get("title").getAsString(), json);
	}

	public static Path dumpLastMenu(Minecraft client) throws IOException {
		if (lastSnapshot == null) {
			return null;
		}
		return writeJson(lastTitle, lastSnapshot);
	}

	public static void copyToClipboard(Minecraft client, AbstractContainerMenu menu, Component title) {
		if (client == null || menu == null) {
			return;
		}
		String playerName = getPlayerName(client);
		JsonObject json = buildJson(menu, title, playerName);
		String text = GSON.toJson(json);
		client.keyboardHandler.setClipboard(text);
		if (client.player != null) {
			client.player.sendOverlayMessage(Component.literal("[SkyGUI] Copied debug info for \"" + json.get("title").getAsString() + "\""));
		}
	}

	public static List<LoadedFixture> loadAllFixtures(Inventory playerInventory) {
		List<LoadedFixture> result = new ArrayList<>();
		if (!Files.exists(DUMPS_DIR)) {
			return result;
		}
		try (var stream = Files.list(DUMPS_DIR)) {
			List<Path> files = stream
					.filter(p -> p.toString().endsWith(".json"))
					.sorted(Comparator.comparing(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)))
					.toList();
			for (Path file : files) {
				try {
					LoadedFixture fixture = readFixture(file, playerInventory);
					if (fixture != null) {
						result.add(fixture);
					}
				} catch (Exception e) {
					SkyGUI.LOGGER.warn("Failed to load SkyGUI fixture {}", file, e);
				}
			}
		} catch (IOException e) {
			SkyGUI.LOGGER.warn("Failed to list SkyGUI fixtures in {}", DUMPS_DIR, e);
		}
		return result;
	}

	public static LoadedFixture readFixture(Path file, Inventory playerInventory) throws IOException {
		JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
		String title = root.has("title") ? root.get("title").getAsString() : file.getFileName().toString();
		int containerSize = root.has("containerSize") ? root.get("containerSize").getAsInt() : 54;
		int rows = Math.clamp((containerSize + 8) / 9, 1, 6);
		int actualSize = rows * 9;

		SimpleContainer container = new SimpleContainer(actualSize);
		if (root.has("slots") && root.get("slots").isJsonArray()) {
			for (JsonElement el : root.getAsJsonArray("slots")) {
				if (!el.isJsonObject()) continue;
				JsonObject slotObj = el.getAsJsonObject();
				int idx = slotObj.has("index") ? slotObj.get("index").getAsInt() : -1;
				if (idx < 0 || idx >= actualSize) continue;

				String idStr = slotObj.has("id") ? slotObj.get("id").getAsString() : "minecraft:stone";
				Identifier id = Identifier.tryParse(idStr);
				Item item = id != null ? BuiltInRegistries.ITEM.getValue(id) : Items.STONE;
				if (item == Items.AIR) item = Items.STONE;
				int count = slotObj.has("count") ? Math.max(1, Math.min(64, slotObj.get("count").getAsInt())) : 1;

				ItemStack stack = new ItemStack(item, count);
				if (slotObj.has("name")) {
					String name = slotObj.get("name").getAsString();
					stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));
				}
				if (slotObj.has("lore") && slotObj.get("lore").isJsonArray()) {
					List<Component> lines = new ArrayList<>();
					for (JsonElement lineEl : slotObj.getAsJsonArray("lore")) {
						lines.add(Component.literal(lineEl.getAsString()));
					}
					stack.set(DataComponents.LORE, new ItemLore(lines));
				}
				container.setItem(idx, stack);
			}
		}

		MenuType<ChestMenu> type = switch (rows) {
			case 1 -> MenuType.GENERIC_9x1;
			case 2 -> MenuType.GENERIC_9x2;
			case 3 -> MenuType.GENERIC_9x3;
			case 4 -> MenuType.GENERIC_9x4;
			case 5 -> MenuType.GENERIC_9x5;
			default -> MenuType.GENERIC_9x6;
		};
		ChestMenu menu = new ChestMenu(type, 0, playerInventory, container, rows);
		return new LoadedFixture(file, title, actualSize, menu);
	}

	public static Path getDumpsDir() {
		return DUMPS_DIR;
	}

	public static String sanitizeFileName(String raw) {
		if (raw == null || raw.isBlank()) {
			return "menu";
		}
		String cleaned = raw.toLowerCase(Locale.ROOT)
				.replaceAll("[^a-z0-9]+", "_")
				.replaceAll("^_+|_+$", "");
		return cleaned.isEmpty() ? "menu" : cleaned;
	}

	public static String scrubText(String text, String playerName) {
		if (text == null || text.isEmpty()) {
			return "";
		}
		if (playerName == null || playerName.isBlank()) {
			return text;
		}
		return Pattern.compile(Pattern.quote(playerName), Pattern.CASE_INSENSITIVE)
				.matcher(text)
				.replaceAll("<PLAYER>");
	}

	private static String getPlayerName(Minecraft client) {
		if (client != null && client.player != null) {
			return client.player.getGameProfile().name();
		}
		return "";
	}

	private static Path writeJson(String title, JsonObject json) throws IOException {
		Files.createDirectories(DUMPS_DIR);
		String base = sanitizeFileName(title);
		Path out = DUMPS_DIR.resolve(base + ".json");
		Files.writeString(out, GSON.toJson(json));
		return out;
	}
}
