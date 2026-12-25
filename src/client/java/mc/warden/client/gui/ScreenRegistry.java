package mc.warden.client.gui;

import mc.warden.SkyGUI;
import mc.warden.client.gui.base.widgets.NumberInputScreen;
import mc.warden.client.gui.core.SignSearchBridge;
import mc.warden.client.gui.core.SkyGuiScreen;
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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class ScreenRegistry {
	@FunctionalInterface
	public interface ScreenFactory {
		Screen create(AbstractContainerMenu menu, Inventory playerInventory, Component title);
	}

	public enum MatchType {
		EXCLUDED,
		EXACT,
		PATTERN,
		SCOPED_FLOW,
		FALLBACK
	}

	public enum ScopeBehavior {
		CLEAR,
		ENTER,
		PRESERVE
	}

	public record Resolution(String routeId, MatchType matchType, ScreenFactory factory, ScopeBehavior scopeBehavior) {
		public boolean opensScope() {
			return this.scopeBehavior == ScopeBehavior.ENTER;
		}
	}

	private record ExactRoute(String id, String exactLowerTitle, ScreenFactory factory, BooleanSupplier enabled, ScopeBehavior scopeBehavior) {}
	private record PatternRoute(String id, Predicate<String> matcher, ScreenFactory factory, BooleanSupplier enabled, ScopeBehavior scopeBehavior) {}
	private record ScopedFlowRoute(String id, String parentScopeId, Predicate<String> matcher, ScreenFactory factory, BooleanSupplier enabled) {}
	private record FallbackRoute(String id, Predicate<AbstractContainerMenu> detector, ScreenFactory factory, BooleanSupplier enabled) {}

	private final List<Predicate<String>> exclusions = new ArrayList<>();
	private final List<ExactRoute> exactRoutes = new ArrayList<>();
	private final List<PatternRoute> patternRoutes = new ArrayList<>();
	private final List<ScopedFlowRoute> scopedFlowRoutes = new ArrayList<>();
	private final List<FallbackRoute> fallbackRoutes = new ArrayList<>();
	private final List<Runnable> sessionResetListeners = new ArrayList<>();

	private String activeScopeId = null;
	private int nullScreenTicks = 0;
	private static volatile ScreenRegistry globalRegistry = null;
	private static volatile AbstractContainerMenu bypassedMenu = null;
	private static final Set<String> RUNTIME_BYPASS_LOGGED = new HashSet<>();

	public ScreenRegistry() {}

	public static void setGlobal(ScreenRegistry registry) {
		globalRegistry = registry;
	}

	public static boolean isGlobalInFlow() {
		ScreenRegistry reg = globalRegistry;
		return reg != null && reg.activeScopeId != null;
	}

	public static Screen createGlobalForFixture(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		ScreenRegistry reg = globalRegistry;
		if (reg == null) {
			return null;
		}
		Resolution res = reg.resolve(title != null ? title.getString() : "", menu, null);
		if (res == null || res.matchType() == MatchType.EXCLUDED || res.factory() == null) {
			return null;
		}
		return res.factory().create(menu, playerInventory, title);
	}

	public static ScreenRegistry createWithDefaultExclusions() {
		ScreenRegistry registry = new ScreenRegistry();
		registry.exclude(lower -> lower.contains("chocolate"))
				.exclude(lower -> lower.contains("fast travel"))
				.exclude(lower -> lower.contains("travel"))
				.exclude(lower -> lower.contains("warp"));
		return registry;
	}

	public ScreenRegistry exclude(Predicate<String> lowerTitleMatcher) {
		this.exclusions.add(lowerTitleMatcher);
		return this;
	}

	public ScreenRegistry exact(String id, String exactTitle, ScreenFactory factory, BooleanSupplier enabled) {
		return exact(id, exactTitle, factory, enabled, ScopeBehavior.CLEAR);
	}

	public ScreenRegistry exact(String id, String exactTitle, ScreenFactory factory, BooleanSupplier enabled, boolean opensScope) {
		return exact(id, exactTitle, factory, enabled, opensScope ? ScopeBehavior.ENTER : ScopeBehavior.CLEAR);
	}

	public ScreenRegistry exact(String id, String exactTitle, ScreenFactory factory, BooleanSupplier enabled, ScopeBehavior scopeBehavior) {
		this.exactRoutes.add(new ExactRoute(id, exactTitle.toLowerCase(Locale.ROOT), factory, enabled, scopeBehavior));
		return this;
	}

	public ScreenRegistry pattern(String id, Predicate<String> lowerTitleMatcher, ScreenFactory factory, BooleanSupplier enabled) {
		return pattern(id, lowerTitleMatcher, factory, enabled, ScopeBehavior.CLEAR);
	}

	public ScreenRegistry pattern(String id, Predicate<String> lowerTitleMatcher, ScreenFactory factory, BooleanSupplier enabled, boolean opensScope) {
		return pattern(id, lowerTitleMatcher, factory, enabled, opensScope ? ScopeBehavior.ENTER : ScopeBehavior.CLEAR);
	}

	public ScreenRegistry pattern(String id, Predicate<String> lowerTitleMatcher, ScreenFactory factory, BooleanSupplier enabled, ScopeBehavior scopeBehavior) {
		this.patternRoutes.add(new PatternRoute(id, lowerTitleMatcher, factory, enabled, scopeBehavior));
		return this;
	}

	public ScreenRegistry scopedFlow(String id, String parentScopeId, Predicate<String> lowerTitleMatcher, ScreenFactory factory, BooleanSupplier enabled) {
		this.scopedFlowRoutes.add(new ScopedFlowRoute(id, parentScopeId, lowerTitleMatcher, factory, enabled));
		return this;
	}

	public ScreenRegistry fallback(String id, Predicate<AbstractContainerMenu> detector, ScreenFactory factory, BooleanSupplier enabled) {
		this.fallbackRoutes.add(new FallbackRoute(id, detector, factory, enabled));
		return this;
	}

	public ScreenRegistry onSessionReset(Runnable listener) {
		if (listener != null) {
			this.sessionResetListeners.add(listener);
		}
		return this;
	}

	public String activeScopeId() {
		return this.activeScopeId;
	}

	public void clearScope() {
		this.activeScopeId = null;
	}

	public boolean isExcluded(String rawTitle) {
		String lower = normalizeTitle(rawTitle);
		for (Predicate<String> ex : this.exclusions) {
			if (ex.test(lower)) {
				return true;
			}
		}
		return false;
	}

	public Resolution resolve(String rawTitle, AbstractContainerMenu menu, String currentScopeId) {
		String lower = normalizeTitle(rawTitle);
		if (isExcluded(lower)) {
			return new Resolution("excluded", MatchType.EXCLUDED, null, ScopeBehavior.CLEAR);
		}

		boolean matchedRegisteredButDisabled = false;

		for (ExactRoute r : this.exactRoutes) {
			if (r.exactLowerTitle().equals(lower)) {
				if (r.enabled().getAsBoolean()) {
					return new Resolution(r.id(), MatchType.EXACT, r.factory(), r.scopeBehavior());
				}
				matchedRegisteredButDisabled = true;
			}
		}

		for (PatternRoute r : this.patternRoutes) {
			if (r.matcher().test(lower)) {
				if (r.enabled().getAsBoolean()) {
					return new Resolution(r.id(), MatchType.PATTERN, r.factory(), r.scopeBehavior());
				}
				matchedRegisteredButDisabled = true;
			}
		}

		if (currentScopeId != null) {
			for (ScopedFlowRoute r : this.scopedFlowRoutes) {
				if (currentScopeId.equals(r.parentScopeId()) && r.matcher().test(lower)) {
					if (r.enabled().getAsBoolean()) {
						return new Resolution(r.id(), MatchType.SCOPED_FLOW, r.factory(), ScopeBehavior.PRESERVE);
					}
					matchedRegisteredButDisabled = true;
				}
			}
		}

		if (menu != null && !matchedRegisteredButDisabled) {
			for (FallbackRoute r : this.fallbackRoutes) {
				if (r.enabled().getAsBoolean() && r.detector().test(menu)) {
					return new Resolution(r.id(), MatchType.FALLBACK, r.factory(), ScopeBehavior.CLEAR);
				}
			}
		}

		return null;
	}

	public static String nextScope(String currentScopeId, Resolution res) {
		if (res == null || res.matchType() == MatchType.EXCLUDED) {
			return null;
		}
		return switch (res.scopeBehavior()) {
			case ENTER -> res.routeId();
			case PRESERVE -> currentScopeId;
			case CLEAR -> null;
		};
	}

	public void attachToFabric() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			SignSearchBridge.tick();
			if (client.gui.screen() == null) {
				this.nullScreenTicks++;
				if (!SignSearchBridge.hasPendingSearch() && this.nullScreenTicks > 40) {
					if (this.activeScopeId != null) {
						SkyGUI.LOGGER.info("SkyGUI scope cleared by empty-screen timeout (prev='{}')", this.activeScopeId);
					}
					this.activeScopeId = null;
					bypassedMenu = null;
					this.sessionResetListeners.forEach(Runnable::run);
				}
			} else {
				this.nullScreenTicks = 0;
				if (client.gui.screen().getClass() == ContainerScreen.class) {
					tryApplyFallback(client, (ContainerScreen) client.gui.screen());
				}
			}
		});

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen.getClass() == ContainerScreen.class) {
				tryApplyFallback(client, (ContainerScreen) screen);
			}
		});

		ScreenEvents.BEFORE_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof AbstractSignEditScreen && (SignSearchBridge.hasPendingSearch() || this.activeScopeId != null)) {
				return;
			}
			if (screen.getClass() == ContainerScreen.class) {
				handleContainerScreenInit(client, (ContainerScreen) screen);
			} else if (!(screen instanceof SkyGuiScreen) && !(screen instanceof NumberInputScreen)) {
				if (this.activeScopeId != null) {
					SkyGUI.LOGGER.info("SkyGUI scope cleared by non-SkyGUI screen {} (prev='{}')",
							screen.getClass().getSimpleName(), this.activeScopeId);
				}
				this.activeScopeId = null;
			}
		});
	}

	private void handleContainerScreenInit(Minecraft client, ContainerScreen cs) {
		if (cs.getMenu() == bypassedMenu || client.player == null) {
			return;
		}
		SignSearchBridge.clearAwaitingResult();
		String rawTitle = cs.getTitle().getString();
		Resolution res = resolve(rawTitle, cs.getMenu(), this.activeScopeId);
		if (res == null) {
			SkyGUI.LOGGER.info("SkyGUI unmatched ContainerScreen: raw='{}' normalized='{}' scope='{}'",
					rawTitle, normalizeTitle(rawTitle), this.activeScopeId);
			this.activeScopeId = null;
			return;
		}
		if (res.matchType() == MatchType.EXCLUDED || res.factory() == null) {
			SkyGUI.LOGGER.info("SkyGUI excluded/no-factory ContainerScreen: route='{}' type={} raw='{}' prevScope='{}'",
					res.routeId(), res.matchType(), rawTitle, this.activeScopeId);
			this.activeScopeId = null;
			return;
		}
		String prevScope = this.activeScopeId;
		this.activeScopeId = nextScope(prevScope, res);
		if (res.scopeBehavior() == ScopeBehavior.ENTER) {
			SkyGUI.LOGGER.info("SkyGUI scope entered '{}' on title='{}'", this.activeScopeId, rawTitle);
		} else if (prevScope != null && this.activeScopeId != null) {
			SkyGUI.LOGGER.info("SkyGUI scope preserved '{}' on {} route '{}' (title='{}')",
					this.activeScopeId, res.matchType(), res.routeId(), rawTitle);
		} else if (prevScope != null) {
			SkyGUI.LOGGER.info("SkyGUI scope cleared by {} route '{}' on title='{}' (prev='{}')",
					res.matchType(), res.routeId(), rawTitle, prevScope);
		}
		client.gui.setScreen(res.factory().create(cs.getMenu(), client.player.getInventory(), cs.getTitle()));
	}

	private void tryApplyFallback(Minecraft client, ContainerScreen cs) {
		if (client.player == null || client.gui.screen() != cs || cs.getMenu() == bypassedMenu) {
			return;
		}
		Resolution res = resolve(cs.getTitle().getString(), cs.getMenu(), this.activeScopeId);
		if (res != null && res.matchType() == MatchType.FALLBACK && res.factory() != null) {
			client.gui.setScreen(res.factory().create(cs.getMenu(), client.player.getInventory(), cs.getTitle()));
		}
	}

	public static void fallbackToVanilla(
			Minecraft client,
			AbstractContainerMenu menu,
			Component title,
			String screenName,
			Throwable error
	) {
		String titleText = title != null ? title.getString() : "<unknown>";
		String dedupeKey = screenName + ":" + titleText;
		if (RUNTIME_BYPASS_LOGGED.add(dedupeKey)) {
			SkyGUI.LOGGER.error("SkyGUI V2 screen {} failed on '{}' — falling back to vanilla", screenName, titleText, error);
		}
		bypassedMenu = menu;
		if (client != null && client.player != null && menu instanceof ChestMenu chestMenu) {
			client.gui.setScreen(new ContainerScreen(chestMenu, client.player.getInventory(), title));
		}
	}

	private static final Pattern FORMATTING_CODES = Pattern.compile("§[0-9a-fk-or]", Pattern.CASE_INSENSITIVE);
	private static final Pattern PAGE_PREFIX = Pattern.compile("^\\(\\d+/\\d+\\)\\s+");
	private static final Pattern PAGE_SUFFIX = Pattern.compile("\\s+\\(\\d+/\\d+\\)$");

	public static String normalizeTitle(String rawTitle) {
		if (rawTitle == null) {
			return "";
		}
		String lower = FORMATTING_CODES.matcher(rawTitle).replaceAll("").trim().toLowerCase(Locale.ROOT);
		lower = PAGE_PREFIX.matcher(lower).replaceFirst("");
		lower = PAGE_SUFFIX.matcher(lower).replaceFirst("");
		return lower.trim();
	}
}
