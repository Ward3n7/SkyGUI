package mc.warden.client.gui.skyblockmenu.profile;

import mc.warden.client.gui.base.screens.UniversalServerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class LoadoutEditScreen extends UniversalServerScreen {
	public LoadoutEditScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, true, 10, 19, 28, 37, 11, 20, 29, 38, 21, 23, 24, 25, 32, 33);
	}

	@Override
	protected boolean isInputSlot(int slotIndex) {
		return false;
	}
}
