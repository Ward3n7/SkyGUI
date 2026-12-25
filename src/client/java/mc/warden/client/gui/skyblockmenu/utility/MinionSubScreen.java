package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class MinionSubScreen extends SkyGuiScreen {
	protected static final int UPPER_SLOT_COUNT = 45;

	public MinionSubScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		this(menu, playerInventory, title, 5);
	}

	protected MinionSubScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title, int gridRows) {
		super(menu, playerInventory, title, gridRows, UTILITY_BAR_EXTRA_HEIGHT);
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		layoutSubGridAndUtility(builder);
	}

	protected final void layoutSubGridAndUtility(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int upperEnd = Math.min(UPPER_SLOT_COUNT, total);
		for (int slot = 0; slot < upperEnd; slot++) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty() || isDarkFillerPane(stack)) {
				continue;
			}
			builder.placeGrid(slot, SlotRole.BUTTON, slot % GRID_COLS, slot / GRID_COLS, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
		}
		placeBottomUtilityBar(builder);
	}

	protected static boolean isDarkFillerPane(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		String path = SlotItemHelper.itemPath(stack);
		return path.equals("gray_stained_glass_pane") || path.equals("black_stained_glass_pane");
	}
}
