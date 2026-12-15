package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.ServerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

public class MinionSubScreen extends ServerScreen {
	private static final int UPPER_SLOT_COUNT = 45;

	public MinionSubScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		this(menu, playerInventory, title, 5);
	}

	protected MinionSubScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title, int gridRows) {
		super(menu, playerInventory, title, gridRows, UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.contains("ideal layout");
	}

	@Override
	protected boolean isHiddenSlot(ItemStack stack) {
		return isDarkFillerPane(stack);
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {return renderSubGridAndUtility(graphics, mouseX, mouseY);}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {return handleSubGridAndUtilityClick(mx, my, button, shiftDown);}

	protected static boolean isDarkFillerPane(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		String path = SlotItemHelper.itemPath(stack);
		return path.equals("gray_stained_glass_pane") || path.equals("black_stained_glass_pane");
	}

	protected final ItemStack renderSubGridAndUtility(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int upperEnd = Math.min(UPPER_SLOT_COUNT, getContainerSlotCount());

		for (int slot = 0; slot < upperEnd; slot++) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty() || isDarkFillerPane(stack)) {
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

	protected final boolean handleSubGridAndUtilityClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int upperEnd = Math.min(UPPER_SLOT_COUNT, getContainerSlotCount());

		for (int slot = 0; slot < upperEnd; slot++) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty() || isDarkFillerPane(stack)) {
				continue;
			}
			if (isServerSlotHit(slot, mx, my)) {
				clickServerButton(slot, button, inputType);
				return true;
			}
		}

		return handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, inputType);
	}
}
