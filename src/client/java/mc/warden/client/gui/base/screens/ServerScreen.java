package mc.warden.client.gui.base.screens;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.widgets.SideTab;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public abstract class ServerScreen extends BaseScreen {
	protected static final int UTILITY_BTN_SIZE = 18;
	protected static final int UTILITY_BTN_GAP = 2;
	protected static final int UTILITY_BAR_TOP_GAP = 6;
	protected static final int UTILITY_BAR_EXTRA_HEIGHT = 18;
	protected static final int UTILITY_ROW_SLOTS = 9;

	protected ServerScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title,
			int gridRows,
			int extraMiddleHeight
	) {
		super(menu, playerInventory, title, gridRows, extraMiddleHeight);
	}

	@Override
	protected AbstractContainerMenu getActiveMenu() {
		return this.menu;
	}

	protected int getContainerSlotCount() {
		return Math.max(0, this.menu.slots.size() - PLAYER_INV_SLOTS);
	}

	protected final void syncGridSlotPositions() {
		int total = getContainerSlotCount();
		int upperEnd = Math.max(0, total - UTILITY_ROW_SLOTS);
		for (int i = 0; i < upperEnd; i++) {
			Slot slot = this.menu.getSlot(i);
			ItemStack stack = slot.getItem();
			if ((!stack.isEmpty() && !isHiddenSlot(stack)) || (stack.isEmpty() && includeEmptySlot(i))) {
				slot.x = serverSlotX(i) - this.leftPos + SLOT_PADDING;
				slot.y = serverSlotY(i) - this.topPos + SLOT_PADDING;
			}
		}
		syncUtilityBarSlotPositions(getSubMenuUtilitySlots());
	}

	protected final void syncSubMenuSlotPositions() {
		List<List<Integer>> rows = getSubMenuRows();
		int totalRows = rows.size();
		for (int r = 0; r < totalRows; r++) {
			List<Integer> rowSlots = rows.get(r);
			int sy = subMenuRowY(r, totalRows);
			for (int c = 0; c < rowSlots.size(); c++) {
				int sx = subMenuRowSlotX(c, rowSlots.size());
				Slot slot = this.menu.getSlot(rowSlots.get(c));
				slot.x = sx - this.leftPos + SLOT_PADDING;
				slot.y = sy - this.topPos + SLOT_PADDING;
			}
		}
		syncUtilityBarSlotPositions(getSubMenuUtilitySlots());
	}

	protected final void syncUtilityBarSlotPositions(List<Integer> utilSlots) {
		if (utilSlots == null || utilSlots.isEmpty()) {
			return;
		}
		int total = getContainerSlotCount();
		int barX = utilityBarX(utilSlots.size());
		int barY = utilityBarY();
		int iconOffset = (UTILITY_BTN_SIZE - SLOT_INNER_SIZE) / 2;
		for (int i = 0; i < utilSlots.size(); i++) {
			int idx = utilSlots.get(i);
			if (idx >= 0 && idx < total) {
				Slot slot = this.menu.getSlot(idx);
				slot.x = barX + i * (UTILITY_BTN_SIZE + UTILITY_BTN_GAP) + iconOffset - this.leftPos;
				slot.y = barY + iconOffset - this.topPos;
			}
		}
	}

	protected static int computeUpperRows(AbstractContainerMenu menu) {
		int containerSlots = Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS);
		int upperRows = Math.max(1, (containerSlots - UTILITY_ROW_SLOTS + GRID_COLS - 1) / GRID_COLS);
		return Math.min(5, upperRows);
	}

	@Override
	protected void setupTabs() {}
	@Override
	protected void onTabSelected(SideTab tab){}
	@Override
	protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
		graphics.text(this.font, this.title, this.panelX + 8, this.panelY + 5, HEADER_TEXT_COLOR, false);
	}

	protected static boolean isGlassPane(ItemStack stack) {
		return SlotItemHelper.isGlassPane(stack);
	}

	protected boolean isHiddenSlot(ItemStack stack) {
		return isGlassPane(stack);
	}

	protected boolean includeEmptySlot(int slot) {
		return false;
	}

	protected final void clickServerButton(int slotIndex, int button, ContainerInput inputType) {
		ItemStack beforeSlot = this.menu.getSlot(slotIndex).getItem().copy();
		ItemStack beforeCarried = this.menu.getCarried().copy();
		clickContainerSlot(slotIndex, button, inputType);
		this.menu.getSlot(slotIndex).set(beforeSlot);
		this.menu.setCarried(beforeCarried);
	}

	protected final ItemStack renderServerSlot(
			GuiGraphicsExtractor graphics,
			int serverSlot,
			int sx,
			int sy,
			int mouseX,
			int mouseY
	) {
		return renderServerSlot(graphics, serverSlot, sx, sy, mouseX, mouseY, null, null);
	}

	protected final ItemStack renderServerSlot(
			GuiGraphicsExtractor graphics,
			int serverSlot,
			int sx,
			int sy,
			int mouseX,
			int mouseY,
			Identifier emptyPlaceholderSprite
	) {
		return renderServerSlot(graphics, serverSlot, sx, sy, mouseX, mouseY, emptyPlaceholderSprite, null);
	}

	protected final ItemStack renderServerSlot(
			GuiGraphicsExtractor graphics,
			int serverSlot,
			int sx,
			int sy,
			int mouseX,
			int mouseY,
			ItemStack emptyPlaceholderItem
	) {
		return renderServerSlot(graphics, serverSlot, sx, sy, mouseX, mouseY, null, emptyPlaceholderItem);
	}

	private ItemStack renderServerSlot(
			GuiGraphicsExtractor graphics,
			int serverSlot,
			int sx,
			int sy,
			int mouseX,
			int mouseY,
			Identifier emptyPlaceholderSprite,
			ItemStack emptyPlaceholderItem
	) {
		GuiDrawer.drawRecessedBox(graphics, sx, sy, SLOT_SIZE, SLOT_SIZE);
		ItemStack stack = this.menu.getSlot(serverSlot).getItem();
		boolean emptyOrGlass = stack.isEmpty() || isHiddenSlot(stack);
		boolean isHovered = isInside(mouseX, mouseY, sx + SLOT_PADDING, sy + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE);
		if (isHovered) {
			GuiDrawer.drawSlotHighlightBack(graphics, sx + SLOT_PADDING, sy + SLOT_PADDING);
		}
		if (!emptyOrGlass) {
			renderContainerSlotItem(graphics, this.menu.getSlot(serverSlot), sx + SLOT_PADDING, sy + SLOT_PADDING, mouseX, mouseY);
		} else if (emptyPlaceholderSprite != null) {
			GuiDrawer.drawSlotPlaceholder(graphics, emptyPlaceholderSprite, sx + SLOT_PADDING, sy + SLOT_PADDING);
		} else if (emptyPlaceholderItem != null && !emptyPlaceholderItem.isEmpty()) {
			GuiDrawer.drawSlotPlaceholderItem(graphics, emptyPlaceholderItem, sx + SLOT_PADDING, sy + SLOT_PADDING);
		}
		if (isHovered) {
			GuiDrawer.drawSlotHighlightFront(graphics, sx + SLOT_PADDING, sy + SLOT_PADDING);
			if (!emptyOrGlass) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	protected final ItemStack renderServerButton(
			GuiGraphicsExtractor graphics,
			int serverSlot,
			int bx,
			int by,
			int mouseX,
			int mouseY
	) {
		boolean hoveredBtn = isInside(mouseX, mouseY, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE);
		GuiDrawer.drawRaisedButton(graphics, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE, hoveredBtn);

		ItemStack stack = this.menu.getSlot(serverSlot).getItem();
		if (!stack.isEmpty() && !isGlassPane(stack)) {
			renderContainerSlotItem(graphics, this.menu.getSlot(serverSlot), bx + SLOT_PADDING, by + SLOT_PADDING, mouseX, mouseY);
			if (hoveredBtn) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	protected final ItemStack renderSubMenuSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {return renderSubMenu(graphics, mouseX, mouseY, false);}
	protected final ItemStack renderSubMenuButtons(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {return renderSubMenu(graphics, mouseX, mouseY, true);}

	private ItemStack renderSubMenu(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean asButtons) {
		ItemStack hovered = ItemStack.EMPTY;
		List<List<Integer>> rows = getSubMenuRows();
		int totalRows = rows.size();
		for (int r = 0; r < totalRows; r++) {
			List<Integer> rowSlots = rows.get(r);
			int sy = subMenuRowY(r, totalRows);
			for (int c = 0; c < rowSlots.size(); c++) {
				int sx = subMenuRowSlotX(c, rowSlots.size());
				ItemStack stack = asButtons
						? renderServerButton(graphics, rowSlots.get(c), sx, sy, mouseX, mouseY)
						: renderServerSlot(graphics, rowSlots.get(c), sx, sy, mouseX, mouseY);
				if (!stack.isEmpty()) {
					hovered = stack;
				}
			}
		}
		return hovered;
	}

	protected final boolean handleSubMenuSlotClick(double mx, double my, int button, ContainerInput inputType) {
		int slot = getSubMenuSlotAt(mx, my);
		if (slot >= 0) {
			clickServerButton(slot, button, inputType);
			return true;
		}
		return false;
	}

	protected final int getSubMenuSlotAt(double mx, double my) {
		List<List<Integer>> rows = getSubMenuRows();
		int totalRows = rows.size();
		for (int r = 0; r < totalRows; r++) {
			List<Integer> rowSlots = rows.get(r);
			int sy = subMenuRowY(r, totalRows);
			for (int c = 0; c < rowSlots.size(); c++) {
				int sx = subMenuRowSlotX(c, rowSlots.size());
				if (isInside(mx, my, sx + SLOT_PADDING, sy + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
					return rowSlots.get(c);
				}
			}
		}
		return -1;
	}

	protected final ItemStack renderUtilityBar(
			GuiGraphicsExtractor graphics,
			List<Integer> slots,
			int mouseX,
			int mouseY
	) {
		if (slots.isEmpty()) {
			return ItemStack.EMPTY;
		}
		ItemStack hovered = ItemStack.EMPTY;
		int barX = utilityBarX(slots.size());
		int barY = utilityBarY();

		for (int i = 0; i < slots.size(); i++) {
			int serverSlot = slots.get(i);
			int bx = barX + i * (UTILITY_BTN_SIZE + UTILITY_BTN_GAP);
			boolean hoveredBtn = isInside(mouseX, mouseY, bx, barY, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE);
			GuiDrawer.drawRaisedButton(graphics, bx, barY, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE, hoveredBtn);

			ItemStack stack = this.menu.getSlot(serverSlot).getItem();
			if (!stack.isEmpty() && !isGlassPane(stack)) {
				int iconOffset = (UTILITY_BTN_SIZE - SLOT_INNER_SIZE) / 2;
				renderContainerSlotItem(graphics, this.menu.getSlot(serverSlot), bx + iconOffset, barY + iconOffset, mouseX, mouseY);
				if (hoveredBtn) {
					hovered = stack;
				}
			}
		}
		return hovered;
	}

	protected final boolean handleUtilityBarClick(
			List<Integer> slots,
			double mx,
			double my,
			int button,
			ContainerInput inputType
	) {
		int serverSlot = getUtilityBarSlotAt(slots, mx, my);
		if (serverSlot >= 0) {
			if (!this.menu.getSlot(serverSlot).getItem().isEmpty()) {
				playClickSound();
				clickServerButton(serverSlot, button, inputType);
			}
			return true;
		}
		return false;
	}

	protected final int getUtilityBarSlotAt(List<Integer> slots, double mx, double my) {
		if (slots.isEmpty()) {
			return -1;
		}
		int barX = utilityBarX(slots.size());
		int barY = utilityBarY();
		for (int i = 0; i < slots.size(); i++) {
			int bx = barX + i * (UTILITY_BTN_SIZE + UTILITY_BTN_GAP);
			if (isInside(mx, my, bx, barY, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
				return slots.get(i);
			}
		}
		return -1;
	}

	protected final ItemStack renderPackedSlots(
			GuiGraphicsExtractor graphics,
			List<Integer> serverSlots,
			int mouseX,
			int mouseY
	) {
		ItemStack hovered = ItemStack.EMPTY;
		for (int i = 0; i < serverSlots.size(); i++) {
			int col = (i % GRID_COLS) + 1;
			int row = (i / GRID_COLS) + 1;
			if (row > this.gridRows) break;
			ItemStack stack = renderServerSlot(graphics, serverSlots.get(i), gridSlotX(col), gridSlotY(row), mouseX, mouseY);
			if (!stack.isEmpty()) hovered = stack;
		}
		return hovered;
	}

	protected final boolean handlePackedSlotClick(
			List<Integer> serverSlots,
			double mx,
			double my,
			int button,
			ContainerInput inputType
	) {
		for (int i = 0; i < serverSlots.size(); i++) {
			int col = (i % GRID_COLS) + 1;
			int row = (i / GRID_COLS) + 1;
			if (row > this.gridRows) break;
			int sx = gridSlotX(col);
			int sy = gridSlotY(row);
			if (isInside(mx, my, sx + SLOT_PADDING, sy + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
				clickServerButton(serverSlots.get(i), button, inputType);
				return true;
			}
		}
		return false;
	}

	protected final List<Integer> collectRegionSlots(int startRow, int startCol, int rows, int cols) {
		List<Integer> slots = new ArrayList<>(rows * cols);
		int total = getContainerSlotCount();
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				int serverSlot = (startRow + r) * GRID_COLS + (startCol + c);
				if (serverSlot >= total) continue;
				ItemStack stack = this.menu.getSlot(serverSlot).getItem();
				if (!stack.isEmpty() && !isGlassPane(stack)) {
					slots.add(serverSlot);
				}
			}
		}
		return slots;
	}

	protected final List<Integer> collectValidSlots(int... candidateSlots) {
		List<Integer> slots = new ArrayList<>(candidateSlots.length);
		int total = getContainerSlotCount();
		for (int slot : candidateSlots) {
			if (slot < 0 || slot >= total) continue;
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (!stack.isEmpty() && !isGlassPane(stack)) {
				slots.add(slot);
			}
		}
		return slots;
	}

	protected final SideTab createTabFromSlot(int slot) {
		if (slot < 0 || slot >= getContainerSlotCount()) {
			return null;
		}
		ItemStack stack = this.menu.getSlot(slot).getItem();
		if (stack.isEmpty() || isGlassPane(stack)) {
			return null;
		}
		Component name = stack.getHoverName();
		return new SideTab(
				"slot_" + slot,
				stack.copy(),
				name,
				List.of(name.getString().toLowerCase(java.util.Locale.ROOT))
		);
	}

	protected final boolean populateServerTabs(int[] leftSlots, int rightSlot) {
		List<SideTab> liveLeft = new ArrayList<>(leftSlots.length);
		for (int slot : leftSlots) {
			SideTab tab = createTabFromSlot(slot);
			if (tab != null) liveLeft.add(tab);
		}
		SideTab rightTab = rightSlot >= 0 ? createTabFromSlot(rightSlot) : null;

		if (liveLeft.isEmpty() && rightTab == null) {
			return false;
		}
		getLeftTabs().clear();
		getLeftTabs().addAll(liveLeft);
		getRightTabs().clear();
		if (rightTab != null) {
			getRightTabs().add(rightTab);
		}
		return liveLeft.size() == leftSlots.length && (rightSlot < 0 || rightTab != null);
	}

	protected final void selectTabMatchingTitle() {
		String titleText = this.title.getString();
		for (SideTab tab : getLeftTabs()) {
			if (tab.matches(titleText)) {
				setActiveTabId(tab.id());
				return;
			}
		}
		for (SideTab tab : getRightTabs()) {
			if (tab.matches(titleText)) {
				setActiveTabId(tab.id());
				return;
			}
		}
	}

	protected final boolean clickMatchingServerTabSlot(SideTab tab) {
		int containerSlots = getContainerSlotCount();
		for (int i = 0; i < containerSlots; i++) {
			ItemStack stack = this.menu.getSlot(i).getItem();
			if (!stack.isEmpty() && tab.matches(stack.getHoverName().getString())) {
				clickServerButton(i, 0, ContainerInput.PICKUP);
				return true;
			}
		}
		return false;
	}

	protected final List<List<Integer>> getSubMenuRows() {
		int containerSlots = getContainerSlotCount();
		int upperRows = Math.max(0, (containerSlots - UTILITY_ROW_SLOTS) / GRID_COLS);
		List<List<Integer>> rows = new ArrayList<>();
		for (int r = 0; r < upperRows; r++) {
			List<Integer> rowSlots = new ArrayList<>();
			for (int c = 0; c < GRID_COLS; c++) {
				int idx = r * GRID_COLS + c;
				ItemStack stack = this.menu.getSlot(idx).getItem();
				if ((!stack.isEmpty() && !isHiddenSlot(stack)) || (stack.isEmpty() && includeEmptySlot(idx))) {
					rowSlots.add(idx);
				}
			}
			if (!rowSlots.isEmpty()) {
				rows.add(rowSlots);
			}
		}
		return rows;
	}

	protected final List<Integer> getSubMenuUtilitySlots() {
		int containerSlots = getContainerSlotCount();
		int start = Math.max(0, containerSlots - UTILITY_ROW_SLOTS);
		return collectUtilityRange(start, containerSlots);
	}

	protected final List<Integer> getTopAndBottomUtilitySlots() {
		List<Integer> slots = collectUtilityRange(0, Math.min(UTILITY_ROW_SLOTS, getContainerSlotCount()));
		slots.addAll(getSubMenuUtilitySlots());
		return slots;
	}

	protected final List<Integer> collectUtilityRange(int startInclusive, int endExclusive) {
		int clampedEnd = Math.min(endExclusive, getContainerSlotCount());
		List<Integer> slots = new ArrayList<>();
		for (int i = Math.max(0, startInclusive); i < clampedEnd; i++) {
			if (isValidUtilitySlot(i)) {
				slots.add(i);
			}
		}
		return slots;
	}

	protected final boolean isValidUtilitySlot(int slot) {
		ItemStack stack = this.menu.getSlot(slot).getItem();
		return !stack.isEmpty() && !isGlassPane(stack) && stack.getItem() != Items.BARRIER;
	}

	protected static float parseLorePercent(ItemStack stack) {
		return SlotItemHelper.parseLorePercent(stack);
	}

	private int subMenuRowSlotX(int col, int itemsInRow) {
		return centeredOrigin(this.panelX + CONTENT_X_OFFSET, CONTENT_WIDTH, itemsInRow * SLOT_SIZE) + col * SLOT_SIZE;
	}

	private int subMenuRowY(int rowIndex, int totalRows) {
		int startY = centeredOrigin(this.panelY + CONTENT_Y_OFFSET, this.contentHeight, totalRows * SLOT_SIZE);
		return startY + rowIndex * SLOT_SIZE;
	}

	private int utilityBarX(int count) {
		int barWidth = count * UTILITY_BTN_SIZE + (count - 1) * UTILITY_BTN_GAP;
		return centeredOrigin(this.panelX, PANEL_WIDTH, barWidth);
	}

	protected final int utilityBarY() {
		return this.panelY + CONTENT_Y_OFFSET + this.contentHeight + UTILITY_BAR_TOP_GAP;
	}

	protected final int serverSlotX(int slot) {
		return gridSlotX((slot % GRID_COLS) + 1);
	}

	protected final int serverSlotY(int slot) {
		return gridSlotY((slot / GRID_COLS) + 1);
	}

	protected final boolean isServerSlotHit(int slot, double mx, double my) {
		return isInside(mx, my, serverSlotX(slot) + SLOT_PADDING, serverSlotY(slot) + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE);
	}

	protected final boolean isServerButtonHit(int slot, double mx, double my) {
		return isInside(mx, my, serverSlotX(slot), serverSlotY(slot), UTILITY_BTN_SIZE, UTILITY_BTN_SIZE);
	}

	protected final ItemStack renderServerSlotGrid(GuiGraphicsExtractor graphics, int[] slots, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();
		for (int slot : slots) {
			if (slot >= total) continue;
			ItemStack h = renderServerSlot(graphics, slot, serverSlotX(slot), serverSlotY(slot), mouseX, mouseY);
			if (!h.isEmpty()) hovered = h;
		}
		return hovered;
	}

	protected final boolean handleServerSlotGridClick(int[] slots, double mx, double my, int button, ContainerInput inputType) {
		int total = getContainerSlotCount();
		for (int slot : slots) {
			if (slot < total && isServerSlotHit(slot, mx, my)) {
				clickServerButton(slot, button, inputType);
				return true;
			}
		}
		return false;
	}

	protected final int wideUpperX(int upperWidth) {
		return this.panelX + (PANEL_WIDTH - upperWidth) / 2;
	}

	protected final int wideBoxX(int upperWidth) {
		return wideUpperX(upperWidth) + 7;
	}

	protected final int wideBoxY() {
		return this.panelY + CONTENT_Y_OFFSET;
	}

	protected final int wideBoxW(int upperWidth) {
		return upperWidth - 14;
	}

	protected final void drawWideUpperPanelFrame(GuiGraphicsExtractor graphics, int upperWidth) {
		int ux = wideUpperX(upperWidth);
		int upperH = CONTENT_Y_OFFSET + this.contentHeight + UTILITY_BAR_EXTRA_HEIGHT + 18;
		GuiDrawer.drawPanelBackground(graphics, ux, this.panelY, upperWidth, upperH);
		GuiDrawer.drawRecessedBox(graphics, wideBoxX(upperWidth), wideBoxY(), wideBoxW(upperWidth), this.contentHeight);
		graphics.text(this.font, this.title, ux + 8, this.panelY + 5, HEADER_TEXT_COLOR, false);
	}
}
