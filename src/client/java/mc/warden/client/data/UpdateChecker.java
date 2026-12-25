package mc.warden.client.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import mc.warden.SkyGUI;
import mc.warden.client.config.SkyGuiConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public final class UpdateChecker {
	public static final String GITHUB_API_LATEST =
			"https://api.github.com/repos/Ward3n7/SkyGUI/releases/latest";
	public static final String RELEASES_PAGE_URL =
			"https://github.com/Ward3n7/SkyGUI/releases/latest";

	private static final int JOIN_NOTIFY_DELAY_TICKS = 60;
	private static final int RETRY_WAIT_TICKS = 10;

	public record ReleaseInfo(String version, String htmlUrl) {}

	private static volatile CompletableFuture<Optional<ReleaseInfo>> checkFuture;
	private static volatile boolean notifiedThisSession = false;
	private static int pendingNotifyTicks = 0;

	private UpdateChecker() {}

	public static void register() {
		ensureCheckStarted();

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			if (notifiedThisSession) {
				return;
			}
			ensureCheckStarted();
			if (isHypixelServer(client)) {
				pendingNotifyTicks = JOIN_NOTIFY_DELAY_TICKS;
			}
		});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> pendingNotifyTicks = 0);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (pendingNotifyTicks <= 0 || notifiedThisSession || client.player == null) {
				return;
			}
			pendingNotifyTicks--;
			if (pendingNotifyTicks > 0) {
				return;
			}
			CompletableFuture<Optional<ReleaseInfo>> future = checkFuture;
			if (future == null) {
				return;
			}
			if (!future.isDone()) {
				pendingNotifyTicks = RETRY_WAIT_TICKS;
				return;
			}
			Optional<ReleaseInfo> release = future.getNow(Optional.empty());
			notifiedThisSession = true;
			if (release.isEmpty()) {
				return;
			}
			ReleaseInfo info = release.get();
			if (isNewerVersion(SkyGuiConfig.MOD_VERSION, info.version())) {
				client.player.sendSystemMessage(buildUpdateMessage(SkyGuiConfig.MOD_VERSION, info));
			}
		});
	}

	private static void ensureCheckStarted() {
		if (checkFuture != null) {
			return;
		}
		checkFuture = CompletableFuture.supplyAsync(UpdateChecker::fetchLatestRelease);
	}

	private static Optional<ReleaseInfo> fetchLatestRelease() {
		try (HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build()) {
			HttpRequest req = HttpRequest.newBuilder(URI.create(GITHUB_API_LATEST))
					.timeout(Duration.ofSeconds(10))
					.header("Accept", "application/vnd.github+json")
					.header("User-Agent", "SkyGUI/" + SkyGuiConfig.MOD_VERSION)
					.GET()
					.build();
			HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
			if (res.statusCode() == 404) {
				SkyGUI.LOGGER.debug("No published GitHub releases found yet for Ward3n7/SkyGUI");
				return Optional.empty();
			}
			if (res.statusCode() != 200) {
				SkyGUI.LOGGER.debug("GitHub release check returned HTTP {}", res.statusCode());
				return Optional.empty();
			}
			return parseLatestRelease(res.body());
		} catch (Exception e) {
			SkyGUI.LOGGER.debug("Failed checking GitHub Releases for SkyGUI updates", e);
			return Optional.empty();
		}
	}

	public static Optional<ReleaseInfo> parseLatestRelease(String jsonBody) {
		if (jsonBody == null || jsonBody.isBlank()) {
			return Optional.empty();
		}
		try {
			JsonElement parsed = JsonParser.parseString(jsonBody);
			if (!parsed.isJsonObject()) {
				return Optional.empty();
			}
			JsonObject obj = parsed.getAsJsonObject();
			if (getBoolean(obj, "draft") || getBoolean(obj, "prerelease")) {
				return Optional.empty();
			}
			String rawTag = getString(obj, "tag_name");
			if (rawTag.isEmpty()) {
				rawTag = getString(obj, "name");
			}
			String normalized = normalizeVersionTag(rawTag);
			if (normalized.isEmpty()) {
				return Optional.empty();
			}
			String url = getString(obj, "html_url");
			if (!url.startsWith("https://")) {
				url = RELEASES_PAGE_URL;
			}
			return Optional.of(new ReleaseInfo(normalized, url));
		} catch (Exception e) {
			return Optional.empty();
		}
	}

	public static String normalizeVersionTag(String rawTag) {
		if (rawTag == null) {
			return "";
		}
		String trimmed = rawTag.trim();
		String lower = trimmed.toLowerCase(Locale.ROOT);
		if (lower.startsWith("skygui-")) {
			trimmed = trimmed.substring("skygui-".length()).trim();
		}
		if (!trimmed.isEmpty() && (trimmed.charAt(0) == 'v' || trimmed.charAt(0) == 'V')) {
			trimmed = trimmed.substring(1).trim();
		}
		return trimmed;
	}

	public static boolean isNewerVersion(String currentRaw, String latestRaw) {
		String current = normalizeVersionTag(currentRaw);
		String latest = normalizeVersionTag(latestRaw);
		if (current.isEmpty() || latest.isEmpty()) {
			return false;
		}
		return compareVersions(latest, current) > 0;
	}

	private static int compareVersions(String a, String b) {
		String[] aSplit = a.split("-", 2);
		String[] bSplit = b.split("-", 2);
		String[] aNums = aSplit[0].split("\\.");
		String[] bNums = bSplit[0].split("\\.");
		int max = Math.max(aNums.length, bNums.length);
		for (int i = 0; i < max; i++) {
			int av = i < aNums.length ? parseVersionPart(aNums[i]) : 0;
			int bv = i < bNums.length ? parseVersionPart(bNums[i]) : 0;
			if (av != bv) {
				return Integer.compare(av, bv);
			}
		}
		boolean aPre = aSplit.length > 1 && !aSplit[1].isEmpty();
		boolean bPre = bSplit.length > 1 && !bSplit[1].isEmpty();
		if (aPre != bPre) {
			return aPre ? -1 : 1;
		}
		if (aPre) {
			return aSplit[1].compareToIgnoreCase(bSplit[1]);
		}
		return 0;
	}

	private static int parseVersionPart(String part) {
		StringBuilder digits = new StringBuilder();
		for (int i = 0; i < part.length(); i++) {
			char ch = part.charAt(i);
			if (Character.isDigit(ch)) {
				digits.append(ch);
			} else {
				break;
			}
		}
		if (digits.isEmpty()) {
			return 0;
		}
		try {
			return Integer.parseInt(digits.toString());
		} catch (NumberFormatException ignored) {
			return 0;
		}
	}

	public static boolean isHypixelAddress(String rawAddress) {
		if (rawAddress == null || rawAddress.isBlank()) {
			return false;
		}
		String host = rawAddress.trim().toLowerCase(Locale.ROOT);
		if (host.startsWith("[")) {
			int close = host.indexOf(']');
			if (close >= 0) {
				host = host.substring(1, close);
			}
		} else {
			int colon = host.indexOf(':');
			if (colon >= 0) {
				host = host.substring(0, colon);
			}
		}
		while (host.endsWith(".")) {
			host = host.substring(0, host.length() - 1);
		}
		return host.equals("hypixel.net") || host.endsWith(".hypixel.net");
	}

	private static boolean isHypixelServer(Minecraft client) {
		if (client == null) {
			return false;
		}
		ServerData server = client.getCurrentServer();
		return server != null && isHypixelAddress(server.ip);
	}

	private static Component buildUpdateMessage(String currentVersion, ReleaseInfo info) {
		MutableComponent link = Component.literal("[Click to Download]")
				.withStyle(style -> style
						.withColor(ChatFormatting.AQUA)
						.withUnderlined(true)
						.withClickEvent(new ClickEvent.OpenUrl(URI.create(info.htmlUrl())))
						.withHoverEvent(new HoverEvent.ShowText(
								Component.literal("Open GitHub release v" + info.version()).withStyle(ChatFormatting.GRAY)
						)));

		return Component.literal("[SkyGUI] ").withStyle(ChatFormatting.GOLD)
				.append(Component.literal("A new update is available: ").withStyle(ChatFormatting.YELLOW))
				.append(Component.literal("v" + info.version()).withStyle(ChatFormatting.GREEN))
				.append(Component.literal(" (installed: v" + normalizeVersionTag(currentVersion) + ") ").withStyle(ChatFormatting.GRAY))
				.append(link);
	}

	private static String getString(JsonObject obj, String key) {
		if (!obj.has(key) || obj.get(key).isJsonNull()) {
			return "";
		}
		return obj.get(key).isJsonPrimitive() ? obj.get(key).getAsString().trim() : "";
	}

	private static boolean getBoolean(JsonObject obj, String key) {
		return obj.has(key) && obj.get(key).isJsonPrimitive() && obj.get(key).getAsBoolean();
	}
}
