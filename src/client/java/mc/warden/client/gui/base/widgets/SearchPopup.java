package mc.warden.client.gui.base.widgets;

import com.mojang.blaze3d.platform.InputConstants;
import mc.warden.client.gui.base.draw.GuiDrawer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;


public final class SearchPopup {
	public record Entry(String name, ItemStack icon) {}

	public static final int DEFAULT_WIDTH = 132;
	public static final int DEFAULT_HEIGHT = 148;
	public static final int GAP = 2;

	private static final int PADDING = 7;
	private static final int INPUT_HEIGHT = 16;
	private static final int LIST_OFFSET_Y = 27;
	private static final int ROW_HEIGHT = 18;
	private static final int VISIBLE_ROWS = 6;
	private static final int SCROLL_WIDTH = 8;
	private static final int SCROLL_GAP = 2;
	private static final int MIN_WIDTH = 88;
	private static final int SCREEN_MARGIN = 4;
	private static final int ROW_HIGHLIGHT = 0x50FFFFFF;
	private static final int TEXT_COLOR = 0xFFFFFFFF;
	private static final int REMOVE_BTN_W = 12;
	private static final int REMOVE_COLOR = 0xFFAAAAAA;
	private static final int REMOVE_HOVER_COLOR = 0xFFFF5555;

	private final Function<String, List<Entry>> searchFn;
	private final Consumer<String> onSubmit;
	private final Consumer<String> onRemoveRecent;
	private final Runnable onStateChanged;

	private boolean open;
	private EditBox searchBox;
	private List<Entry> results = List.of();
	private int scrollOffset = 0;
	private boolean draggingScrollbar = false;

	private int anchorX, anchorY, screenWidth, screenHeight;

	public SearchPopup(
			Function<String, List<Entry>> searchFn,
			Consumer<String> onSubmit,
			Consumer<String> onRemoveRecent,
			Runnable onStateChanged
	) {
		this.searchFn = searchFn;
		this.onSubmit = onSubmit;
		this.onRemoveRecent = onRemoveRecent;
		this.onStateChanged = onStateChanged;
	}

	public boolean isOpen() {
		return this.open;
	}

	public EditBox init(Font font, int anchorX, int anchorY, int screenWidth, int screenHeight) {
		updateBounds(anchorX, anchorY, screenWidth, screenHeight);
		String prev = this.searchBox != null ? this.searchBox.getValue() : "";
		this.searchBox = new EditBox(
				font,
				popupX() + PADDING,
				popupY() + PADDING,
				popupW() - PADDING * 2,
				INPUT_HEIGHT,
				Component.literal("Search...")
		);
		this.searchBox.setHint(Component.literal("Search..."));
		this.searchBox.setMaxLength(32);
		this.searchBox.setValue(prev);
		this.searchBox.setResponder(text -> {
			this.scrollOffset = 0;
			refreshResults();
		});
		this.searchBox.setVisible(this.open);
		this.searchBox.setEditable(this.open);
		refreshResults();
		return this.searchBox;
	}

	public void updateBounds(int anchorX, int anchorY, int screenWidth, int screenHeight) {
		this.anchorX = anchorX;
		this.anchorY = anchorY;
		this.screenWidth = screenWidth;
		this.screenHeight = screenHeight;
		if (this.searchBox != null) {
			this.searchBox.setX(popupX() + PADDING);
			this.searchBox.setY(popupY() + PADDING);
			this.searchBox.setWidth(popupW() - PADDING * 2);
		}
	}

	public void setOpen(Screen owner, boolean open) {
		this.open = open;
		if (this.onStateChanged != null) {
			this.onStateChanged.run();
		}
		if (this.searchBox != null) {
			this.searchBox.setVisible(open);
			this.searchBox.setEditable(open);
			this.searchBox.setFocused(open);
			if (open) {
				owner.setFocused(this.searchBox);
				refreshResults();
			}
		}
	}

