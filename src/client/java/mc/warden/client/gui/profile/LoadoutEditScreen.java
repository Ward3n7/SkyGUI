package mc.warden.client.gui.profile;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

public class LoadoutEditScreen extends SkyGuiScreen {
	private static final Set<Integer> EDITABLE_SLOTS = Set.of(
			10, 19, 28, 37,
			11, 20, 29, 38,
			21,
			23, 24, 25,
			32, 33
	);

	public LoadoutEditScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int upperEnd = Math.max(0, total - GRID_COLS);

		for (int i = 0; i < upperEnd; i++) {
			ItemStack stack = this.menu.getSlot(i).getItem();
			boolean explicitEditable = EDITABLE_SLOTS.contains(i);
			boolean realExtraItem = !stack.isEmpty() && !SlotItemHelper.isGlassPane(stack);
			if (explicitEditable || realExtraItem) {
				builder.placeGrid(i, SlotRole.BUTTON, i % GRID_COLS, i / GRID_COLS, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
			}
		}

		placeBottomUtilityBar(builder);
	}
}
