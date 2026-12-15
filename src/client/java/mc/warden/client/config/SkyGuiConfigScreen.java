package mc.warden.client.config;

import mc.warden.client.config.SkyGuiConfig.Category;
import mc.warden.client.config.SkyGuiConfig.GuiStyle;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static mc.warden.client.config.ConfigEntry.ENTRY_GAP;
import static mc.warden.client.config.ConfigEntry.drawBox;
import static mc.warden.client.config.ConfigEntry.isInside;

/**
 * Config screen for skygui.
 */
public class SkyGuiConfigScreen extends Screen {
	private static final int MAX_W = 540, MAX_H = 310, OUTER_MARGIN = 14;
	private static final int TOP_BAR_H = 22, BOTTOM_BAR_H = 24, INNER_PAD = 6;
	private static final int SIDEBAR_W = 138, COL_GAP = 6;
	private static final int CAT_HEADER_H = 22, CAT_ROW_H = 16;
	private static final int SEARCH_W = 148, SEARCH_H = 16, SCROLLBAR_W = 6;
	private static final int BULK_W = 72, BULK_H = 16, DONE_W = 64, DONE_H = 16;

	private final Screen parent;
	private final SlimScrollbar scrollbar = new SlimScrollbar(false);
	private final Set<String> collapsedSections = new HashSet<>();

	private int panelX, panelY, panelW, panelH;
	private int bodyY, bodyH, sidebarX, contentX, contentW;
	private int listX, listY, listW, listH, scrollbarX, bulkBtnY, doneX, doneY;

	private Category selectedCategory = Category.GENERAL;
	private EditBox searchBox;
	private int scrollPx = 0;

	public SkyGuiConfigScreen(Screen parent) {
		super(Component.literal(SkyGuiConfig.MOD_NAME + " " + SkyGuiConfig.MOD_VERSION));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.panelW = Math.min(MAX_W, this.width - OUTER_MARGIN * 2);
		this.panelH = Math.min(MAX_H, this.height - OUTER_MARGIN * 2);
		this.panelX = (this.width - this.panelW) / 2;
		this.panelY = (this.height - this.panelH) / 2;
		this.bodyY = this.panelY + TOP_BAR_H;
		this.bodyH = this.panelH - TOP_BAR_H - BOTTOM_BAR_H;
		this.sidebarX = this.panelX + INNER_PAD;
		this.contentX = this.sidebarX + SIDEBAR_W + COL_GAP;
		this.contentW = this.panelW - INNER_PAD * 2 - SIDEBAR_W - COL_GAP;
		this.listX = this.contentX + 6;
		this.listY = this.bodyY + 26;
		this.listW = this.contentW - 12 - SCROLLBAR_W - 4;
		this.listH = this.bodyH - 32;
		this.scrollbarX = this.contentX + this.contentW - SCROLLBAR_W - 4;
		this.bulkBtnY = this.bodyY + 5;
		this.doneX = this.panelX + (this.panelW - DONE_W) / 2;
		this.doneY = this.panelY + this.panelH - BOTTOM_BAR_H + 4;

		String prev = this.searchBox != null ? this.searchBox.getValue() : "";
		this.searchBox = new EditBox(
				this.font,
				this.contentX + this.contentW - SEARCH_W - 6,
				this.bodyY + 5,
				SEARCH_W,
				SEARCH_H,
				Component.literal("Search...")
		);
		this.searchBox.setHint(Component.literal("Search..."));
		this.searchBox.setMaxLength(40);
		this.searchBox.setValue(prev);
		this.searchBox.setResponder(text -> clampScroll());
		this.addRenderableWidget(this.searchBox);
		clampScroll();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().gui.setScreen(this.parent);
	}

	private String query() {
		return this.searchBox == null ? "" : this.searchBox.getValue().trim().toLowerCase(Locale.ROOT);
	}

	private List<ConfigEntry> entries() {
		return ConfigEntry.buildList(this.selectedCategory, query(), this.collapsedSections);
	}

	private int maxScroll(List<ConfigEntry> entries) {
		return Math.max(0, ConfigEntry.totalHeight(entries) - this.listH);
	}

