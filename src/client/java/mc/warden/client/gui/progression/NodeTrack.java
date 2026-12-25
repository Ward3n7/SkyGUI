package mc.warden.client.gui.progression;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class NodeTrack {
	public static final int STATE_UNLOCKED = 0;
	public static final int STATE_IN_PROGRESS = 1;
	public static final int STATE_LOCKED = 2;

	private NodeTrack() {}

	public static int paneState(ItemStack stack) {
		if (stack.isEmpty()) {
			return STATE_LOCKED;
		}
		String path = SlotItemHelper.itemPath(stack);
		if (path.equals("lime_stained_glass_pane") || path.equals("green_stained_glass_pane")) {
			return STATE_UNLOCKED;
		}
		if (path.equals("yellow_stained_glass_pane") || path.equals("orange_stained_glass_pane")) {
			return STATE_IN_PROGRESS;
		}
		return STATE_LOCKED;
	}

	public static int trackColor(int state) {
		return switch (state) {
			case STATE_UNLOCKED -> 0xFF3E8E41;
			case STATE_IN_PROGRESS -> 0xFFD4A017;
			default -> 0xFF4A4A4A;
		};
	}

	public static void drawSegment(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color) {
		if (y1 == y2) {
			graphics.fill(Math.min(x1, x2), y1 - 1, Math.max(x1, x2), y1 + 1, color);
		} else if (x1 == x2) {
			graphics.fill(x1 - 1, Math.min(y1, y2), x1 + 1, Math.max(y1, y2), color);
		}
	}
}
