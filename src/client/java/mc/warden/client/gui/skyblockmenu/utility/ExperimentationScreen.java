package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.ChestGridScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;


public class ExperimentationScreen extends ChestGridScreen {
	public ExperimentationScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("experimentation table")
				|| lowerTitle.startsWith("ultrasequencer")
				|| lowerTitle.startsWith("chronomatron")
				|| lowerTitle.startsWith("superpairs");
	}

	@Override
	protected boolean isHiddenSlot(ItemStack stack) {
		return isDecorativePane(stack);
	}

	private static boolean isDecorativePane(ItemStack stack) {
		if (stack.isEmpty() || !SlotItemHelper.isGlassPane(stack)) {
			return false;
		}
		if (!stack.getHoverName().getString().trim().isEmpty()) {
			return false;
		}
		String path = SlotItemHelper.itemPath(stack);
		return SlotItemHelper.isFillerPane(stack)
				|| path.equals("purple_stained_glass_pane")
				|| path.equals("magenta_stained_glass_pane");
	}
}
