package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.screens.ServerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class AnvilScreen extends ServerScreen {
	private static final int LEFT_INPUT_SLOT = 29;
	private static final int RIGHT_INPUT_SLOT = 33;
	private static final int RESULT_SLOT = 13;
	private static final int COMBINE_SLOT = 22;
	private static final int[] LEFT_DRILL_SLOTS = { 9, 18, 27 };

	private static final int LEFT_X = 26;
	private static final int RIGHT_X = 75;
	private static final int RESULT_X = 133;
	private static final int SLOT_Y = 46;

	private static final int ARROW_BTN_X = 103;
	private static final int ARROW_BTN_Y = 45;

	private static final int EXT_GAP = 2;
	private static final int EXT_W = 28;
	private static final int EXT_H = 66;
	private static final int EXT_Y_OFFSET = 10;

	public AnvilScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 3, isDrillAnvil(title) ? UTILITY_BAR_EXTRA_HEIGHT : 0);
	}

	private static boolean isDrillAnvil(Component title) {
		return title.getString().toLowerCase(java.util.Locale.ROOT).equals("drill anvil");
	}

	private boolean isDrillAnvil() {
		return isDrillAnvil(this.title);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("anvil") || lowerTitle.equals("drill anvil");
	}

	@Override
	protected void syncContainerSlotPositions() {
		int total = getContainerSlotCount();
		syncSlotPos(LEFT_INPUT_SLOT, total, this.panelX + LEFT_X + SLOT_PADDING, this.panelY + SLOT_Y + SLOT_PADDING);
		syncSlotPos(RIGHT_INPUT_SLOT, total, this.panelX + RIGHT_X + SLOT_PADDING, this.panelY + SLOT_Y + SLOT_PADDING);
		syncSlotPos(COMBINE_SLOT, total, this.panelX + ARROW_BTN_X + SLOT_PADDING, this.panelY + ARROW_BTN_Y + SLOT_PADDING);
		syncSlotPos(RESULT_SLOT, total, this.panelX + RESULT_X + SLOT_PADDING, this.panelY + SLOT_Y + SLOT_PADDING);

		if (isDrillAnvil()) {
			int ex = extX();
			int ey = extY();
			for (int i = 0; i < LEFT_DRILL_SLOTS.length; i++) {
				int slot = LEFT_DRILL_SLOTS[i];
				if (slot < total && !isGlassPane(this.menu.getSlot(slot).getItem())) {
					syncSlotPos(slot, total, ex + 5 + SLOT_PADDING, ey + 6 + i * SLOT_SIZE + SLOT_PADDING);
				}
			}
			syncUtilityBarSlotPositions(getSubMenuUtilitySlots());
		}
	}

	private void syncSlotPos(int slotIndex, int total, int screenX, int screenY) {
		if (slotIndex >= 0 && slotIndex < total) {
			Slot slot = this.menu.getSlot(slotIndex);
			slot.x = screenX - this.leftPos;
			slot.y = screenY - this.topPos;
		}
	}

	@Override
	protected boolean isHiddenSlot(ItemStack stack) {
		return false;
	}

	@Override
	protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
		GuiDrawer.drawAnvilTop(graphics, this.panelX, this.panelY);
		graphics.text(this.font, this.title.getString(), this.panelX + 60, this.panelY + 6, HEADER_TEXT_COLOR, false);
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

		if (isDrillAnvil()) {
			int ex = extX();
			int ey = extY();
			GuiDrawer.drawPanelBackground(graphics, ex, ey, EXT_W, EXT_H);
			for (int i = 0; i < LEFT_DRILL_SLOTS.length; i++) {
				int slot = LEFT_DRILL_SLOTS[i];
				if (slot >= total) continue;
				ItemStack h = renderServerSlot(graphics, slot, ex + 5, ey + 6 + i * SLOT_SIZE, mouseX, mouseY);
				if (!h.isEmpty()) hovered = h;
			}

			ItemStack barHovered = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
			if (!barHovered.isEmpty()) hovered = barHovered;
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

		if (isDrillAnvil()) {
			int ex = extX();
			int ey = extY();
			for (int i = 0; i < LEFT_DRILL_SLOTS.length; i++) {
				int slot = LEFT_DRILL_SLOTS[i];
				if (slot >= total) continue;
				int sx = ex + 5;
				int sy = ey + 6 + i * SLOT_SIZE;
				if (isInside(mx, my, sx + SLOT_PADDING, sy + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
					clickServerButton(slot, button, inputType);
					return true;
				}
			}

			if (handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, inputType)) {
				return true;
			}
		}

		return false;
	}

	private int extX() {
		return this.panelX - EXT_GAP - EXT_W;
	}

	private int extY() {
		return this.panelY + EXT_Y_OFFSET;
	}
}
