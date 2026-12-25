package mc.warden.client.gui.economy;

import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import mc.warden.client.gui.templates.SimpleGridScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class BankScreen extends SkyGuiScreen {
	public BankScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, SimpleGridScreen.computeRows(menu, true), UTILITY_BAR_EXTRA_HEIGHT);
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int upperEnd = Math.max(0, total - GRID_COLS);

		for (int slot = 0; slot < upperEnd; slot++) {
			int row = slot / GRID_COLS;
			if (row >= this.gridRows) break;
			if (isValidActionSlot(slot)) {
				builder.set(
						slot,
						SlotRole.BUTTON,
						CONTENT_X_OFFSET + (slot % GRID_COLS) * SLOT_SIZE + SLOT_PADDING,
						CONTENT_Y_OFFSET + row * SLOT_SIZE + SLOT_PADDING,
						false
				);
			}
		}

		placeBottomUtilityBar(builder);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int upperEnd = Math.max(0, getContainerSlotCount() - GRID_COLS);
		drawRaisedButtonForRange(graphics, mouseX, mouseY, 0, upperEnd);
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		int upperEnd = Math.max(0, getContainerSlotCount() - GRID_COLS);
		playClickIfSlotRangeHit(event.x(), event.y(), 0, upperEnd);
		return false;
	}
}
