package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.ServerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;


public class RecipeViewScreen extends ServerScreen {
	private static final int[] CRAFT_GRID_SLOTS = {
			10, 11, 12,
			19, 20, 21,
			28, 29, 30
	};
	private static final int CRAFTING_TABLE_SLOT = 23;
	private static final int RESULT_SLOT = 25;
	private static final int SUPERCRAFT_SLOT = 32;

	private static final int GRID_ORIGIN_X = 30;
	private static final int GRID_ORIGIN_Y = 17;
	private static final int RESULT_X = 124;
	private static final int RESULT_Y = 35;

	public RecipeViewScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 3, UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean isRecipeMenu(AbstractContainerMenu menu) {
		if (menu == null) {
			return false;
		}
		int containerSlots = menu.slots.size() - PLAYER_INV_SLOTS;
		if (containerSlots != 54) {
			return false;
		}
		ItemStack topLeft = menu.getSlot(0).getItem();
		ItemStack topRight = menu.getSlot(GRID_COLS - 1).getItem();
		ItemStack table = menu.getSlot(CRAFTING_TABLE_SLOT).getItem();
		ItemStack result = menu.getSlot(RESULT_SLOT).getItem();
		ItemStack close = menu.getSlot(49).getItem();
		ItemStack back = menu.getSlot(48).getItem();

		return SlotItemHelper.isFillerPane(topLeft)
				&& SlotItemHelper.isFillerPane(topRight)
				&& table.is(Items.CRAFTING_TABLE)
				&& !result.isEmpty()
				&& !isGlassPane(result)
				&& (close.is(Items.BARRIER) || back.is(Items.ARROW));
	}

	@Override
	protected boolean isHiddenSlot(ItemStack stack) {
		return SlotItemHelper.isFillerPane(stack);
	}

	@Override
	protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
		GuiDrawer.drawCraftingTableTop(graphics, this.panelX, this.panelY);
		String titleText = this.font.plainSubstrByWidth(this.title.getString(), PANEL_WIDTH - 36);
		graphics.text(this.font, titleText, this.panelX + 28, this.panelY + 6, HEADER_TEXT_COLOR, false);
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();

		for (int i = 0; i < CRAFT_GRID_SLOTS.length; i++) {
			int slot = CRAFT_GRID_SLOTS[i];
			if (slot >= total) continue;
			int sx = this.panelX + GRID_ORIGIN_X + (i % 3) * SLOT_SIZE;
			int sy = this.panelY + GRID_ORIGIN_Y + (i / 3) * SLOT_SIZE;
			ItemStack h = renderRecipeSlot(graphics, slot, sx, sy, mouseX, mouseY);
			if (!h.isEmpty()) hovered = h;
		}

		if (RESULT_SLOT < total) {
			ItemStack h = renderRecipeSlot(
					graphics, RESULT_SLOT,
					this.panelX + RESULT_X, this.panelY + RESULT_Y,
					mouseX, mouseY
			);
			if (!h.isEmpty()) hovered = h;
		}

		ItemStack barHovered = renderUtilityBar(graphics, getRecipeUtilitySlots(), mouseX, mouseY);
		if (!barHovered.isEmpty()) hovered = barHovered;

		return hovered;
	}

	private ItemStack renderRecipeSlot(GuiGraphicsExtractor graphics, int slot, int sx, int sy, int mouseX, int mouseY) {
		boolean isHovered = isInside(mouseX, mouseY, sx, sy, SLOT_INNER_SIZE, SLOT_INNER_SIZE);
		if (isHovered) {
			GuiDrawer.drawSlotHighlightBack(graphics, sx, sy);
		}
		ItemStack stack = this.menu.getSlot(slot).getItem();
		boolean show = !stack.isEmpty() && !isGlassPane(stack);
		if (show) {
			renderContainerSlotItem(graphics, this.menu.getSlot(slot), sx, sy, mouseX, mouseY);
		}
		if (isHovered) {
			GuiDrawer.drawSlotHighlightFront(graphics, sx, sy);
			return show ? stack : ItemStack.EMPTY;
		}
		return ItemStack.EMPTY;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		if (handleUtilityBarClick(getRecipeUtilitySlots(), mx, my, button, inputType)) {
			return true;
		}

		int total = getContainerSlotCount();
		for (int i = 0; i < CRAFT_GRID_SLOTS.length; i++) {
			int slot = CRAFT_GRID_SLOTS[i];
			if (slot >= total) continue;
			int sx = this.panelX + GRID_ORIGIN_X + (i % 3) * SLOT_SIZE;
			int sy = this.panelY + GRID_ORIGIN_Y + (i / 3) * SLOT_SIZE;
			if (isInside(mx, my, sx, sy, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
				clickServerButton(slot, button, inputType);
				return true;
			}
		}

		if (RESULT_SLOT < total && isInside(mx, my, this.panelX + RESULT_X, this.panelY + RESULT_Y, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
			clickServerButton(RESULT_SLOT, button, inputType);
			return true;
		}

		return false;
	}

	private List<Integer> getRecipeUtilitySlots() {return collectValidSlots(45, 48, CRAFTING_TABLE_SLOT, SUPERCRAFT_SLOT, 50, 53);}
}
