package mc.warden.client.gui.mining;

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
import java.util.function.UnaryOperator;

public class ForgeSubScreen extends SearchableScreen {
	private static final int UPPER_SLOT_LIMIT = 45;
	private static final List<String> RECENT_SEARCHES = new ArrayList<>();

	public ForgeSubScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, computeUpperRows(menu), UTILITY_BAR_EXTRA_HEIGHT);
		attachSignSearch(RECENT_SEARCHES, this::collectUpperSlots, UnaryOperator.identity());
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("select process");
	}

	private List<Integer> collectUpperSlots() {
		int upperEnd = Math.min(UPPER_SLOT_LIMIT, getContainerSlotCount());
		List<Integer> slots = new ArrayList<>(upperEnd);
		for (int i = 0; i < upperEnd; i++) {
			slots.add(i);
		}
		return slots;
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int upperEnd = Math.min(UPPER_SLOT_LIMIT, getContainerSlotCount());

		for (int slot = 0; slot < upperEnd; slot++) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty() || SlotItemHelper.isFillerPane(stack)) {
				continue;
			}
			ItemStack h = renderServerSlot(graphics, slot, serverSlotX(slot), serverSlotY(slot), mouseX, mouseY);
			if (!h.isEmpty()) {
				hovered = h;
			}
		}

		ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int upperEnd = Math.min(UPPER_SLOT_LIMIT, getContainerSlotCount());

		for (int slot = 0; slot < upperEnd; slot++) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty() || SlotItemHelper.isFillerPane(stack)) {
				continue;
			}
			if (isServerSlotHit(slot, mx, my)) {
				if (this.searchPopup != null && isSearchSignSlot(slot)) {
					playClickSound();
					this.searchPopup.toggle(this);
					return true;
				}
				clickServerButton(slot, button, inputType);
				return true;
			}
		}

		List<Integer> utilSlots = getSubMenuUtilitySlots();
		return tryToggleSearchPopup(utilSlots, mx, my) || handleUtilityBarClick(utilSlots, mx, my, button, inputType);
	}
}
