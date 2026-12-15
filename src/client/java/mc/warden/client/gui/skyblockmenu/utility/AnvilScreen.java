package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.screens.ServerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AnvilScreen extends ServerScreen {
	private static final int LEFT_INPUT_SLOT = 29;
	private static final int RIGHT_INPUT_SLOT = 33;
	private static final int RESULT_SLOT = 13;
	private static final int COMBINE_SLOT = 22;

	private static final int LEFT_X = 26;
	private static final int RIGHT_X = 75;
	private static final int RESULT_X = 133;
	private static final int SLOT_Y = 46;

	private static final int ARROW_BTN_X = 103;
	private static final int ARROW_BTN_Y = 45;

	public AnvilScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 3, 0);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("anvil");
	}

	@Override
	protected boolean isHiddenSlot(ItemStack stack) {
		return false;
	}

	@Override
	protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
		GuiDrawer.drawAnvilTop(graphics, this.panelX, this.panelY);
		graphics.text(this.font, "Anvil", this.panelX + 60, this.panelY + 6, HEADER_TEXT_COLOR, false);
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();

		if (LEFT_INPUT_SLOT < total) {
			ItemStack h = renderAnvilSlot(graphics, LEFT_INPUT_SLOT, this.panelX + LEFT_X, this.panelY + SLOT_Y, mouseX, mouseY, false);
			if (!h.isEmpty()) hovered = h;
		}
		if (RIGHT_INPUT_SLOT < total) {
			ItemStack h = renderAnvilSlot(graphics, RIGHT_INPUT_SLOT, this.panelX + RIGHT_X, this.panelY + SLOT_Y, mouseX, mouseY, false);
			if (!h.isEmpty()) hovered = h;
		}
		if (COMBINE_SLOT < total) {
			ItemStack h = renderServerButton(graphics, COMBINE_SLOT, this.panelX + ARROW_BTN_X, this.panelY + ARROW_BTN_Y, mouseX, mouseY);
			if (!h.isEmpty()) hovered = h;
		}
		if (RESULT_SLOT < total) {
			ItemStack h = renderAnvilSlot(graphics, RESULT_SLOT, this.panelX + RESULT_X, this.panelY + SLOT_Y, mouseX, mouseY, true);
			if (!h.isEmpty()) hovered = h;
		}

		return hovered;
	}

	private ItemStack renderAnvilSlot(
			GuiGraphicsExtractor graphics,
			int slotIndex,
			int sx,
			int sy,
			int mouseX,
			int mouseY,
			boolean hideBarrier
	) {
		int itemX = sx + SLOT_PADDING;
		int itemY = sy + SLOT_PADDING;
		boolean isHovered = isInside(mouseX, mouseY, itemX, itemY, SLOT_INNER_SIZE, SLOT_INNER_SIZE);

		if (isHovered) {
			GuiDrawer.drawSlotHighlightBack(graphics, itemX, itemY);
		}
		ItemStack stack = this.menu.getSlot(slotIndex).getItem();
		boolean showItem = !stack.isEmpty() && !isGlassPane(stack) && !(hideBarrier && stack.is(Items.BARRIER));
		if (showItem) {
			renderContainerSlotItem(graphics, this.menu.getSlot(slotIndex), itemX, itemY, mouseX, mouseY);
		}
		if (isHovered) {
			GuiDrawer.drawSlotHighlightFront(graphics, itemX, itemY);
			return showItem ? stack : (hideBarrier && stack.is(Items.BARRIER) ? stack : ItemStack.EMPTY);
		}
		return ItemStack.EMPTY;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int total = getContainerSlotCount();

		if (LEFT_INPUT_SLOT < total && isInside(mx, my, this.panelX + LEFT_X + SLOT_PADDING, this.panelY + SLOT_Y + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
			clickServerButton(LEFT_INPUT_SLOT, button, inputType);
			return true;
		}
		if (RIGHT_INPUT_SLOT < total && isInside(mx, my, this.panelX + RIGHT_X + SLOT_PADDING, this.panelY + SLOT_Y + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
			clickServerButton(RIGHT_INPUT_SLOT, button, inputType);
			return true;
		}
		if (COMBINE_SLOT < total && isInside(mx, my, this.panelX + ARROW_BTN_X, this.panelY + ARROW_BTN_Y, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
			playClickSound();
			clickServerButton(COMBINE_SLOT, button, inputType);
			return true;
		}
		if (RESULT_SLOT < total && isInside(mx, my, this.panelX + RESULT_X + SLOT_PADDING, this.panelY + SLOT_Y + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
			clickServerButton(RESULT_SLOT, button, inputType);
			return true;
		}

		return false;
	}
}
