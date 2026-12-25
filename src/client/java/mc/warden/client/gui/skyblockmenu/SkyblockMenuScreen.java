package mc.warden.client.gui.skyblockmenu;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class SkyblockMenuScreen extends SkyGuiScreen {
	public SkyblockMenuScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 4, UTILITY_BAR_EXTRA_HEIGHT);
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int upperEnd = Math.max(0, total - GRID_COLS);
		List<List<Integer>> rows = collectActiveRows(upperEnd);
		int totalRows = Math.min(this.gridRows, rows.size());
		int startRelY = CONTENT_Y_OFFSET + Math.max(0, (this.contentHeight - totalRows * SLOT_SIZE) / 2);

		for (int r = 0; r < totalRows; r++) {
			int relY = startRelY + r * SLOT_SIZE + SLOT_PADDING;
			for (int slot : rows.get(r)) {
				int relX = CONTENT_X_OFFSET + (slot % GRID_COLS) * SLOT_SIZE + SLOT_PADDING;
				builder.set(slot, SlotRole.BUTTON, relX, relY, false);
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

	private List<List<Integer>> collectActiveRows(int upperEnd) {
		List<List<Integer>> rows = new ArrayList<>();
		int upperRows = upperEnd / GRID_COLS;
		for (int r = 0; r < upperRows; r++) {
			List<Integer> row = new ArrayList<>();
			for (int c = 0; c < GRID_COLS; c++) {
				int idx = r * GRID_COLS + c;
				if (idx < upperEnd && isVisibleButton(idx)) {
					row.add(idx);
				}
			}
			if (!row.isEmpty()) {
				rows.add(row);
			}
		}
		return rows;
	}

	private boolean isVisibleButton(int slot) {
		ItemStack stack = this.menu.getSlot(slot).getItem();
		return !stack.isEmpty() && !SlotItemHelper.isFillerPane(stack) && !stack.is(Items.BARRIER);
	}
}
