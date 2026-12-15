package mc.warden.client.gui.shop;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.SimpleMenuScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class NpcShopScreen extends SimpleMenuScreen {
	private final Set<Integer> inputSlots = new HashSet<>();

	public NpcShopScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
	}

	@Override
	protected boolean includeEmptySlot(int slot) {
		this.inputSlots.add(slot);
		return true;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int slot = getSubMenuSlotAt(mx, my);
		if (slot >= 0) {
			if (this.inputSlots.contains(slot) || !getCarriedStack().isEmpty()) {
				clickContainerSlot(slot, button, inputType);
			} else {
				clickServerButton(slot, button, inputType);
			}
			return true;
		}
		return handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, inputType);
	}

	public static boolean isNpcShopMenu(AbstractContainerMenu menu) {
		if (menu == null) {
			return false;
		}
		int containerSlots = menu.slots.size() - PLAYER_INV_SLOTS;
		if (containerSlots < 27 || containerSlots % GRID_COLS != 0) {
			return false;
		}
		int bottomCenterSlot = containerSlots - 5;
		ItemStack bottomCenter = menu.getSlot(bottomCenterSlot).getItem();
		if (bottomCenter.isEmpty()) {
			return false;
		}
		if (bottomCenter.is(Items.HOPPER)) {
			return true;
		}
		if (bottomCenter.is(Items.BARRIER)
				&& bottomCenter.getHoverName().getString().toLowerCase(Locale.ROOT).contains("close")) {
			ItemStack topLeft = menu.getSlot(0).getItem();
			ItemStack topRight = menu.getSlot(GRID_COLS - 1).getItem();
			return SlotItemHelper.isFillerPane(topLeft) && SlotItemHelper.isFillerPane(topRight);
		}
		return false;
	}
}
