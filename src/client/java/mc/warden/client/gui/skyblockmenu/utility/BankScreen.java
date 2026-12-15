package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.screens.ServerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

public class BankScreen extends ServerScreen {
	public BankScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, computeUpperRows(menu), UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("bank")
				|| lowerTitle.contains("bank account")
				|| lowerTitle.startsWith("bank ");
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int upperEnd = Math.max(0, getContainerSlotCount() - UTILITY_ROW_SLOTS);
		for (int slot = 0; slot < upperEnd; slot++) {
			if (!isValidUtilitySlot(slot)) continue;
			int r = slot / GRID_COLS;
			int c = slot % GRID_COLS;
			if (r >= this.gridRows) break;
			ItemStack h = renderServerButton(graphics, slot, gridSlotX(c + 1), gridSlotY(r + 1), mouseX, mouseY);
			if (!h.isEmpty()) {
				hovered = h;
			}
		}

		ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int upperEnd = Math.max(0, getContainerSlotCount() - UTILITY_ROW_SLOTS);
		for (int slot = 0; slot < upperEnd; slot++) {
			if (!isValidUtilitySlot(slot)) continue;
			int r = slot / GRID_COLS;
			int c = slot % GRID_COLS;
			if (r >= this.gridRows) break;
			int bx = gridSlotX(c + 1);
			int by = gridSlotY(r + 1);
			if (isInside(mx, my, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
				playClickSound();
				clickServerButton(slot, button, inputType);
				return true;
			}
		}
		return handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, inputType);
	}
}
