package mc.warden.client.gui.skyblockmenu.progression;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.templates.SearchableScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PetsScreen extends SearchableScreen {
	private static final int PET_ROWS = 4;
	private static final int PET_COLS = 7;
	private static final int PET_START_ROW = 1;
	private static final int PET_START_COL = 1;
	private static final int TOP_ROW_SLOTS = 9;
	private static final List<String> RECENT_SEARCHES = new ArrayList<>();

	public PetsScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 1 + PET_ROWS, UTILITY_BAR_EXTRA_HEIGHT);
		attachSignSearch(
				RECENT_SEARCHES,
				() -> collectRegionSlots(PET_START_ROW, PET_START_COL, PET_ROWS, PET_COLS),
				SlotItemHelper::stripLevelPrefix
		);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return !lowerTitle.equals("offer pets")
				&& (lowerTitle.equals("pets")
				|| lowerTitle.endsWith(" pets")
				|| lowerTitle.startsWith("pets "));
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();

		for (int c = 0; c < Math.min(TOP_ROW_SLOTS, total); c++) {
			if (isValidUtilitySlot(c)) {
				ItemStack h = renderServerButton(graphics, c, gridSlotX(c + 1), gridSlotY(1), mouseX, mouseY);
				if (!h.isEmpty()) hovered = h;
			}
		}

		for (int r = 0; r < PET_ROWS; r++) {
			for (int c = 0; c < PET_COLS; c++) {
				int serverSlot = (PET_START_ROW + r) * GRID_COLS + (PET_START_COL + c);
				if (serverSlot >= total) continue;
				ItemStack h = renderServerSlot(
						graphics,
						serverSlot,
						gridSlotX(PET_START_COL + c + 1),
						gridSlotY(PET_START_ROW + r + 1),
						mouseX,
						mouseY
				);
				if (!h.isEmpty()) hovered = h;
			}
		}

		ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int total = getContainerSlotCount();

		for (int c = 0; c < Math.min(TOP_ROW_SLOTS, total); c++) {
			if (isValidUtilitySlot(c)) {
				int bx = gridSlotX(c + 1);
				int by = gridSlotY(1);
				if (isInside(mx, my, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
					playClickSound();
					clickServerButton(c, button, inputType);
					return true;
				}
			}
		}

		for (int r = 0; r < PET_ROWS; r++) {
			for (int c = 0; c < PET_COLS; c++) {
				int serverSlot = (PET_START_ROW + r) * GRID_COLS + (PET_START_COL + c);
				if (serverSlot >= total) continue;
				int sx = gridSlotX(PET_START_COL + c + 1);
				int sy = gridSlotY(PET_START_ROW + r + 1);
				if (isInside(mx, my, sx + SLOT_PADDING, sy + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
					clickServerButton(serverSlot, button, inputType);
					return true;
				}
			}
		}

		List<Integer> utilSlots = getSubMenuUtilitySlots();
		return tryToggleSearchPopup(utilSlots, mx, my) || handleUtilityBarClick(utilSlots, mx, my, button, inputType);
	}
}
