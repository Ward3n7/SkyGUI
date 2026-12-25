package mc.warden.client.debug;

import mc.warden.client.gui.ScreenRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class MenuGalleryManager {
	private static List<MenuFixtureDumper.LoadedFixture> fixtures = List.of();
	private static int index = 0;
	private static boolean active = false;

	private MenuGalleryManager() {}

	public static void registerListeners() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (!active) {
				return;
			}
			ScreenKeyboardEvents.afterKeyPress(screen).register((s, keyEvent) -> {
				if (!active || fixtures.isEmpty()) {
					return;
				}
				int key = keyEvent.key();
				if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_N) {
					show(client, (index + 1) % fixtures.size());
				} else if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_P) {
					show(client, (index - 1 + fixtures.size()) % fixtures.size());
				} else if (key == GLFW.GLFW_KEY_ESCAPE) {
					active = false;
				}
			});
			ScreenEvents.remove(screen).register(removed -> {
				if (active && client.gui.screen() == null) {
					active = false;
				}
			});
		});
	}

	public static void openGallery(Minecraft client) {
		if (client == null || client.player == null) {
			return;
		}
		fixtures = MenuFixtureDumper.loadAllFixtures(client.player.getInventory());
		if (fixtures.isEmpty()) {
			client.player.sendOverlayMessage(Component.literal("[SkyGUI] No fixtures in " + MenuFixtureDumper.getDumpsDir() + " — press [D] or run /skygui dump first"));
			return;
		}
		active = true;
		show(client, 0);
	}

	public static boolean isActive() {
		return active;
	}

	private static void show(Minecraft client, int targetIndex) {
		if (client.player == null || fixtures.isEmpty()) {
			active = false;
			return;
		}
		index = Math.floorMod(targetIndex, fixtures.size());
		MenuFixtureDumper.LoadedFixture fixture = fixtures.get(index);
		Component title = Component.literal(fixture.title());
		Screen screen = ScreenRegistry.createGlobalForFixture(fixture.menu(), client.player.getInventory(), title);
		String screenLabel;
		if (screen != null) {
			screenLabel = screen.getClass().getSimpleName();
		} else {
			screen = new ContainerScreen(fixture.menu(), client.player.getInventory(), title);
			screenLabel = "Vanilla ContainerScreen";
		}
		client.gui.setScreen(screen);
		client.player.sendOverlayMessage(Component.literal(
				"[SkyGUI Gallery " + (index + 1) + "/" + fixtures.size() + "] "
						+ fixture.title() + " -> " + screenLabel + " (←/→ or P/N)"
		));
	}
}
