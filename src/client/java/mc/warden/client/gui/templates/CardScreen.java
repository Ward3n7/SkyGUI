package mc.warden.client.gui.templates;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import mc.warden.client.gui.core.SlotSelectors;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class CardScreen extends SkyGuiScreen {
	@FunctionalInterface
	public interface ProgressExtractor {
		float extract(ItemStack stack);
	}

	public static final int DEFAULT_CARD_COLS = 2;
	public static final int CARD_W = 74;
	public static final int CARD_H = 20;
	public static final int CARD_GAP = 2;
	public static final int SCROLLBAR_W = 6;
	public static final int SCROLLBAR_GAP = 3;
	public static final int DEFAULT_VISIBLE_ROWS = 4;
	public static final float TEXT_SCALE = 0.72F;
	public static final int NAME_TEXT_COLOR = 0xFFD0D0D0;
	public static final int VALUE_TEXT_COLOR = 0xFFFFFFFF;

	public record Spec(
			List<Integer> cardSlots,
			boolean includeTopRowUtility,
			int cardCols,
			int visibleRows,
			Function<ItemStack, String[]> textSplitter,
			ProgressExtractor progressExtractor
	) {
		public static Spec defaults() {
			return new Spec(
					SlotSelectors.region(1, 1, 4, 7),
					false,
					DEFAULT_CARD_COLS,
					DEFAULT_VISIBLE_ROWS,
					CardScreen::defaultSplitText,
					stack -> -1.0F
			);
		}

		public Spec withCardSlots(List<Integer> slots) {
			return new Spec(List.copyOf(slots), this.includeTopRowUtility, this.cardCols, this.visibleRows, this.textSplitter, this.progressExtractor);
		}

		public Spec withTopRowUtility(boolean include) {
			return new Spec(this.cardSlots, include, this.cardCols, this.visibleRows, this.textSplitter, this.progressExtractor);
		}

		public Spec withGrid(int cols, int visibleRows) {
			return new Spec(this.cardSlots, this.includeTopRowUtility, Math.max(1, cols), Math.max(1, visibleRows), this.textSplitter, this.progressExtractor);
		}

		public Spec withTextSplitter(Function<ItemStack, String[]> splitter) {
			return new Spec(this.cardSlots, this.includeTopRowUtility, this.cardCols, this.visibleRows, splitter, this.progressExtractor);
		}

		public Spec withProgress(ProgressExtractor extractor) {
			return new Spec(this.cardSlots, this.includeTopRowUtility, this.cardCols, this.visibleRows, this.textSplitter, extractor);
		}
	}

	private final Spec spec;
	private final SlimScrollbar scrollbar = new SlimScrollbar(false);

	public CardScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title, Spec spec) {
		super(menu, playerInventory, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
		this.spec = spec;
	}

	public static String[] defaultSplitText(ItemStack stack) {
		String trimmed = stack.getHoverName().getString().trim();
		int lastSpace = trimmed.lastIndexOf(' ');
		if (lastSpace > 0 && lastSpace < trimmed.length() - 1) {
			String tail = trimmed.substring(lastSpace + 1);
			if (!tail.isEmpty() && (Character.isDigit(tail.charAt(0)) || tail.charAt(0) == '+' || tail.charAt(0) == '-')) {
				return new String[]{trimmed.substring(0, lastSpace), tail};
			}
		}
		return new String[]{trimmed, ""};
	}

	public static String[] splitLastWord(ItemStack stack) {
		String trimmed = stack.getHoverName().getString().trim();
		int lastSpace = trimmed.lastIndexOf(' ');
		if (lastSpace > 0 && lastSpace < trimmed.length() - 1) {
			return new String[]{trimmed.substring(0, lastSpace), trimmed.substring(lastSpace + 1)};
		}
		return new String[]{trimmed, ""};
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		List<Integer> cards = activeCardSlots();
		int maxScroll = maxScroll(cards.size());
		this.scrollbar.clamp(maxScroll);

		int startIdx = this.scrollbar.offset() * this.spec.cardCols();
		int maxVisible = Math.min(Math.max(0, cards.size() - startIdx), this.spec.visibleRows() * this.spec.cardCols());

		for (int i = 0; i < maxVisible; i++) {
			int serverSlot = cards.get(startIdx + i);
			int cx = cardRelX(i % this.spec.cardCols());
			int cy = cardRelY(i / this.spec.cardCols());
			builder.set(serverSlot, SlotRole.BUTTON, cx + 2, cy + 2, false);
		}

		placeUtilitySlots(builder, collectUtilitySlots());
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		List<Integer> cards = activeCardSlots();
		int totalRows = totalRows(cards.size());
		int maxScroll = Math.max(0, totalRows - this.spec.visibleRows());
		this.scrollbar.clamp(maxScroll);

		int startIdx = this.scrollbar.offset() * this.spec.cardCols();
		int maxVisible = Math.min(Math.max(0, cards.size() - startIdx), this.spec.visibleRows() * this.spec.cardCols());

		for (int i = 0; i < maxVisible; i++) {
			int serverSlot = cards.get(startIdx + i);
			int cx = this.leftPos + cardRelX(i % this.spec.cardCols());
			int cy = this.topPos + cardRelY(i / this.spec.cardCols());
			boolean hovered = isInside(mouseX, mouseY, cx, cy, CARD_W, CARD_H);
			GuiDrawer.drawRaisedButton(graphics, cx, cy, CARD_W, CARD_H, hovered);

			ItemStack stack = this.menu.getSlot(serverSlot).getItem();
			float progress = this.spec.progressExtractor().extract(stack);
			drawCardText(graphics, stack, cx + 20, cy + (progress >= 0.0F ? 2 : 3), CARD_W - 22);
			if (progress >= 0.0F) {
				drawCardProgressBar(graphics, cx + 20, cy + CARD_H - 4, CARD_W - 23, progress);
			}
		}

		renderScrollbar(graphics, activeScrollbarRegion());
	}

	@Override
	protected ScrollbarRegion activeScrollbarRegion() {
		List<Integer> cards = activeCardSlots();
		int totalRows = totalRows(cards.size());
		int maxScroll = Math.max(0, totalRows - this.spec.visibleRows());
		return new ScrollbarRegion(
				this.scrollbar,
				this.leftPos + scrollbarRelX(),
				this.topPos + cardRelY(0),
				SCROLLBAR_W,
				trackHeight(),
				this.leftPos + CONTENT_X_OFFSET,
				this.topPos + CONTENT_Y_OFFSET,
				CONTENT_WIDTH,
				this.contentHeight,
				maxScroll,
				this.spec.visibleRows(),
				totalRows,
				1
		);
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();
		int button = event.button();
		if (button != 0 && button != 1) {
			return false;
		}
		List<Integer> cards = activeCardSlots();
		int startIdx = this.scrollbar.offset() * this.spec.cardCols();
		int maxVisible = Math.min(Math.max(0, cards.size() - startIdx), this.spec.visibleRows() * this.spec.cardCols());
		for (int i = 0; i < maxVisible; i++) {
			int cx = this.leftPos + cardRelX(i % this.spec.cardCols());
			int cy = this.topPos + cardRelY(i / this.spec.cardCols());
			if (isInside(mx, my, cx, cy, CARD_W, CARD_H)) {
				int serverSlot = cards.get(startIdx + i);
				playClickSound();
				ContainerInput inputType = event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
				this.slotClicked(this.menu.getSlot(serverSlot), serverSlot, button, inputType);
				return true;
			}
		}
		return false;
	}

	private void drawCardText(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int maxWidth) {
		String[] parts = this.spec.textSplitter().apply(stack);
		int scaledMaxW = Math.round(maxWidth / TEXT_SCALE);
		String nameLine = this.font.plainSubstrByWidth(parts[0], scaledMaxW);
		String valueLine = parts.length > 1 ? this.font.plainSubstrByWidth(parts[1], scaledMaxW) : "";

		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(TEXT_SCALE, TEXT_SCALE);
		if (valueLine.isEmpty()) {
			graphics.text(this.font, nameLine, 0, 5, VALUE_TEXT_COLOR, true);
		} else {
			graphics.text(this.font, nameLine, 0, 0, NAME_TEXT_COLOR, true);
			graphics.text(this.font, valueLine, 0, 10, VALUE_TEXT_COLOR, true);
		}
		graphics.pose().popMatrix();
	}

	private void drawCardProgressBar(GuiGraphicsExtractor graphics, int x, int y, int width, float progress) {
		float clamped = Math.clamp(progress, 0.0F, 1.0F);
		graphics.fill(x, y, x + width, y + 2, 0xFF3A3A3A);
		int fillW = Math.round(width * clamped);
		if (fillW > 0) {
			graphics.fill(x, y, x + fillW, y + 2, 0xFF55FF55);
		}
	}

	private List<Integer> activeCardSlots() {
		int total = getContainerSlotCount();
		List<Integer> out = new ArrayList<>();
		for (int idx : this.spec.cardSlots()) {
			if (idx < 0 || idx >= total) continue;
			ItemStack stack = this.menu.getSlot(idx).getItem();
			if (!stack.isEmpty() && !SlotItemHelper.isGlassPane(stack)) {
				out.add(idx);
			}
		}
		return out;
	}

	private List<Integer> collectUtilitySlots() {
		List<Integer> out = new ArrayList<>();
		if (this.spec.includeTopRowUtility()) {
			out.addAll(collectUtilityRange(0, GRID_COLS));
		}
		for (int slot : collectBottomUtilitySlots()) {
			if (!out.contains(slot)) {
				out.add(slot);
			}
		}
		return out;
	}

	private int totalRows(int count) {
		return (count + this.spec.cardCols() - 1) / this.spec.cardCols();
	}

	private int maxScroll(int count) {
		return Math.max(0, totalRows(count) - this.spec.visibleRows());
	}

	private int cardRelX(int col) {
		int cols = this.spec.cardCols();
		int cardsW = cols * CARD_W + (cols - 1) * CARD_GAP;
		int totalW = cardsW + SCROLLBAR_GAP + SCROLLBAR_W;
		int startX = CONTENT_X_OFFSET + (CONTENT_WIDTH - totalW) / 2;
		return startX + col * (CARD_W + CARD_GAP);
	}

	private int cardRelY(int row) {
		int startY = CONTENT_Y_OFFSET + (this.contentHeight - trackHeight()) / 2;
		return startY + row * (CARD_H + CARD_GAP);
	}

	private int scrollbarRelX() {
		return cardRelX(this.spec.cardCols() - 1) + CARD_W + SCROLLBAR_GAP;
	}

	private int trackHeight() {
		return this.spec.visibleRows() * CARD_H + (this.spec.visibleRows() - 1) * CARD_GAP;
	}
}
