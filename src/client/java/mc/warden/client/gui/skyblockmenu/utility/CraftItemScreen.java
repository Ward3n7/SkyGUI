package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.screens.ServerScreen;
import mc.warden.client.gui.base.widgets.SideTab;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class CraftItemScreen extends ServerScreen {
	private static final int[] CRAFT_GRID_SLOTS = {
			10, 11, 12,
			19, 20, 21,
			28, 29, 30
	};
	private static final int RESULT_SLOT = 23;
	private static final int[] QUICK_CRAFT_SLOTS = {16, 25, 34};
	private static final int BACK_SLOT = 48;

	private static final int GRID_ORIGIN_X = 30;
	private static final int GRID_ORIGIN_Y = 17;
	private static final int RESULT_X = 124;
	private static final int RESULT_Y = 35;
	private static final int RECIPE_BTN_X = 5;
	private static final int RECIPE_BTN_Y = 35;
	private static final int RECIPE_BTN_W = 20;
	private static final int RECIPE_BTN_H = 18;

	private static final int EXT_GAP = 2;
	private static final int EXT_W = 28;
	private static final int EXT_H = 66;
	private static final int EXT_Y_OFFSET = 10;

	public CraftItemScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 3, 0);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("craft item");
	}

	@Override
	protected boolean isHiddenSlot(ItemStack stack) {
		return false;
	}

	@Override
	protected void setupTabs() {}
	@Override
	protected void onTabSelected(SideTab tab) {}

	@Override
	protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
		GuiDrawer.drawCraftingTableTop(graphics, this.panelX, this.panelY);
		graphics.text(this.font, "Crafting", this.panelX + 28, this.panelY + 6, HEADER_TEXT_COLOR, false);
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();

		int rbx = this.panelX + RECIPE_BTN_X;
		int rby = this.panelY + RECIPE_BTN_Y;
		boolean recipeHovered = isInside(mouseX, mouseY, rbx, rby, RECIPE_BTN_W, RECIPE_BTN_H);
		GuiDrawer.drawRecipeBookButton(graphics, rbx, rby, recipeHovered);

		for (int i = 0; i < CRAFT_GRID_SLOTS.length; i++) {
			int slot = CRAFT_GRID_SLOTS[i];
			if (slot >= total) continue;
			int sx = this.panelX + GRID_ORIGIN_X + (i % 3) * SLOT_SIZE;
			int sy = this.panelY + GRID_ORIGIN_Y + (i / 3) * SLOT_SIZE;
			ItemStack h = renderSlotOverlay(graphics, slot, sx, sy, mouseX, mouseY, false);
			if (!h.isEmpty()) hovered = h;
		}

		if (RESULT_SLOT < total) {
			ItemStack h = renderSlotOverlay(graphics, RESULT_SLOT, this.panelX + RESULT_X - 1, this.panelY + RESULT_Y - 1, mouseX, mouseY, true);
			if (!h.isEmpty()) hovered = h;
		}

		if (BACK_SLOT < total && this.menu.getSlot(BACK_SLOT).getItem().getItem() == Items.ARROW) {
			ItemStack h = renderServerButton(graphics, BACK_SLOT, this.panelX + PANEL_WIDTH - 24, this.panelY + 4, mouseX, mouseY);
			if (!h.isEmpty()) hovered = h;
		}

		int extX = extX();
		int extY = extY();
		GuiDrawer.drawPanelBackground(graphics, extX, extY, EXT_W, EXT_H);
		for (int i = 0; i < QUICK_CRAFT_SLOTS.length; i++) {
			int slot = QUICK_CRAFT_SLOTS[i];
			if (slot >= total) continue;
			ItemStack h = renderServerSlot(graphics, slot, extX + 5, extY + 6 + i * SLOT_SIZE, mouseX, mouseY);
			if (!h.isEmpty()) hovered = h;
		}

		return hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int total = getContainerSlotCount();

		for (int i = 0; i < CRAFT_GRID_SLOTS.length; i++) {
			int slot = CRAFT_GRID_SLOTS[i];
			if (slot >= total) continue;
			int sx = this.panelX + GRID_ORIGIN_X + (i % 3) * SLOT_SIZE;
			int sy = this.panelY + GRID_ORIGIN_Y + (i / 3) * SLOT_SIZE;
			if (isInside(mx, my, sx, sy, SLOT_SIZE, SLOT_SIZE)) {
				clickContainerSlot(slot, button, inputType);
				return true;
			}
		}

		if (RESULT_SLOT < total && isInside(mx, my, this.panelX + RESULT_X - 4, this.panelY + RESULT_Y - 4, 24, 24)) {
			clickContainerSlot(RESULT_SLOT, button, inputType);
			return true;
		}

		if (BACK_SLOT < total && this.menu.getSlot(BACK_SLOT).getItem().getItem() == Items.ARROW) {
			int bx = this.panelX + PANEL_WIDTH - 24;
			int by = this.panelY + 4;
			if (isInside(mx, my, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
				playClickSound();
				clickServerButton(BACK_SLOT, button, inputType);
				return true;
			}
		}

		int extX = extX();
		int extY = extY();
		for (int i = 0; i < QUICK_CRAFT_SLOTS.length; i++) {
			int slot = QUICK_CRAFT_SLOTS[i];
			if (slot >= total) continue;
			int sx = extX + 5;
			int sy = extY + 6 + i * SLOT_SIZE;
			if (isInside(mx, my, sx + SLOT_PADDING, sy + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
				clickServerButton(slot, button, inputType);
				return true;
			}
		}

		return false;
	}

	private ItemStack renderSlotOverlay(
			GuiGraphicsExtractor graphics,
			int slot,
			int sx,
			int sy,
			int mouseX,
			int mouseY,
			boolean hideBarrier
	) {
		ItemStack stack = this.menu.getSlot(slot).getItem();
		boolean hidden = stack.isEmpty() || (hideBarrier && stack.getItem() == Items.BARRIER);
		boolean hovered = isInside(mouseX, mouseY, sx + SLOT_PADDING, sy + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE);
		if (hovered) {
			GuiDrawer.drawSlotHighlightBack(graphics, sx + SLOT_PADDING, sy + SLOT_PADDING);
		}
		if (!hidden) {
			graphics.item(stack, sx + SLOT_PADDING, sy + SLOT_PADDING);
			graphics.itemDecorations(this.font, stack, sx + SLOT_PADDING, sy + SLOT_PADDING);
		}
		if (hovered) {
			GuiDrawer.drawSlotHighlightFront(graphics, sx + SLOT_PADDING, sy + SLOT_PADDING);
			return hidden ? ItemStack.EMPTY : stack;
		}
		return ItemStack.EMPTY;
	}

	private int extX() {
		return this.panelX + PANEL_WIDTH + EXT_GAP;
	}

	private int extY() {
		return this.panelY + EXT_Y_OFFSET;
	}
}