	public void toggle(Screen owner) {
		setOpen(owner, !this.open);
	}

	public void refreshResults() {
		String query = this.searchBox != null ? this.searchBox.getValue() : "";
		this.results = this.searchFn.apply(query);
		this.scrollOffset = Math.min(this.scrollOffset, maxScroll());
	}

	public void render(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
		if (!this.open) return;

		int px = popupX();
		int py = popupY();
		GuiDrawer.drawPanelBackground(graphics, px, py, popupW(), DEFAULT_HEIGHT);

		if (this.searchBox != null) {
			this.searchBox.extractWidgetRenderState(graphics, mouseX, mouseY, 0.0F);
		}

		int lx = listX();
		int ly = listY();
		int lw = listW();
		int lh = listH();
		GuiDrawer.drawRecessedBox(graphics, lx, ly, lw, lh);

		// Scrollbar
		int sx = lx + lw + SCROLL_GAP;
		GuiDrawer.drawRecessedBox(graphics, sx, ly, SCROLL_WIDTH, lh);
		int maxScroll = maxScroll();
		int thumbH = maxScroll == 0
				? lh - 2
				: Math.max(14, (lh - 2) * VISIBLE_ROWS / Math.max(1, this.results.size()));
		int thumbY = maxScroll == 0
				? ly + 1
				: ly + 1 + (lh - 2 - thumbH) * this.scrollOffset / maxScroll;
		boolean hoveredThumb = isInside(mouseX, mouseY, sx, thumbY, SCROLL_WIDTH, thumbH);
		GuiDrawer.drawRaisedButton(graphics, sx, thumbY, SCROLL_WIDTH, thumbH, hoveredThumb || this.draggingScrollbar);

		boolean showingRecent = isShowingRecent();
		Entry hoveredEntry = null;
		int maxRow = Math.min(VISIBLE_ROWS, this.results.size() - this.scrollOffset);
		for (int i = 0; i < maxRow; i++) {
			Entry entry = this.results.get(this.scrollOffset + i);
			int rx = lx + 1;
			int ry = ly + 1 + i * ROW_HEIGHT;
			int rw = lw - 2;
			int textMaxW = showingRecent ? rw - 22 - REMOVE_BTN_W : rw - 22;

			if (isInside(mouseX, mouseY, rx, ry, rw, ROW_HEIGHT)) {
				graphics.fill(rx, ry, rx + rw, ry + ROW_HEIGHT, ROW_HIGHLIGHT);
				hoveredEntry = entry;
			}
			graphics.item(entry.icon(), rx + 1, ry + 1);
			String label = font.plainSubstrByWidth(entry.name(), Math.max(8, textMaxW));
			graphics.text(font, label, rx + 20, ry + 5, TEXT_COLOR, true);

			if (showingRecent && this.onRemoveRecent != null) {
				int removeX = rx + rw - REMOVE_BTN_W;
				boolean hoveredRemove = isInside(mouseX, mouseY, removeX, ry, REMOVE_BTN_W, ROW_HEIGHT);
				graphics.text(font, "x", removeX + 3, ry + 5, hoveredRemove ? REMOVE_HOVER_COLOR : REMOVE_COLOR, true);
				if (hoveredRemove) {
					hoveredEntry = null;
					graphics.setTooltipForNextFrame(font, Component.literal("Remove"), mouseX, mouseY);
				}
			}
		}

		if (hoveredEntry != null) {
			graphics.setTooltipForNextFrame(font, hoveredEntry.icon(), mouseX, mouseY);
		}
	}

