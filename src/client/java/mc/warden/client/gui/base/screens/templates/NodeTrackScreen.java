package mc.warden.client.gui.base.screens.templates;

import mc.warden.client.gui.base.screens.ServerScreen;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;


public abstract class NodeTrackScreen extends ServerScreen {
	protected static final int STATE_UNLOCKED = 0;
	protected static final int STATE_IN_PROGRESS = 1;
	protected static final int STATE_LOCKED = 2;

	protected NodeTrackScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title,
			int gridRows,
			int extraMiddleHeight
	) {
		super(menu, playerInventory, title, gridRows, extraMiddleHeight);
	}

	protected static int paneNodeState(ItemStack stack) {
		String path = SlotItemHelper.itemPath(stack);
		if (path.equals("lime_stained_glass_pane") || path.equals("green_stained_glass_pane")) {
			return STATE_UNLOCKED;
		}
		if (path.equals("yellow_stained_glass_pane") || path.equals("orange_stained_glass_pane")) {
			return STATE_IN_PROGRESS;
		}
		return STATE_LOCKED;
	}

	protected static int trackColor(int state) {
		return switch (state) {
			case STATE_UNLOCKED -> 0xFF3E8E41;
			case STATE_IN_PROGRESS -> 0xFFD4A017;
			default -> 0xFF4A4A4A;
		};
	}

	protected static void drawTrackSegment(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color) {
		if (y1 == y2) {
			graphics.fill(Math.min(x1, x2), y1 - 1, Math.max(x1, x2), y1 + 1, color);
		} else if (x1 == x2) {
			graphics.fill(x1 - 1, Math.min(y1, y2), x1 + 1, Math.max(y1, y2), color);
		}
	}
}
