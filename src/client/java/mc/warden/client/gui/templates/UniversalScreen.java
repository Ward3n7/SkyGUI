package mc.warden.client.gui.templates;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import mc.warden.client.gui.skyblockmenu.utility.RecipeViewScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashSet;
import java.util.Set;

public class UniversalScreen extends SkyGuiScreen {
	private final Set<Integer> knownInputSlots = new HashSet<>();

	public UniversalScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, computeRows(menu), 0);
	}

	public static int computeRows(AbstractContainerMenu menu) {
		int containerSlots = Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS);
		return Math.clamp((containerSlots + GRID_COLS - 1) / GRID_COLS, 1, 6);
	}

	public static boolean isUniversalMenu(AbstractContainerMenu menu) {
		if (!(menu instanceof ChestMenu) || RecipeViewScreen.isRecipeMenu(menu)) {
			return false;
		}
		int containerSlots = menu.slots.size() - PLAYER_INV_SLOTS;
		if (containerSlots < 27 || containerSlots % GRID_COLS != 0) {
			return false;
		}
		ItemStack topLeft = menu.getSlot(0).getItem();
		ItemStack topRight = menu.getSlot(GRID_COLS - 1).getItem();
		if (isGuiFillerGlass(topLeft) && isGuiFillerGlass(topRight)) {
			return true;
		}
		ItemStack bottomCenter = menu.getSlot(containerSlots - 5).getItem();
		return bottomCenter.is(Items.BARRIER) || bottomCenter.is(Items.HOPPER);
	}

	public static boolean isGuiFillerGlass(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		return isGuiFillerGlassNameAndPath(
				SlotItemHelper.itemPath(stack),
				stack.getHoverName().getString()
		);
	}

	public static boolean isGuiFillerGlassNameAndPath(String itemPath, String displayName) {
		if (itemPath == null || (!itemPath.endsWith("stained_glass_pane") && !itemPath.equals("glass_pane"))) {
			return false;
		}
		return displayName == null || displayName.trim().isEmpty();
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		boolean populated = hasPopulatedSlot(total);

		for (int i = 0; i < total; i++) {
			int row = i / GRID_COLS;
			if (row >= this.gridRows) {
				break;
			}
			ItemStack stack = this.menu.getSlot(i).getItem();
			if (isGuiFillerGlass(stack)) {
				continue;
			}
			if (populated && stack.isEmpty()) {
				this.knownInputSlots.add(i);
			}
			if (this.knownInputSlots.contains(i) || stack.isEmpty()) {
				builder.placeGrid(i, SlotRole.INPUT, i % GRID_COLS, row, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
			} else {
				builder.placeGrid(i, SlotRole.BUTTON, i % GRID_COLS, row, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
			}
		}
	}

	private boolean hasPopulatedSlot(int total) {
		for (int i = 0; i < total; i++) {
			if (!this.menu.getSlot(i).getItem().isEmpty()) {
				return true;
			}
		}
		return false;
	}
}
