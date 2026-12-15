package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.screens.ServerScreen;
import mc.warden.client.gui.base.widgets.SideTab;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public class CalendarScreen extends ServerScreen {
	private static final int CAL_ROWS = 5;
	private static final int CAL_COLS = 7;
	private static final int CAL_START_COL = 1;
	private static final int CELL_W = 22;
	private static final int CELL_H = 17;
	private static final int CELL_GAP = 1;

	private static final int POPUP_W = 140;
	private static final int POPUP_GAP = 4;
	private static final long SLIDE_DURATION_MS = 140L;

	private final long openedAtMs = System.currentTimeMillis();
	private int selectedSlot = -1;

	public CalendarScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, CAL_ROWS, UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.contains(", year ");
	}

	@Override
	protected void init() {
		super.init();
		updatePanelPosition();
	}

	@Override
	protected void setupTabs() {}
	@Override
	protected void onTabSelected(SideTab tab) {}

	@Override
	protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
		graphics.text(this.font, this.title, this.panelX + 8, this.panelY + 5, HEADER_TEXT_COLOR, false);
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		updatePanelPosition();
		int boxX = this.panelX + CONTENT_X_OFFSET;
		int boxY = this.panelY + CONTENT_Y_OFFSET;
		GuiDrawer.drawRecessedBox(graphics, boxX, boxY, CONTENT_WIDTH, this.contentHeight);

		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();
		int gridW = CAL_COLS * CELL_W + (CAL_COLS - 1) * CELL_GAP;
		int gridH = CAL_ROWS * CELL_H + (CAL_ROWS - 1) * CELL_GAP;
		int startX = centeredOrigin(boxX, CONTENT_WIDTH, gridW);
		int startY = centeredOrigin(boxY, this.contentHeight, gridH);

		for (int r = 0; r < CAL_ROWS; r++) {
			for (int c = 0; c < CAL_COLS; c++) {
				int slot = r * GRID_COLS + (CAL_START_COL + c);
				if (slot >= total) continue;
				ItemStack stack = this.menu.getSlot(slot).getItem();
				if (stack.isEmpty() || isGlassPane(stack)) continue;

				int cx = startX + c * (CELL_W + CELL_GAP);
				int cy = startY + r * (CELL_H + CELL_GAP);
				boolean isHovered = isInside(mouseX, mouseY, cx, cy, CELL_W, CELL_H);
				boolean isSelected = slot == this.selectedSlot;
				int day = stack.getCount();

				drawCalendarCell(graphics, stack, day, cx, cy, isHovered, isSelected);
				if (isHovered) {
					hovered = stack;
				}
			}
		}

		ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		renderRightEventPopup(graphics);
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		int boxX = this.panelX + CONTENT_X_OFFSET;
		int boxY = this.panelY + CONTENT_Y_OFFSET;
		int gridW = CAL_COLS * CELL_W + (CAL_COLS - 1) * CELL_GAP;
		int gridH = CAL_ROWS * CELL_H + (CAL_ROWS - 1) * CELL_GAP;
		int startX = centeredOrigin(boxX, CONTENT_WIDTH, gridW);
		int startY = centeredOrigin(boxY, this.contentHeight, gridH);
		int total = getContainerSlotCount();

		for (int r = 0; r < CAL_ROWS; r++) {
			for (int c = 0; c < CAL_COLS; c++) {
				int slot = r * GRID_COLS + (CAL_START_COL + c);
				if (slot >= total) continue;
				ItemStack stack = this.menu.getSlot(slot).getItem();
				if (stack.isEmpty() || isGlassPane(stack)) continue;

				int cx = startX + c * (CELL_W + CELL_GAP);
				int cy = startY + r * (CELL_H + CELL_GAP);
				if (isInside(mx, my, cx, cy, CELL_W, CELL_H)) {
					playClickSound();
					this.selectedSlot = (this.selectedSlot == slot) ? -1 : slot;
					return true;
				}
			}
		}

		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		return handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, inputType);
	}

	private void drawCalendarCell(
			GuiGraphicsExtractor graphics,
			ItemStack stack,
			int day,
			int cx,
			int cy,
			boolean hovered,
			boolean selected
	) {
		boolean isEvent = stack.getItem() != Items.PAPER || stack.hasFoil();
		GuiDrawer.drawRaisedButton(graphics, cx, cy, CELL_W, CELL_H, hovered || selected);

		int dayColor = selected ? 0xFF55FFFF : (isEvent ? 0xFF55FF55 : 0xFFFFFFFF);
		GuiDrawer.drawScaledText(graphics, this.font, String.valueOf(day), cx + 2, cy + 2, 0.68F, dayColor, true);

		if (isEvent) {
			GuiDrawer.drawScaledItem(graphics, stack, cx + CELL_W - 12, cy + CELL_H - 12, 0.68F);
		}
	}

	private void renderRightEventPopup(GuiGraphicsExtractor graphics) {
		if (this.selectedSlot < 0 || this.selectedSlot >= getContainerSlotCount()) {
			return;
		}
		ItemStack stack = this.menu.getSlot(this.selectedSlot).getItem();
		if (stack.isEmpty() || isGlassPane(stack)) {
			return;
		}

		int px = this.panelX + PANEL_WIDTH + POPUP_GAP;
		int py = this.panelY + 4;
		if (px + POPUP_W > this.width - 4) {
			px = Math.max(4, this.panelX - POPUP_W - POPUP_GAP);
		}

		List<FormattedCharSequence> wrapped = new java.util.ArrayList<>();
		int maxTextW = POPUP_W - 16;
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore != null) {
			for (Component line : lore.lines()) {
				if (line.getString().isBlank()) {
					wrapped.add(FormattedCharSequence.EMPTY);
				} else {
					wrapped.addAll(this.font.split(line, Math.round(maxTextW / 0.78F)));
				}
			}
		}

		int popupH = Math.min(180, Math.max(48, 32 + wrapped.size() * 8));
		GuiDrawer.drawRaisedButton(graphics, px, py, POPUP_W, popupH, false);
		GuiDrawer.drawRecessedBox(graphics, px + 4, py + 22, POPUP_W - 8, popupH - 26);

		graphics.item(stack, px + 5, py + 4);
		String titleStr = this.font.plainSubstrByWidth(stack.getHoverName().getString(), POPUP_W - 28);
		graphics.text(this.font, titleStr, px + 24, py + 8, 0xFFFFFFFF, true);

		int lineY = py + 25;
		graphics.enableScissor(px + 5, py + 23, px + POPUP_W - 5, py + popupH - 5);
		for (FormattedCharSequence line : wrapped) {
			if (lineY > py + popupH - 9) break;
			GuiDrawer.drawScaledText(graphics, this.font, line, px + 7, lineY, 0.78F, 0xFFE0E0E0, false);
			lineY += 8;
		}
		graphics.disableScissor();
	}

	private void updatePanelPosition() {
		int centeredX = centeredOrigin(0, this.width, PANEL_WIDTH);
		int baseX = this.selectedSlot >= 0
				? Math.max(4, Math.min(centeredX, this.width - PANEL_WIDTH - POPUP_GAP - POPUP_W - 4))
				: centeredX;

		long elapsed = Math.min(SLIDE_DURATION_MS, Math.max(0L, System.currentTimeMillis() - this.openedAtMs));
		float t = 1.0F - (elapsed / (float) SLIDE_DURATION_MS);
		int slideOffset = Math.round(28.0F * t * t);
		this.panelX = baseX + slideOffset;
		this.leftPos = this.panelX;
	}
}
