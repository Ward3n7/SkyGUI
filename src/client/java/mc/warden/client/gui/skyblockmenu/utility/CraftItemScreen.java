package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;

public class CraftItemScreen extends SkyGuiScreen {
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

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();

		for (int i = 0; i < CRAFT_GRID_SLOTS.length; i++) {
			int slot = CRAFT_GRID_SLOTS[i];
			if (slot < total) {
				builder.set(slot, SlotRole.INPUT, GRID_ORIGIN_X + (i % 3) * SLOT_SIZE + SLOT_PADDING, GRID_ORIGIN_Y + (i / 3) * SLOT_SIZE + SLOT_PADDING, false);
			}
		}

		if (RESULT_SLOT < total) {
			builder.set(RESULT_SLOT, SlotRole.BUTTON, RESULT_X, RESULT_Y, false);
		}

		if (BACK_SLOT < total && this.menu.getSlot(BACK_SLOT).getItem().is(Items.ARROW)) {
			builder.set(BACK_SLOT, SlotRole.BUTTON, PANEL_WIDTH - 24 + SLOT_PADDING, 4 + SLOT_PADDING, false);
		}

		for (int i = 0; i < QUICK_CRAFT_SLOTS.length; i++) {
			int slot = QUICK_CRAFT_SLOTS[i];
			if (slot < total) {
				builder.set(slot, SlotRole.BUTTON, PANEL_WIDTH + EXT_GAP + 5 + SLOT_PADDING, EXT_Y_OFFSET + 6 + i * SLOT_SIZE + SLOT_PADDING, false);
			}
		}
	}

	@Override
	protected void drawUpperFrame(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		GuiDrawer.drawPanelBackground(graphics, this.leftPos, this.topPos, PANEL_WIDTH, upperPanelHeight());
		GuiDrawer.drawCraftingTableTop(graphics, this.leftPos, this.topPos);
		graphics.text(this.font, "Crafting", this.leftPos + 28, this.topPos + 6, HEADER_TEXT_COLOR, false);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int total = getContainerSlotCount();

		int rbx = this.leftPos + RECIPE_BTN_X;
		int rby = this.topPos + RECIPE_BTN_Y;
		boolean recipeHovered = isInside(mouseX, mouseY, rbx, rby, RECIPE_BTN_W, RECIPE_BTN_H);
		GuiDrawer.drawRecipeBookButton(graphics, rbx, rby, recipeHovered);

		if (BACK_SLOT < total && this.menu.getSlot(BACK_SLOT).getItem().is(Items.ARROW)) {
			int bx = this.leftPos + PANEL_WIDTH - 24;
			int by = this.topPos + 4;
			GuiDrawer.drawRaisedButton(graphics, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE, isInside(mouseX, mouseY, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE));
		}

		int extX = this.leftPos + PANEL_WIDTH + EXT_GAP;
		int extY = this.topPos + EXT_Y_OFFSET;
		GuiDrawer.drawPanelBackground(graphics, extX, extY, EXT_W, EXT_H);
		for (int i = 0; i < QUICK_CRAFT_SLOTS.length; i++) {
			if (QUICK_CRAFT_SLOTS[i] < total) {
				GuiDrawer.drawRecessedBox(graphics, extX + 5, extY + 6 + i * SLOT_SIZE, SLOT_SIZE, SLOT_SIZE);
			}
		}
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		if (slot.index == RESULT_SLOT && slot.getItem().is(Items.BARRIER)) {
			return;
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		int total = getContainerSlotCount();
		ContainerInput inputType = event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;

		if (BACK_SLOT < total && this.menu.getSlot(BACK_SLOT).getItem().is(Items.ARROW)) {
			int bx = this.leftPos + PANEL_WIDTH - 24;
			int by = this.topPos + 4;
			if (isInside(event.x(), event.y(), bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
				playClickSound();
				return false;
			}
		}

		int extX = this.leftPos + PANEL_WIDTH + EXT_GAP;
		int extY = this.topPos + EXT_Y_OFFSET;
		for (int i = 0; i < QUICK_CRAFT_SLOTS.length; i++) {
			int slot = QUICK_CRAFT_SLOTS[i];
			if (slot >= total) continue;
			if (isInside(event.x(), event.y(), extX + 5, extY + 6 + i * SLOT_SIZE, SLOT_SIZE, SLOT_SIZE)) {
				playClickSound();
				clickSlotSafely(slot, event.button(), inputType);
				return true;
			}
		}
		return false;
	}
}
