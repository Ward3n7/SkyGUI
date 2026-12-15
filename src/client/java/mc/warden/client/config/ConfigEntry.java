package mc.warden.client.config;

import mc.warden.client.config.SkyGuiConfig.Category;
import mc.warden.client.config.SkyGuiConfig.GuiStyle;
import mc.warden.client.config.SkyGuiConfig.ScreenOption;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * abstract class for config/
 * this exist is because incase in future we want to add more config with the same style.
 */
abstract class ConfigEntry {
	static final int ENTRY_GAP = 4;
	private static final int SECTION_H = 20;
	private static final int OPTION_H = 26;
	private static final int TOGGLE_W = 64;
	private static final int TOGGLE_H = 16;

	abstract int height();

	abstract void render(GuiGraphicsExtractor graphics, Font font, int x, int y, int w, boolean inViewport, int mouseX, int mouseY);

	abstract boolean onClick(Set<String> collapsedSections);

	static List<ConfigEntry> buildList(Category selected, String query, Set<String> collapsedSections) {
		List<ConfigEntry> entries = new ArrayList<>();
		if (!query.isEmpty()) {
			for (Category cat : Category.values()) {
				List<ScreenOption> matches = SkyGuiConfig.getOptionsForCategory(cat).stream()
						.filter(opt -> matchesQuery(opt, cat, query))
						.toList();
				if (matches.isEmpty()) continue;
				String key = "search:" + cat.key();
				entries.add(new Section(key, cat.label(), collapsedSections.contains(key)));
				if (!collapsedSections.contains(key)) {
					matches.forEach(opt -> entries.add(new Option(opt)));
				}
			}
			return entries;
		}

		List<ScreenOption> allInCat = SkyGuiConfig.getOptionsForCategory(selected);
		for (String section : SkyGuiConfig.getSectionsForCategory(selected)) {
			if (!section.isEmpty()) {
				String key = selected.key() + ":" + section;
				boolean collapsed = collapsedSections.contains(key);
				entries.add(new Section(key, section, collapsed));
				if (collapsed) continue;
			}
			for (ScreenOption opt : allInCat) {
				if (opt.section().equals(section)) {
					entries.add(new Option(opt));
				}
			}
		}
		return entries;
	}

	static int totalHeight(List<ConfigEntry> entries) {
		if (entries.isEmpty()) return 0;
		int total = (entries.size() - 1) * ENTRY_GAP;
		for (ConfigEntry entry : entries) {
			total += entry.height();
		}
		return total;
	}

	private static boolean matchesQuery(ScreenOption opt, Category cat, String query) {
		return opt.label().toLowerCase(Locale.ROOT).contains(query)
				|| opt.description().toLowerCase(Locale.ROOT).contains(query)
				|| opt.section().toLowerCase(Locale.ROOT).contains(query)
				|| cat.label().toLowerCase(Locale.ROOT).contains(query);
	}

	static void drawBox(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int fill, int border) {
		graphics.fill(x, y, x + w, y + h, border);
		graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
	}

	static boolean isInside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	static final class Section extends ConfigEntry {
		private final String key;
		private final String title;
		private final boolean collapsed;

		Section(String key, String title, boolean collapsed) {
			this.key = key;
			this.title = title;
			this.collapsed = collapsed;
		}

		@Override
		int height() {
			return SECTION_H;
		}

		@Override
		void render(GuiGraphicsExtractor graphics, Font font, int x, int y, int w, boolean inViewport, int mouseX, int mouseY) {
			boolean hovered = inViewport && isInside(mouseX, mouseY, x, y, w, SECTION_H);
			drawBox(graphics, x, y, w, SECTION_H, hovered ? 0xFF252530 : 0xFF1E1E26, 0xFF333342);
			graphics.text(font, (this.collapsed ? "▸ " : "▾ ") + this.title, x + 8, y + 6, 0xFFF2F2F7, false);
		}

		@Override
		boolean onClick(Set<String> collapsedSections) {
			if (!collapsedSections.remove(this.key)) {
				collapsedSections.add(this.key);
			}
			return true;
		}
	}

	static final class Option extends ConfigEntry {
		private final ScreenOption option;

		Option(ScreenOption option) {
			this.option = option;
		}

		@Override
		int height() {
			return OPTION_H;
		}

		@Override
		void render(GuiGraphicsExtractor graphics, Font font, int x, int y, int w, boolean inViewport, int mouseX, int mouseY) {
			boolean rowHovered = inViewport && isInside(mouseX, mouseY, x, y, w, OPTION_H);
			drawBox(graphics, x, y, w, OPTION_H, rowHovered ? 0xFF252530 : 0xFF1E1E26, 0xFF333342);

			int maxTextW = w - TOGGLE_W - 18;
			graphics.text(font, font.plainSubstrByWidth(this.option.label(), maxTextW), x + 8, y + 4, 0xFFF2F2F7, false);
			graphics.text(font, font.plainSubstrByWidth(this.option.description(), maxTextW), x + 8, y + 15, 0xFF9696A8, false);

			int bx = x + w - TOGGLE_W - 6;
			int by = y + (OPTION_H - TOGGLE_H) / 2;
			boolean btnHovered = inViewport && isInside(mouseX, mouseY, bx, by, TOGGLE_W, TOGGLE_H);
			GuiStyle style = SkyGuiConfig.getStyle(this.option);
			drawBox(graphics, bx, by, TOGGLE_W, TOGGLE_H, btnHovered ? 0xFF343444 : 0xFF282834, 0xFF454558);

			String styleText = style.label();
			int stx = bx + (TOGGLE_W - font.width(styleText)) / 2;
			graphics.text(font, styleText, stx, by + 4, style == GuiStyle.STYLED ? 0xFF5CE6A0 : 0xFFB0B0BE, false);
		}

		@Override
		boolean onClick(Set<String> collapsedSections) {
			SkyGuiConfig.setStyle(this.option, SkyGuiConfig.getStyle(this.option).toggled());
			return false;
		}
	}
}
