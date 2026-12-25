package mc.warden.client.gui.core;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class SlotRenderContext {
	private static SlotLayout.SlotEntry activeEntry;
	private static float baseM20;
	private static float baseM21;

	private SlotRenderContext() {}

	public static void begin(SlotLayout.SlotEntry entry, GuiGraphicsExtractor graphics) {
		activeEntry = entry;
		baseM20 = graphics.pose().m20();
		baseM21 = graphics.pose().m21();
	}

	public static void end() {
		activeEntry = null;
	}

	public static int adjustX(GuiGraphicsExtractor graphics, int fallbackX) {
		if (activeEntry == null) {
			return fallbackX;
		}
		return activeEntry.x() - Math.round(graphics.pose().m20() - baseM20);
	}

	public static int adjustY(GuiGraphicsExtractor graphics, int fallbackY) {
		if (activeEntry == null) {
			return fallbackY;
		}
		return activeEntry.y() - Math.round(graphics.pose().m21() - baseM21);
	}
}
