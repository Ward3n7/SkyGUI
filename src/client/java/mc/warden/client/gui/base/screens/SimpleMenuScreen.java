package mc.warden.client.gui.base.screens;

import mc.warden.client.gui.base.draw.SlotItemHelper;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

public class SimpleMenuScreen extends ServerScreen {
	public SimpleMenuScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, computeUpperRows(menu), UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.contains("achievements")
				|| lowerTitle.equals("dungeoneering")
				|| lowerTitle.equals("collections")
				|| lowerTitle.endsWith(" collections")
				|| lowerTitle.equals("rewards")
				|| lowerTitle.endsWith(" rewards")
				|| lowerTitle.endsWith(" reward")
				|| lowerTitle.contains("crafted minions")
				|| lowerTitle.equals("ways to level up")
				|| lowerTitle.equals("emblems")
				|| lowerTitle.endsWith(" tasks")
				|| lowerTitle.equals("quests & chapters")
				|| lowerTitle.equals("chapters")
				|| lowerTitle.equals("quest log")
				|| lowerTitle.contains("dungeon journals")
				|| lowerTitle.equals("calendar and events")
				|| lowerTitle.equals("your bags")
				|| lowerTitle.equals("heart of the mountain slot")
				|| lowerTitle.equals("heart of the forest slot")
				|| lowerTitle.startsWith("reset heart of the mountain")
				|| lowerTitle.contains("'s pets")
				|| lowerTitle.contains("'s wardrobe")
				|| lowerTitle.contains("'s accessories")
				|| lowerTitle.contains("'s ender chest")
				|| lowerTitle.contains("'s storage")
				|| lowerTitle.contains("'s stats")
				|| lowerTitle.contains("'s skills")
				|| lowerTitle.contains("'s collections")
				|| lowerTitle.contains("'s museum");
	}

	@Override
	protected void syncContainerSlotPositions() {
		syncSubMenuSlotPositions();
	}

	@Override
	protected boolean isHiddenSlot(ItemStack stack) {
		return SlotItemHelper.isFillerPane(stack);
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
		if (handleSubMenuSlotClick(mx, my, button, inputType)) {
			return true;
		}
		return handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, inputType);
	}
}
