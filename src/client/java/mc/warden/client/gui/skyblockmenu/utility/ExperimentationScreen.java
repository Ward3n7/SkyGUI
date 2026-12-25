package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import mc.warden.client.gui.templates.SimpleGridScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class ExperimentationScreen extends SkyGuiScreen {
	public ExperimentationScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, SimpleGridScreen.computeRows(menu, true), UTILITY_BAR_EXTRA_HEIGHT);
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int upperEnd = Math.max(0, total - GRID_COLS);

		for (int i = 0; i < upperEnd; i++) {
			ItemStack stack = this.menu.getSlot(i).getItem();
			if (stack.isEmpty() || isDecorativePane(stack)) {
				continue;
			}
			builder.placeGrid(i, SlotRole.BUTTON, i % GRID_COLS, i / GRID_COLS, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
		}

		placeBottomUtilityBar(builder);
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
