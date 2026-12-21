package mc.warden.client.data;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java text and lore parsers (no Minecraft runtime dependencies) so they can be
 * unit-tested and fuzzed directly with JUnit.
 */
public final class MenuTextParsers {
	public static final Pattern TIMER_PATTERN =
			Pattern.compile("(\\d+(?:\\.\\d+)?s|\\d+m\\s*\\d+s|\\d+:\\d{2})", Pattern.CASE_INSENSITIVE);
	public static final Pattern TIME_TOKEN_PATTERN =
			Pattern.compile("(\\d+)\\s*([dhms])", Pattern.CASE_INSENSITIVE);

	private MenuTextParsers() {}

	public static int parseRoman(String token) {
		if (token == null || token.isEmpty()) {
			return 0;
		}
		int total = 0;
		int prev = 0;
		for (int i = token.length() - 1; i >= 0; i--) {
			int val = switch (Character.toUpperCase(token.charAt(i))) {
				case 'I' -> 1;
				case 'V' -> 5;
				case 'X' -> 10;
				case 'L' -> 50;
				case 'C' -> 100;
				case 'D' -> 500;
				case 'M' -> 1000;
				default -> -1;
			};
			if (val < 0) {
				return 0;
			}
			total += val < prev ? -val : val;
			prev = val;
		}
		return total;
	}

	public static int extractLevel(String hoverName) {
		if (hoverName == null || hoverName.isBlank()) {
			return 0;
		}
		String[] parts = hoverName.trim().split("\\s+");
		if (parts.length == 0) {
			return 0;
		}
		String last = parts[parts.length - 1];
		try {
			return Math.max(0, Integer.parseInt(last));
		} catch (NumberFormatException ignored) {
			return parseRoman(last);
		}
	}

	public static String stripLevelPrefix(String name) {
		if (name == null) {
			return "";
		}
		String trimmed = name.trim();
		if (trimmed.startsWith("[Lvl ") && trimmed.contains("]")) {
			return trimmed.substring(trimmed.indexOf(']') + 1).trim();
		}
		return trimmed;
	}

	public static float parsePercent(List<String> loreLines) {
		if (loreLines == null || loreLines.isEmpty()) {
			return -1.0F;
		}
		for (String raw : loreLines) {
			if (raw == null) continue;
			int pctIdx = raw.indexOf('%');
			if (pctIdx <= 0) continue;
			int start = pctIdx - 1;
			while (start >= 0 && (Character.isDigit(raw.charAt(start)) || raw.charAt(start) == '.')) {
				start--;
			}
			String numStr = raw.substring(start + 1, pctIdx).trim();
			if (!numStr.isEmpty()) {
				try {
					float val = Float.parseFloat(numStr);
					if (Float.isFinite(val)) {
						return Math.max(0.0F, Math.min(1.0F, val / 100.0F));
					}
				} catch (NumberFormatException ignored) {
				}
			}
		}
		return -1.0F;
	}

	public static String findTimerToken(String text) {
		if (text == null || text.isEmpty()) {
			return null;
		}
		Matcher matcher = TIMER_PATTERN.matcher(text);
		return matcher.find() ? matcher.group() : null;
	}

	public static long parseDurationSeconds(String text) {
		if (text == null || text.isBlank()) {
			return -1L;
		}
		Matcher matcher = TIME_TOKEN_PATTERN.matcher(text.toLowerCase(Locale.ROOT));
		long total = 0L;
		boolean matched = false;
		while (matcher.find()) {
			long amount;
			try {
				amount = Long.parseLong(matcher.group(1));
			} catch (NumberFormatException ignored) {
				return -1L;
			}
			if (amount < 0) {
				return -1L;
			}
			long mult = switch (matcher.group(2)) {
				case "d" -> 86400L;
				case "h" -> 3600L;
				case "m" -> 60L;
				default -> 1L;
			};
			if (amount > (Long.MAX_VALUE - total) / mult) {
				return -1L;
			}
			total += amount * mult;
			matched = true;
		}
		return matched ? total : -1L;
	}

	public static String cleanLoadoutName(String rawName) {
		if (rawName == null) {
			return "";
		}
		String s = rawName.trim();
		if (s.toLowerCase(Locale.ROOT).startsWith("loadout:")) {
			s = s.substring("loadout:".length()).trim();
		}
		return s.replaceAll("\\s*\\((?:Equipped|Selected|Active)\\)\\s*$", "").trim();
	}

	public static String sanitizeKey(String rawName) {
		String cleaned = cleanLoadoutName(rawName).toLowerCase(Locale.ROOT)
				.replaceAll("[^a-z0-9_\\-]+", "_")
				.replaceAll("^_+|_+$", "");
		return cleaned.isEmpty() ? "loadout" : cleaned;
	}
}
