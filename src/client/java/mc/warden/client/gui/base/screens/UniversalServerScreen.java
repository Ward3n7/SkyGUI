package mc.warden.client.gui.base.screens;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class UniversalServerScreen extends ChestGridScreen {
	private final Set<Integer> inputSlots = new HashSet<>();

	public UniversalServerScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 0, false);
	}

	protected UniversalServerScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title, boolean useUtilityBar, int... inputSlots) {
		super(menu, playerInventory, title, useUtilityBar ? UTILITY_BAR_EXTRA_HEIGHT : 0, useUtilityBar);
		for (int slot : inputSlots) {
			this.inputSlots.add(slot);
		}
	}

	public static UniversalServerScreen withUtilityBar(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		return new UniversalServerScreen(menu, playerInventory, title, true);
	}

	public static UniversalServerScreen withInputAndUtilityBar(AbstractContainerMenu menu, Inventory playerInventory, Component title, int... inputSlots) {
		return new UniversalServerScreen(menu, playerInventory, title, true, inputSlots);
	}

	@Override
	protected boolean includeEmptySlot(int slot) {
		return this.inputSlots.contains(slot);
	}

	@Override
	protected boolean isInputSlot(int slotIndex) {
		return this.inputSlots.contains(slotIndex);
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
