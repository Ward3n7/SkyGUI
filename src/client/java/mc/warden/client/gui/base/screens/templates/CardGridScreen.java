package mc.warden.client.gui.base.screens.templates;

import mc.warden.client.gui.base.screens.ServerScreen;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public abstract class CardGridScreen extends ServerScreen {
	protected static final int CARD_COLS = 2;
	protected static final int CARD_W = 74;
	protected static final int CARD_H = 20;
	protected static final int CARD_GAP = 2;
	protected static final int SCROLLBAR_W = 6;
	protected static final int SCROLLBAR_GAP = 3;
	protected static final int VISIBLE_ROWS = 4;
	protected static final float TEXT_SCALE = 0.72F;
	protected static final int NAME_TEXT_COLOR = 0xFFD0D0D0;
	protected static final int VALUE_TEXT_COLOR = 0xFFFFFFFF;

	private final SlimScrollbar scrollbar = new SlimScrollbar(false);

	protected CardGridScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
	}

	protected abstract List<Integer> getCardSlots();
	protected List<Integer> getCardUtilitySlots() {
		return getSubMenuUtilitySlots();
	}

	protected String[] splitCardText(ItemStack stack) {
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

	protected float getCardProgress(ItemStack stack) {
		return -1.0F;
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		List<Integer> cardSlots = getCardSlots();
		int totalRows = (cardSlots.size() + CARD_COLS - 1) / CARD_COLS;
		int maxScroll = Math.max(0, totalRows - VISIBLE_ROWS);
		this.scrollbar.clamp(maxScroll);

		ItemStack hovered = ItemStack.EMPTY;
		int startIdx = this.scrollbar.offset() * CARD_COLS;
		int maxVisible = Math.min(cardSlots.size() - startIdx, VISIBLE_ROWS * CARD_COLS);

		for (int i = 0; i < maxVisible; i++) {
			int serverSlot = cardSlots.get(startIdx + i);
			int cx = cardX(i % CARD_COLS);
			int cy = cardY(i / CARD_COLS);

			boolean isHovered = isInside(mouseX, mouseY, cx, cy, CARD_W, CARD_H);
			GuiDrawer.drawRaisedButton(graphics, cx, cy, CARD_W, CARD_H, isHovered);

			ItemStack stack = this.menu.getSlot(serverSlot).getItem();
			renderContainerSlotItem(graphics, this.menu.getSlot(serverSlot), cx + 2, cy + 2, mouseX, mouseY);
			float progress = getCardProgress(stack);
			drawCardText(graphics, stack, cx + 20, cy + (progress >= 0.0F ? 2 : 3), CARD_W - 22);
			if (progress >= 0.0F) {
				drawCardProgressBar(graphics, cx + 20, cy + CARD_H - 4, CARD_W - 23, progress);
			}

			if (isHovered) {
				hovered = stack;
			}
		}

		this.scrollbar.render(graphics, scrollbarX(), cardY(0), SCROLLBAR_W, trackHeight(), maxScroll, VISIBLE_ROWS, totalRows);

		ItemStack util = renderUtilityBar(graphics, getCardUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		List<Integer> cardSlots = getCardSlots();
		int totalRows = (cardSlots.size() + CARD_COLS - 1) / CARD_COLS;
		int maxScroll = Math.max(0, totalRows - VISIBLE_ROWS);
		if (button == 0 && this.scrollbar.handleMouseDown(mx, my, scrollbarX(), cardY(0), SCROLLBAR_W, trackHeight(), maxScroll)) {
			return true;
		}

		int startIdx = this.scrollbar.offset() * CARD_COLS;
		int maxVisible = Math.min(cardSlots.size() - startIdx, VISIBLE_ROWS * CARD_COLS);

		for (int i = 0; i < maxVisible; i++) {
			int cx = cardX(i % CARD_COLS);
			int cy = cardY(i / CARD_COLS);
			if (isInside(mx, my, cx, cy, CARD_W, CARD_H)) {
				playClickSound();
				clickServerButton(cardSlots.get(startIdx + i), button, inputType);
				return true;
			}
		}

		return handleUtilityBarClick(getCardUtilitySlots(), mx, my, button, inputType);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.scrollbar.handleMouseUp();
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		int totalRows = (getCardSlots().size() + CARD_COLS - 1) / CARD_COLS;
		int maxScroll = Math.max(0, totalRows - VISIBLE_ROWS);
		if (this.scrollbar.handleMouseDrag(event.y(), cardY(0), trackHeight(), maxScroll)) {
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		int contentX = this.panelX + CONTENT_X_OFFSET;
		int contentY = this.panelY + CONTENT_Y_OFFSET;
		if (isInside(mouseX, mouseY, contentX, contentY, CONTENT_WIDTH, this.contentHeight)) {
			int totalRows = (getCardSlots().size() + CARD_COLS - 1) / CARD_COLS;
			int maxScroll = Math.max(0, totalRows - VISIBLE_ROWS);
			this.scrollbar.scrollBy(verticalAmount > 0 ? -1 : 1, maxScroll);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	private void drawCardText(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int maxWidth) {
		String[] parts = splitCardText(stack);
		int scaledMaxW = Math.round(maxWidth / TEXT_SCALE);
		String nameLine = this.font.plainSubstrByWidth(parts[0], scaledMaxW);
		String valueLine = this.font.plainSubstrByWidth(parts[1], scaledMaxW);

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

	private int cardX(int col) {
		int cardsW = CARD_COLS * CARD_W + (CARD_COLS - 1) * CARD_GAP;
		int totalW = cardsW + SCROLLBAR_GAP + SCROLLBAR_W;
		int startX = centeredOrigin(this.panelX + CONTENT_X_OFFSET, CONTENT_WIDTH, totalW);
		return startX + col * (CARD_W + CARD_GAP);
	}

	private int cardY(int row) {
		int startY = centeredOrigin(this.panelY + CONTENT_Y_OFFSET, this.contentHeight, trackHeight());
		return startY + row * (CARD_H + CARD_GAP);
	}

	private int scrollbarX() {
		return cardX(CARD_COLS - 1) + CARD_W + SCROLLBAR_GAP;
	}
	private int trackHeight() {
		return VISIBLE_ROWS * CARD_H + (VISIBLE_ROWS - 1) * CARD_GAP;
	}
}