	public boolean mouseClicked(Screen owner, MouseButtonEvent event, boolean doubleClick, Runnable clickSound) {
		if (!this.open) return false;
		double mx = event.x();
		double my = event.y();
		if (!isInside(mx, my, popupX(), popupY(), popupW(), DEFAULT_HEIGHT)) {
			return false;
		}

		if (this.searchBox != null && this.searchBox.isMouseOver(mx, my)) {
			this.searchBox.setFocused(true);
			owner.setFocused(this.searchBox);
			return this.searchBox.mouseClicked(event, doubleClick);
		}

		int lx = listX();
		int ly = listY();
		int lw = listW();
		int lh = listH();
		int sx = lx + lw + SCROLL_GAP;
		if (event.button() == 0 && isInside(mx, my, sx, ly, SCROLL_WIDTH, lh)) {
			this.draggingScrollbar = true;
			updateScrollFromMouse(my);
			return true;
		}

		if (event.button() == 0 && isInside(mx, my, lx + 1, ly + 1, lw - 2, lh - 2)) {
			int row = (int) ((my - (ly + 1)) / ROW_HEIGHT);
			int idx = this.scrollOffset + row;
			if (idx >= 0 && idx < this.results.size()) {
				Entry entry = this.results.get(idx);
				clickSound.run();
				int removeX = lx + 1 + (lw - 2) - REMOVE_BTN_W;
				if (isShowingRecent() && this.onRemoveRecent != null && mx >= removeX) {
					this.onRemoveRecent.accept(entry.name());
					refreshResults();
					return true;
				}
				this.onSubmit.accept(entry.name());
				return true;
			}
		}
		return true;
	}

	public void mouseReleased() {
		this.draggingScrollbar = false;
	}

	public boolean mouseDragged(double my) {
		if (!this.open || !this.draggingScrollbar) return false;
		updateScrollFromMouse(my);
		return true;
	}

	public boolean mouseScrolled(double mx, double my, double verticalAmount) {
		if (!this.open || !isInside(mx, my, popupX(), popupY(), popupW(), DEFAULT_HEIGHT)) {
			return false;
		}
		int delta = verticalAmount > 0 ? -1 : 1;
		this.scrollOffset = Math.max(0, Math.min(maxScroll(), this.scrollOffset + delta));
		return true;
	}

	public boolean keyPressed(Screen owner, KeyEvent event) {
		if (!this.open) return false;
		if (event.key() == InputConstants.KEY_ESCAPE) {
			setOpen(owner, false);
			return true;
		}
		if ((event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER)
				&& this.searchBox != null && this.searchBox.isFocused()) {
			this.onSubmit.accept(this.searchBox.getValue());
			return true;
		}
		if (this.searchBox != null && this.searchBox.isFocused()) {
			this.searchBox.keyPressed(event);
			return true;
		}
		return false;
	}

	private boolean isShowingRecent() {
		return this.searchBox == null || this.searchBox.getValue().isBlank();
	}

	private int popupX() {
		return this.anchorX;
	}

	private int popupY() {
		return Math.min(this.anchorY, Math.max(SCREEN_MARGIN, this.screenHeight - DEFAULT_HEIGHT - SCREEN_MARGIN));
	}

	private int popupW() {
		return Math.max(MIN_WIDTH, Math.min(DEFAULT_WIDTH, this.screenWidth - popupX() - SCREEN_MARGIN));
	}

	private int listX() {
		return popupX() + PADDING;
	}
	private int listY() {
		return popupY() + LIST_OFFSET_Y;
	}
	private int listW() {
		return popupW() - PADDING * 2 - SCROLL_WIDTH - SCROLL_GAP;
	}
	private int listH() {
		return VISIBLE_ROWS * ROW_HEIGHT + 2;
	}
	private int maxScroll() {
		return Math.max(0, this.results.size() - VISIBLE_ROWS);
	}

	private void updateScrollFromMouse(double my) {
		int maxScroll = maxScroll();
		if (maxScroll <= 0) {
			this.scrollOffset = 0;
			return;
		}
		int ly = listY() + 1;
		int trackH = listH() - 2;
		double ratio = Math.max(0.0, Math.min(1.0, (my - ly) / trackH));
		this.scrollOffset = (int) Math.round(ratio * maxScroll);
	}

	private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}
}
