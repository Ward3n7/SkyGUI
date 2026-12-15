package mc.warden.client.gui.base.widgets;

import mc.warden.client.gui.base.draw.GuiDrawer;
import net.minecraft.client.gui.GuiGraphicsExtractor;


public final class SlimScrollbar {
	private final boolean horizontal;
	private int offset = 0;
	private boolean dragging = false;

	public SlimScrollbar(boolean horizontal) {
		this.horizontal = horizontal;
	}
	public int offset() {
		return this.offset;
	}
	public void setOffset(int offset, int maxScroll) {
		this.offset = clamp(offset, maxScroll);
	}
	public void clamp(int maxScroll) {
		this.offset = clamp(this.offset, maxScroll);
	}
	public void scrollBy(int delta, int maxScroll) {
		this.offset = clamp(this.offset + delta, maxScroll);
	}

	public boolean handleMouseDown(double mx, double my, int x, int y, int w, int h, int maxScroll) {
		if (maxScroll <= 0 || mx < x || mx >= x + w || my < y || my >= y + h) {
			return false;
		}
		this.dragging = true;
		updateFromPointer(this.horizontal ? mx : my, this.horizontal ? x : y, this.horizontal ? w : h, maxScroll);
		return true;
	}

	public boolean handleMouseDrag(double pointerPos, int trackOrigin, int trackLength, int maxScroll) {
		if (!this.dragging) {
			return false;
		}
		updateFromPointer(pointerPos, trackOrigin, trackLength, maxScroll);
		return true;
	}

	public void handleMouseUp() {
		this.dragging = false;
	}

	public void render(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int w,
			int h,
			int maxScroll,
			int visibleCount,
			int totalCount
	) {
		if (maxScroll <= 0) {
			return;
		}
		if (this.horizontal) {
			GuiDrawer.drawHorizontalSlimScrollbar(graphics, x, y, w, h, this.offset, maxScroll, visibleCount, totalCount);
		} else {
			GuiDrawer.drawSlimScrollbar(graphics, x, y, w, h, this.offset, maxScroll, visibleCount, totalCount);
		}
	}

	private void updateFromPointer(double pos, int origin, int length, int maxScroll) {
		if (maxScroll <= 0 || length <= 0) {
			this.offset = 0;
			return;
		}
		double ratio = Math.clamp((pos - origin) / length, 0.0, 1.0);
		this.offset = (int) Math.round(ratio * maxScroll);
	}

	private static int clamp(int value, int maxScroll) {
		return Math.max(0, Math.min(Math.max(0, maxScroll), value));
	}
}
