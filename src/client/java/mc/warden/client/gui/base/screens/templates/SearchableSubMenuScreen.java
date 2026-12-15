package mc.warden.client.gui.base.screens.templates;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

public abstract class SearchableSubMenuScreen extends SearchableScreen {
	protected SearchableSubMenuScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title,
			List<String> recentSearches
	) {
		super(menu, playerInventory, title, computeUpperRows(menu), UTILITY_BAR_EXTRA_HEIGHT);
		attachSignSearch(recentSearches, this::collectUpperSlots, UnaryOperator.identity());
	}

	private List<Integer> collectUpperSlots() {
		int upperEnd = Math.max(0, getContainerSlotCount() - UTILITY_ROW_SLOTS);
		List<Integer> slots = new ArrayList<>(upperEnd);
		for (int i = 0; i < upperEnd; i++) {
			slots.add(i);
		}
		return slots;
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = renderSubMenuSlots(graphics, mouseX, mouseY);
		ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		if (tryToggleSubMenuSearchPopup(mx, my) || handleSubMenuSlotClick(mx, my, button, inputType)) {
			return true;
		}
		List<Integer> utilSlots = getSubMenuUtilitySlots();
		return tryToggleSearchPopup(utilSlots, mx, my) || handleUtilityBarClick(utilSlots, mx, my, button, inputType);
	}
}