	private void clampScroll() {
		int max = maxScroll(entries());
		this.scrollPx = Math.clamp(this.scrollPx, 0, max);
		this.scrollbar.setOffset(this.scrollPx, max);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		graphics.fill(0, 0, this.width, this.height, 0x90000000);
		drawBox(graphics, this.panelX, this.panelY, this.panelW, this.panelH, 0xFF121216, 0xFF2D2D38);

		String titleStr = this.title.getString();
		graphics.text(this.font, titleStr, this.panelX + (this.panelW - this.font.width(titleStr)) / 2, this.panelY + 7, 0xFFD8D8E2, false);

		drawBox(graphics, this.sidebarX, this.bodyY, SIDEBAR_W, this.bodyH, 0xFF17171D, 0xFF2D2D38);
		drawBox(graphics, this.contentX, this.bodyY, this.contentW, this.bodyH, 0xFF17171D, 0xFF2D2D38);

		drawSidebar(graphics, mouseX, mouseY);
		drawContentHeader(graphics, mouseX, mouseY);
		drawContentList(graphics, mouseX, mouseY);
		drawButton(graphics, this.doneX, this.doneY, DONE_W, DONE_H, "Done", 0xFFF2F2F7, mouseX, mouseY);

		super.extractRenderState(graphics, mouseX, mouseY, delta);
	}

	private void drawSidebar(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		String header = "Categories";
		graphics.text(this.font, header, this.sidebarX + (SIDEBAR_W - this.font.width(header)) / 2, this.bodyY + 8, 0xFFFFC145, false);

		boolean searching = !query().isEmpty();
		Category[] cats = Category.values();
		int startY = this.bodyY + CAT_HEADER_H + 4;
		for (int i = 0; i < cats.length; i++) {
			int ry = startY + i * CAT_ROW_H;
			boolean active = !searching && cats[i] == this.selectedCategory;
			boolean hovered = isInside(mouseX, mouseY, this.sidebarX + 4, ry, SIDEBAR_W - 8, CAT_ROW_H);

			String label = cats[i].label();
			int tw = this.font.width(label);
			int tx = this.sidebarX + (SIDEBAR_W - tw) / 2;
			int ty = ry + 4;
			graphics.text(this.font, label, tx, ty, active ? 0xFF5CE6C8 : (hovered ? 0xFFFFFFFF : 0xFFE2E2EC), false);
			if (active) {
				graphics.fill(tx, ty + this.font.lineHeight, tx + tw, ty + this.font.lineHeight + 1, 0xFF5CE6C8);
			}
		}
	}

	private void drawContentHeader(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		if (!query().isEmpty()) {
			graphics.text(this.font, "Search Results", this.listX, this.bulkBtnY + 4, 0xFFFFC145, false);
			return;
		}
		boolean allStyled = SkyGuiConfig.isCategoryAllStyled(this.selectedCategory);
		drawButton(
				graphics,
				this.listX, this.bulkBtnY, BULK_W, BULK_H,
				allStyled ? "Set Vanilla" : "Enable All",
				allStyled ? 0xFFB0B0BE : 0xFF5CE6A0,
				mouseX, mouseY
		);
	}

	private void drawContentList(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		List<ConfigEntry> entries = entries();
		int maxScroll = maxScroll(entries);
		this.scrollPx = Math.clamp(this.scrollPx, 0, maxScroll);
		this.scrollbar.setOffset(this.scrollPx, maxScroll);

		boolean inViewport = isInside(mouseX, mouseY, this.listX, this.listY, this.listW, this.listH);
		graphics.enableScissor(this.listX, this.listY, this.listX + this.listW, this.listY + this.listH);
		if (entries.isEmpty()) {
			String empty = "No matching configs.";
			graphics.text(this.font, empty, this.listX + (this.listW - this.font.width(empty)) / 2, this.listY + 18, 0xFF9696A8, false);
		} else {
			int curY = this.listY - this.scrollPx;
			for (ConfigEntry entry : entries) {
				int h = entry.height();
				if (curY + h >= this.listY && curY <= this.listY + this.listH) {
					entry.render(graphics, this.font, this.listX, curY, this.listW, inViewport, mouseX, mouseY);
				}
				curY += h + ENTRY_GAP;
			}
		}
		graphics.disableScissor();

		if (maxScroll > 0) {
			this.scrollbar.render(graphics, this.scrollbarX, this.listY, SCROLLBAR_W, this.listH, maxScroll, this.listH, ConfigEntry.totalHeight(entries));
		}
	}

