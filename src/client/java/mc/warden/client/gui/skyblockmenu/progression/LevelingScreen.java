package mc.warden.client.gui.skyblockmenu.progression;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.templates.NodeTrackScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

public class LevelingScreen extends NodeTrackScreen {
	private static final int TRACK_START_SLOT = 19; // row 2, col 1
	private static final int TRACK_COUNT = 5;       // cols 1..5
	private static final int NODE_SIZE = 16;
	private static final int[] CENTER_ACTION_SLOTS = {4, 30};
	private static final int[] RIGHT_COLUMN_SLOTS = {16, 25, 34, 43};
	private static final int RIGHT_BTN_GAP = 2;

	public LevelingScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("skyblock leveling");
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();

		int trackY = gridSlotY(3) + SLOT_SIZE / 2;
		for (int i = 0; i < TRACK_COUNT - 1; i++) {
			int nextSlot = TRACK_START_SLOT + i + 1;
			if (nextSlot >= total) break;
			int x1 = gridSlotX(2 + i) + SLOT_SIZE / 2;
			int x2 = gridSlotX(3 + i) + SLOT_SIZE / 2;
			drawTrackSegment(graphics, x1, trackY, x2, trackY, trackColor(paneNodeState(this.menu.getSlot(nextSlot).getItem())));
		}

		for (int i = 0; i < TRACK_COUNT; i++) {
			int slot = TRACK_START_SLOT + i;
			if (slot >= total) break;
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty()) continue;

			int cx = gridSlotX(2 + i) + SLOT_SIZE / 2;
			boolean isHovered = isInside(mouseX, mouseY, cx - NODE_SIZE / 2, trackY - NODE_SIZE / 2, NODE_SIZE, NODE_SIZE);
			int level = SlotItemHelper.extractLevel(stack);
			drawTierNode(graphics, stack, level > 0 ? level : (i + 1), cx, trackY, isHovered);
			if (isHovered) hovered = stack;
		}

		for (int slot : CENTER_ACTION_SLOTS) {
			if (slot >= total || !isValidUtilitySlot(slot)) continue;
			ItemStack h = renderServerButton(graphics, slot, gridSlotX((slot % GRID_COLS) + 1), gridSlotY((slot / GRID_COLS) + 1), mouseX, mouseY);
			if (!h.isEmpty()) hovered = h;
		}

		int rightX = gridSlotX(8);
		int rightStartY = rightColumnStartY();
		for (int i = 0; i < RIGHT_COLUMN_SLOTS.length; i++) {
			int slot = RIGHT_COLUMN_SLOTS[i];
			if (slot >= total || !isValidUtilitySlot(slot)) continue;
			ItemStack h = renderServerButton(graphics, slot, rightX, rightStartY + i * (UTILITY_BTN_SIZE + RIGHT_BTN_GAP), mouseX, mouseY);
			if (!h.isEmpty()) hovered = h;
		}

		ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int total = getContainerSlotCount();
		int trackY = gridSlotY(3) + SLOT_SIZE / 2;

		for (int i = 0; i < TRACK_COUNT; i++) {
			int slot = TRACK_START_SLOT + i;
			if (slot >= total) break;
			int cx = gridSlotX(2 + i) + SLOT_SIZE / 2;
			if (isInside(mx, my, cx - NODE_SIZE / 2, trackY - NODE_SIZE / 2, NODE_SIZE, NODE_SIZE)) {
				playClickSound();
				clickServerButton(slot, button, inputType);
				return true;
			}
		}

		for (int slot : CENTER_ACTION_SLOTS) {
			if (slot >= total || !isValidUtilitySlot(slot)) continue;
			int bx = gridSlotX((slot % GRID_COLS) + 1);
			int by = gridSlotY((slot / GRID_COLS) + 1);
			if (isInside(mx, my, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
				playClickSound();
				clickServerButton(slot, button, inputType);
				return true;
			}
		}

		int rightX = gridSlotX(8);
		int rightStartY = rightColumnStartY();
		for (int i = 0; i < RIGHT_COLUMN_SLOTS.length; i++) {
			int slot = RIGHT_COLUMN_SLOTS[i];
			if (slot >= total || !isValidUtilitySlot(slot)) continue;
			int by = rightStartY + i * (UTILITY_BTN_SIZE + RIGHT_BTN_GAP);
			if (isInside(mx, my, rightX, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
				playClickSound();
				clickServerButton(slot, button, inputType);
				return true;
			}
		}

		return handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, inputType);
	}

	private int rightColumnStartY() {
		int totalH = RIGHT_COLUMN_SLOTS.length * UTILITY_BTN_SIZE + (RIGHT_COLUMN_SLOTS.length - 1) * RIGHT_BTN_GAP;
		return centeredOrigin(this.panelY + CONTENT_Y_OFFSET, this.contentHeight, totalH);
	}

	private void drawTierNode(GuiGraphicsExtractor graphics, ItemStack stack, int level, int cx, int cy, boolean hovered) {
		GuiDrawer.drawColoredNode(graphics, cx - NODE_SIZE / 2, cy - NODE_SIZE / 2, NODE_SIZE, paneNodeState(stack), hovered);
		String label = String.valueOf(level);
		float scale = label.length() >= 3 ? 0.68F : (label.length() == 2 ? 0.8F : 0.95F);
		GuiDrawer.drawCenteredScaledText(graphics, this.font, label, cx, cy - (7.0F * scale) / 2.0F, scale, 0xFFFFFFFF, true);
	}
}
