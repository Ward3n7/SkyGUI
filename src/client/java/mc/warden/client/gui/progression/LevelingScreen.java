package mc.warden.client.gui.progression;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class LevelingScreen extends SkyGuiScreen {
	private static final int TRACK_START_SLOT = 19;
	private static final int TRACK_COUNT = 5;
	private static final int NODE_SIZE = 16;
	private static final int[] CENTER_ACTION_SLOTS = {4, 30};
	private static final int[] RIGHT_COLUMN_SLOTS = {16, 25, 34, 43};
	private static final int RIGHT_BTN_GAP = 2;

	public LevelingScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();

		for (int i = 0; i < TRACK_COUNT; i++) {
			int slot = TRACK_START_SLOT + i;
			if (slot >= total) break;
			if (!this.menu.getSlot(slot).getItem().isEmpty()) {
				builder.set(
						slot,
						SlotRole.BUTTON,
						CONTENT_X_OFFSET + (1 + i) * SLOT_SIZE + SLOT_PADDING,
						CONTENT_Y_OFFSET + 2 * SLOT_SIZE + SLOT_PADDING,
						false
				);
			}
		}

		for (int slot : CENTER_ACTION_SLOTS) {
			if (slot < total && isValidActionSlot(slot)) {
				builder.set(
						slot,
						SlotRole.BUTTON,
						CONTENT_X_OFFSET + (slot % GRID_COLS) * SLOT_SIZE + SLOT_PADDING,
						CONTENT_Y_OFFSET + (slot / GRID_COLS) * SLOT_SIZE + SLOT_PADDING,
						false
				);
			}
		}

		int rightRelX = CONTENT_X_OFFSET + 7 * SLOT_SIZE;
		int rightStartRelY = rightColumnStartRelY();
		for (int i = 0; i < RIGHT_COLUMN_SLOTS.length; i++) {
			int slot = RIGHT_COLUMN_SLOTS[i];
			if (slot < total && isValidActionSlot(slot)) {
				builder.set(
						slot,
						SlotRole.BUTTON,
						rightRelX + SLOT_PADDING,
						rightStartRelY + i * (UTILITY_BTN_SIZE + RIGHT_BTN_GAP) + SLOT_PADDING,
						false
				);
			}
		}

		placeBottomUtilityBar(builder);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int total = getContainerSlotCount();
		int trackY = this.topPos + CONTENT_Y_OFFSET + 2 * SLOT_SIZE + SLOT_SIZE / 2;

		for (int i = 0; i < TRACK_COUNT - 1; i++) {
			int nextSlot = TRACK_START_SLOT + i + 1;
			if (nextSlot >= total) break;
			int x1 = this.leftPos + CONTENT_X_OFFSET + (1 + i) * SLOT_SIZE + SLOT_SIZE / 2;
			int x2 = this.leftPos + CONTENT_X_OFFSET + (2 + i) * SLOT_SIZE + SLOT_SIZE / 2;
			int color = NodeTrack.trackColor(NodeTrack.paneState(this.menu.getSlot(nextSlot).getItem()));
			NodeTrack.drawSegment(graphics, x1, trackY, x2, trackY, color);
		}

		for (int i = 0; i < TRACK_COUNT; i++) {
			int slot = TRACK_START_SLOT + i;
			if (slot >= total) break;
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty()) continue;

			int cx = this.leftPos + CONTENT_X_OFFSET + (1 + i) * SLOT_SIZE + SLOT_SIZE / 2;
			int bx = cx - NODE_SIZE / 2;
			int by = trackY - NODE_SIZE / 2;
			boolean hovered = isInside(mouseX, mouseY, bx, by, NODE_SIZE, NODE_SIZE);
			GuiDrawer.drawColoredNode(graphics, bx, by, NODE_SIZE, NodeTrack.paneState(stack), hovered);

			int level = SlotItemHelper.extractLevel(stack);
			String label = String.valueOf(level > 0 ? level : (i + 1));
			float scale = label.length() >= 3 ? 0.68F : (label.length() == 2 ? 0.80F : 0.95F);
			GuiDrawer.drawCenteredScaledText(graphics, this.font, label, cx, trackY - (7.0F * scale) / 2.0F, scale, 0xFFFFFFFF, true);
		}

		for (int slot : CENTER_ACTION_SLOTS) {
			drawRaisedButtonForSlot(graphics, mouseX, mouseY, slot);
		}
		for (int slot : RIGHT_COLUMN_SLOTS) {
			drawRaisedButtonForSlot(graphics, mouseX, mouseY, slot);
		}
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		if (slot.index >= TRACK_START_SLOT && slot.index < TRACK_START_SLOT + TRACK_COUNT) {
			return;
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		if (!playClickIfSlotRangeHit(event.x(), event.y(), TRACK_START_SLOT, TRACK_START_SLOT + TRACK_COUNT)) {
			if (!playClickIfSlotsHit(event.x(), event.y(), CENTER_ACTION_SLOTS)) {
				playClickIfSlotsHit(event.x(), event.y(), RIGHT_COLUMN_SLOTS);
			}
		}
		return false;
	}

	private int rightColumnStartRelY() {
		int totalH = RIGHT_COLUMN_SLOTS.length * UTILITY_BTN_SIZE + (RIGHT_COLUMN_SLOTS.length - 1) * RIGHT_BTN_GAP;
		return CONTENT_Y_OFFSET + Math.max(0, (this.contentHeight - totalH) / 2);
	}
}