	private void drawButton(GuiGraphicsExtractor graphics, int x, int y, int w, int h, String label, int textColor, int mouseX, int mouseY) {
		boolean hovered = isInside(mouseX, mouseY, x, y, w, h);
		drawBox(graphics, x, y, w, h, hovered ? 0xFF343444 : 0xFF282834, 0xFF454558);
		graphics.text(this.font, label, x + (w - this.font.width(label)) / 2, y + 4, textColor, false);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return super.mouseClicked(event, doubleClick);
		double mx = event.x(), my = event.y();

		if (isInside(mx, my, this.doneX, this.doneY, DONE_W, DONE_H)) {
			playClick();
			onClose();
			return true;
		}

		if (query().isEmpty() && isInside(mx, my, this.listX, this.bulkBtnY, BULK_W, BULK_H)) {
			playClick();
			boolean allStyled = SkyGuiConfig.isCategoryAllStyled(this.selectedCategory);
			SkyGuiConfig.setCategoryStyle(this.selectedCategory, allStyled ? GuiStyle.VANILLA : GuiStyle.STYLED);
			return true;
		}

		int startY = this.bodyY + CAT_HEADER_H + 4;
		Category[] cats = Category.values();
		for (int i = 0; i < cats.length; i++) {
			if (isInside(mx, my, this.sidebarX + 4, startY + i * CAT_ROW_H, SIDEBAR_W - 8, CAT_ROW_H)) {
				playClick();
				this.selectedCategory = cats[i];
				if (this.searchBox != null && !this.searchBox.getValue().isEmpty()) this.searchBox.setValue("");
				this.scrollPx = 0;
				clampScroll();
				return true;
			}
		}

		List<ConfigEntry> entries = entries();
		int maxScroll = maxScroll(entries);
		if (maxScroll > 0 && this.scrollbar.handleMouseDown(mx, my, this.scrollbarX, this.listY, SCROLLBAR_W, this.listH, maxScroll)) {
			this.scrollPx = this.scrollbar.offset();
			return true;
		}

		if (isInside(mx, my, this.listX, this.listY, this.listW, this.listH)) {
			int curY = this.listY - this.scrollPx;
			for (ConfigEntry entry : entries) {
				int h = entry.height();
				if (isInside(mx, my, this.listX, curY, this.listW, h)) {
					playClick();
					if (entry.onClick(this.collapsedSections)) {
						clampScroll();
					}
					return true;
				}
				curY += h + ENTRY_GAP;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		int maxScroll = maxScroll(entries());
		if (this.scrollbar.handleMouseDrag(event.y(), this.listY, this.listH, maxScroll)) {
			this.scrollPx = this.scrollbar.offset();
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.scrollbar.handleMouseUp();
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double horizontalAmount, double verticalAmount) {
		int maxScroll = maxScroll(entries());
		if (maxScroll > 0 && isInside(mx, my, this.contentX, this.bodyY, this.contentW, this.bodyH)) {
			this.scrollPx = Math.clamp(this.scrollPx + (int) Math.round(-verticalAmount * 16), 0, maxScroll);
			this.scrollbar.setOffset(this.scrollPx, maxScroll);
			return true;
		}
		return super.mouseScrolled(mx, my, horizontalAmount, verticalAmount);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.searchBox != null && this.searchBox.isFocused()) {
			if (event.key() == 256) {
				this.searchBox.setFocused(false);
				return true;
			}
			return this.searchBox.keyPressed(event);
		}
		return super.keyPressed(event);
	}

	private static void playClick() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}
}
