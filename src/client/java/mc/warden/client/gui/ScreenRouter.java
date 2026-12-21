package mc.warden.client.gui;

import mc.warden.SkyGUI;
import mc.warden.client.gui.base.widgets.NumberInputScreen;
import mc.warden.client.gui.base.screens.BaseScreen;
import mc.warden.client.gui.base.screens.ChestGridScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

public final class ScreenRouter {
	@FunctionalInterface
	public interface ScreenFactory {
		Screen create(AbstractContainerMenu menu, Inventory playerInventory, Component title);
	}

	private record Route(
			Predicate<String> titleMatcher,
			ScreenFactory factory,
			boolean stickyFlow,
			BooleanSupplier enabled
	) {}

	private record MenuFallback(
			Predicate<AbstractContainerMenu> detector,
			Route route
	) {}

	private static final List<Route> ROUTES = new ArrayList<>();
	private static final List<MenuFallback> MENU_FALLBACKS = new ArrayList<>();
	private static Route activeFlowRoute = null;
	private static volatile AbstractContainerMenu bypassedMenu = null;

	private ScreenRouter() {}

	public static void register(Predicate<String> lowerTitleMatcher, ScreenFactory factory) {
		register(lowerTitleMatcher, factory, true, () -> true);
	}

	public static void register(Predicate<String> lowerTitleMatcher, ScreenFactory factory, boolean stickyFlow) {
		register(lowerTitleMatcher, factory, stickyFlow, () -> true);
	}

	public static void register(
			Predicate<String> lowerTitleMatcher,
			ScreenFactory factory,
			boolean stickyFlow,
			BooleanSupplier enabled
	) {
		ROUTES.add(new Route(lowerTitleMatcher, factory, stickyFlow, enabled));
	}

	public static void registerMenuFallback(Predicate<AbstractContainerMenu> menuDetector, ScreenFactory factory, BooleanSupplier enabled) {
		MENU_FALLBACKS.add(new MenuFallback(menuDetector, new Route(title -> false, factory, false, enabled)));
	}

	public static void registerNpcShopFallback(Predicate<AbstractContainerMenu> menuDetector, ScreenFactory factory, BooleanSupplier enabled) {
		registerMenuFallback(menuDetector, factory, enabled);
	}

	public static boolean isInFlow() {
		return activeFlowRoute != null;
	}

	public static Screen createForFixture(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		String lowerTitle = title.getString().toLowerCase(Locale.ROOT);
		if (isExcludedTitle(lowerTitle)) {
			return null;
		}
		Route matched = findMatchingRoute(lowerTitle);
		if (matched != null && matched.enabled().getAsBoolean()) {
			return matched.factory().create(menu, playerInventory, title);
		}
		for (MenuFallback fallback : MENU_FALLBACKS) {
			if (fallback.route().enabled().getAsBoolean() && fallback.detector().test(menu)) {
				return fallback.route().factory().create(menu, playerInventory, title);
			}
		}
		return null;
	}

	public static void fallbackToVanilla(
			Minecraft client,
			AbstractContainerMenu menu,
			Component title,
			String screenName,
			Throwable error
	) {
		String titleText = title != null ? title.getString() : "<unknown>";
		SkyGUI.LOGGER.error("SkyGUI screen {} failed on '{}' — falling back to vanilla", screenName, titleText, error);
		activeFlowRoute = null;
		bypassedMenu = menu;
		if (client != null && client.player != null && menu instanceof ChestMenu chestMenu) {
			client.gui.setScreen(new ContainerScreen(chestMenu, client.player.getInventory(), title));
		}
	}

	public static void init() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			SignSearchBridge.tick();
			if (client.gui.screen() == null && !SignSearchBridge.hasPendingSearch()) {
				activeFlowRoute = null;
				bypassedMenu = null;
			} else if (client.gui.screen() != null && client.gui.screen().getClass() == ContainerScreen.class) {
				tryApplyMenuFallback(client, (ContainerScreen) client.gui.screen());
			}
		});

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen.getClass() == ContainerScreen.class) {
				tryApplyMenuFallback(client, (ContainerScreen) screen);
			}
		});

		ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof AbstractSignEditScreen && (SignSearchBridge.hasPendingSearch() || isInFlow())) {
				return;
			}

			if (screen.getClass() == ContainerScreen.class) {
				ContainerScreen containerScreen = (ContainerScreen) screen;
				if (containerScreen.getMenu() == bypassedMenu) {
					return;
				}
				SignSearchBridge.clearAwaitingResult();
				String lowerTitle = containerScreen.getTitle().getString().toLowerCase(Locale.ROOT);
				if (isExcludedTitle(lowerTitle)) {
					activeFlowRoute = null;
					return;
				}
				Route matched = findMatchingRoute(lowerTitle);
				if (matched == null) {
					matched = activeFlowRoute;
				}
				if (matched != null && matched.enabled().getAsBoolean() && client.player != null) {
					activeFlowRoute = matched.stickyFlow() ? matched : null;
					client.gui.setScreen(matched.factory().create(
							containerScreen.getMenu(),
							client.player.getInventory(),
							containerScreen.getTitle()
					));
				} else if (matched != null && !matched.enabled().getAsBoolean()) {
					activeFlowRoute = null;
				} else {
					tryApplyMenuFallback(client, containerScreen);
				}
			} else if (!(screen instanceof BaseScreen)
					&& !(screen instanceof ChestGridScreen)
					&& !(screen instanceof NumberInputScreen)) {
				activeFlowRoute = null;
			}
		});
	}

	private static void tryApplyMenuFallback(Minecraft client, ContainerScreen containerScreen) {
		if (client.player == null || client.gui.screen() != containerScreen
				|| containerScreen.getMenu() == bypassedMenu
				|| containerScreen instanceof BaseScreen || containerScreen instanceof ChestGridScreen) {
			return;
		}
		String lowerTitle = containerScreen.getTitle().getString().toLowerCase(Locale.ROOT);
		if (isExcludedTitle(lowerTitle) || findMatchingRoute(lowerTitle) != null) {
			return;
		}
		for (MenuFallback fallback : MENU_FALLBACKS) {
			if (fallback.route().enabled().getAsBoolean()
					&& fallback.detector().test(containerScreen.getMenu())) {
				activeFlowRoute = fallback.route().stickyFlow() ? fallback.route() : null;
				client.gui.setScreen(fallback.route().factory().create(
						containerScreen.getMenu(),
						client.player.getInventory(),
						containerScreen.getTitle()
				));
				break;
			}
		}
	}

	private static boolean isExcludedTitle(String lowerTitle) {
		return lowerTitle.contains("chocolate")
				|| lowerTitle.contains("fast travel")
				|| lowerTitle.contains("travel")
				|| lowerTitle.contains("warp");
	}

	private static Route findMatchingRoute(String lowerTitle) {
		for (Route route : ROUTES) {
			if (route.titleMatcher().test(lowerTitle)) {
				return route;
			}
		}
		return null;
	}
}
