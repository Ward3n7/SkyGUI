package mc.warden.client.gui.base.screens;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;

public class UniversalServerScreen extends ChestGridScreen {
	public UniversalServerScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 0, false);
	}

	public static boolean isUniversalMenu(AbstractContainerMenu menu) {
		if (!(menu instanceof ChestMenu)) {
			return false;
		}
		int containerSlots = menu.slots.size() - PLAYER_INV_SLOTS;
		if (containerSlots < 27 || containerSlots % GRID_COLS != 0) {
			return false;
		}
		ItemStack topLeft = menu.getSlot(0).getItem();
		ItemStack topRight = menu.getSlot(GRID_COLS - 1).getItem();
		if (SlotItemHelper.isFillerPane(topLeft) && SlotItemHelper.isFillerPane(topRight)) {
			return true;
		}
		ItemStack bottomCenter = menu.getSlot(containerSlots - 5).getItem();
		if (bottomCenter.is(Items.HOPPER)) {
			return true;
		}
		return bottomCenter.is(Items.BARRIER)
				&& bottomCenter.getHoverName().getString().toLowerCase(Locale.ROOT).contains("close");
	}

	@Override
	protected boolean isHiddenSlot(ItemStack stack) {
		return SlotItemHelper.isFillerPane(stack);
	}
}
