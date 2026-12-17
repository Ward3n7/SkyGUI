package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.screens.templates.SearchableScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;


public class StorageBagScreen extends SearchableScreen {
	private static final List<String> RECENT_SEARCHES = new ArrayList<>();
	private final boolean accessoryBag;

	public StorageBagScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, computeUpperRows(menu), UTILITY_BAR_EXTRA_HEIGHT);
		this.accessoryBag = title.getString().toLowerCase(Locale.ROOT).contains("accessory bag");
		if (this.accessoryBag) {
			attachSignSearch(
					RECENT_SEARCHES,
					() -> collectRegionSlots(1, 1, Math.max(1, this.gridRows - 1), 7),
					UnaryOperator.identity()
			);
		}
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("sack of sacks")
				|| lowerTitle.equals("quiver")
				|| lowerTitle.equals("potion bag")
				|| lowerTitle.contains("accessory bag");
	}

	@Override
	protected boolean isHiddenSlot(ItemStack stack) {
		return false;
	}

	@Override
	protected void syncContainerSlotPositions() {
		syncGridSlotPositions();
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();
		int upperEnd = Math.max(0, total - UTILITY_ROW_SLOTS);

		if (this.accessoryBag) {
			for (int c = 0; c < Math.min(GRID_COLS, upperEnd); c++) {
				if (isValidUtilitySlot(c)) {
					ItemStack h = renderServerButton(graphics, c, gridSlotX(c + 1), gridSlotY(1), mouseX, mouseY);
					if (!h.isEmpty()) hovered = h;
				}
			}
			for (int r = 1; r < this.gridRows; r++) {
				for (int c = 1; c < GRID_COLS - 1; c++) {
					int slot = r * GRID_COLS + c;
					if (slot >= upperEnd) continue;
					ItemStack h = renderServerSlot(graphics, slot, gridSlotX(c + 1), gridSlotY(r + 1), mouseX, mouseY);
					if (!h.isEmpty()) hovered = h;
				}
			}
		} else {
			for (int slot = 0; slot < upperEnd; slot++) {
				int r = slot / GRID_COLS;
				int c = slot % GRID_COLS;
				if (r >= this.gridRows) break;
				ItemStack h = renderServerSlot(graphics, slot, gridSlotX(c + 1), gridSlotY(r + 1), mouseX, mouseY);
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
		int upperEnd = Math.max(0, total - UTILITY_ROW_SLOTS);

		if (this.accessoryBag) {
			for (int c = 0; c < Math.min(GRID_COLS, upperEnd); c++) {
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
			for (int r = 1; r < this.gridRows; r++) {
				for (int c = 1; c < GRID_COLS - 1; c++) {
					int slot = r * GRID_COLS + c;
					if (slot >= upperEnd) continue;
					int sx = gridSlotX(c + 1);
					int sy = gridSlotY(r + 1);
					if (isInside(mx, my, sx + SLOT_PADDING, sy + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
						clickContainerSlot(slot, button, inputType);
						return true;
					}
				}
			}
		} else {
			for (int slot = 0; slot < upperEnd; slot++) {
				int r = slot / GRID_COLS;
				int c = slot % GRID_COLS;
				if (r >= this.gridRows) break;
				int sx = gridSlotX(c + 1);
				int sy = gridSlotY(r + 1);
				if (isInside(mx, my, sx + SLOT_PADDING, sy + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
					clickContainerSlot(slot, button, inputType);
					return true;
				}
			}
		}

		List<Integer> utilSlots = getSubMenuUtilitySlots();
		return (this.accessoryBag && tryToggleSearchPopup(utilSlots, mx, my))
				|| handleUtilityBarClick(utilSlots, mx, my, button, inputType);
	}
}
