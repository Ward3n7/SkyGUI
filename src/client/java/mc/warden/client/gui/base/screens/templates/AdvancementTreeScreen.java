package mc.warden.client.gui.base.screens.templates;

import mc.warden.SkyGUI;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public abstract class AdvancementTreeScreen extends NodeTrackScreen {
	public enum NodeStyle {
		LOCKED,
		UNLOCKED,
		GOLD
	}

	public record GraphNode(
			int id,
			int x,
			int y,
			int size,
			ItemStack icon,
			int slotIndex,
			NodeStyle style,
			String badgeText,
			boolean clickable
	) {
		public GraphNode(int id, int x, int y, ItemStack icon, int slotIndex, NodeStyle style, String badgeText) {
			this(id, x, y, DEFAULT_NODE_SIZE, icon, slotIndex, style, badgeText, slotIndex >= 0);
		}
	}

	public record GraphEdge(int x1, int y1, int x2, int y2, boolean unlocked) {}

	protected static final int DEFAULT_UPPER_W = 204;
	protected static final int DEFAULT_VIEWPORT_ROWS = 6;
	protected static final int DEFAULT_NODE_SIZE = 18;
	protected static final int SCROLLBAR_W = 6;

	protected static final int TREE_BG_COLOR = 0xFF202024;
	protected static final int LINE_UNLOCKED_COLOR = 0xFFD0D0D0;
	protected static final int LINE_LOCKED_COLOR = 0xFF525252;

	private final int upperWidth;
	protected final SlimScrollbar scrollbar = new SlimScrollbar(false);

	protected AdvancementTreeScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title
	) {
		this(menu, playerInventory, title, DEFAULT_VIEWPORT_ROWS, DEFAULT_UPPER_W);
	}

	protected AdvancementTreeScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title,
			int viewportRows,
			int upperWidth
	) {
		super(menu, playerInventory, title, viewportRows, UTILITY_BAR_EXTRA_HEIGHT);
		this.upperWidth = upperWidth;
	}

	protected abstract List<GraphNode> buildNodes(int viewportWidth, int viewportHeight);
	protected abstract List<GraphEdge> buildEdges(int viewportWidth, int viewportHeight);
	protected abstract int[] getUtilitySlots();
	protected int getGraphContentHeight() {
		return this.contentHeight - 2;
	}
	protected String getTreeSpritePrefix() {
		return "tree";
	}
	protected ItemStack renderViewportExtras(
			GuiGraphicsExtractor graphics,
			int vpX,
			int vpY,
			int treeAreaW,
			int innerH,
			int scrollY,
			int mouseX,
			int mouseY
	) {return ItemStack.EMPTY;}
	protected void onNodeClicked(GraphNode node, int button, ContainerInput inputType) {
		if (node.slotIndex() >= 0 && node.slotIndex() < getContainerSlotCount()) {
			playClickSound();
			clickServerButton(node.slotIndex(), button, inputType);
		}
	}
	protected boolean onCustomScroll(boolean scrollUp) {
		return false;
	}

	protected boolean onCustomScrollbarClick(double mx, double my, int sbX, int sbY, int sbW, int sbH) {
		return false;
	}

	protected void renderScrollbar(GuiGraphicsExtractor graphics, int sbX, int sbY, int sbW, int sbH, int innerH) {
		int totalH = getGraphContentHeight();
		int maxScroll = Math.max(0, totalH - innerH);
		this.scrollbar.clamp(maxScroll);
		this.scrollbar.render(graphics, sbX, sbY, sbW, sbH, maxScroll, innerH, totalH);
	}

	protected final boolean drawCustomSprite(GuiGraphicsExtractor graphics, String suffix, int x, int y, int w, int h) {
		String prefix = getTreeSpritePrefix();
		if (!prefix.equals("tree") && GuiDrawer.drawOptionalSprite(graphics, SkyGUI.id(prefix + "/" + suffix), x, y, w, h)) {
			return true;
		}
		return GuiDrawer.drawOptionalSprite(graphics, SkyGUI.id("tree/" + suffix), x, y, w, h);
	}

	@Override
	protected void drawUpperPanelFrame(GuiGraphicsExtractor graphics) {
		drawWideUpperPanelFrame(graphics, this.upperWidth);
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int vpX = boxX();
		int vpY = boxY();
		int vpW = boxW();
		int vpH = this.contentHeight;
		int treeAreaW = vpW - SCROLLBAR_W - 2;
		int innerH = vpH - 2;

		int maxScroll = Math.max(0, getGraphContentHeight() - innerH);
		this.scrollbar.clamp(maxScroll);
		int scrollY = this.scrollbar.offset();

		graphics.fill(vpX + 1, vpY + 1, vpX + treeAreaW - 1, vpY + vpH - 1, TREE_BG_COLOR);
		graphics.enableScissor(vpX + 1, vpY + 1, vpX + treeAreaW - 1, vpY + vpH - 1);

		if (!drawCustomSprite(graphics, "background", vpX + 1, vpY + 1, treeAreaW - 2, innerH)) {
			drawSubtleStoneGrid(graphics, vpX + 1, vpY + 1, treeAreaW - 2, innerH, scrollY);
		}

		ItemStack extraHovered = renderViewportExtras(graphics, vpX + 1, vpY + 1, treeAreaW - 2, innerH, scrollY, mouseX, mouseY);

		int originX = vpX + 1;
		int originY = vpY + 1 - scrollY;
		for (GraphEdge edge : buildEdges(treeAreaW - 2, innerH)) {
			drawTrackSegment(
					graphics,
					originX + edge.x1(),
					originY + edge.y1(),
					originX + edge.x2(),
					originY + edge.y2(),
					edge.unlocked() ? LINE_UNLOCKED_COLOR : LINE_LOCKED_COLOR
			);
		}

		ItemStack hovered = extraHovered;
		boolean inViewport = isInside(mouseX, mouseY, vpX + 1, vpY + 1, treeAreaW - 2, innerH);
		for (GraphNode node : buildNodes(treeAreaW - 2, innerH)) {
			int nx = originX + node.x();
			int ny = originY + node.y();
			if (ny + node.size() < vpY + 1 || ny > vpY + vpH - 1) {
				continue;
			}
			boolean nodeHovered = inViewport && isInside(mouseX, mouseY, nx, ny, node.size(), node.size());
			drawGraphNode(graphics, node, nx, ny, nodeHovered, mouseX, mouseY);
			if (nodeHovered && !node.icon().isEmpty()) {
				hovered = node.icon();
			}
		}
		graphics.disableScissor();

		int sbX = vpX + vpW - SCROLLBAR_W - 1;
		renderScrollbar(graphics, sbX, vpY + 2, SCROLLBAR_W, vpH - 4, innerH);

		ItemStack util = renderUtilityBar(graphics, collectValidSlots(getUtilitySlots()), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	private void drawSubtleStoneGrid(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int scrollY) {
		int step = 16;
		int offsetY = scrollY % step;
		for (int gy = y - offsetY; gy < y + h; gy += step) {
			graphics.fill(x, gy, x + w, gy + 1, 0x16FFFFFF);
		}
		for (int gx = x; gx < x + w; gx += step) {
			graphics.fill(gx, y, gx + 1, y + h, 0x10FFFFFF);
		}
	}

	private void drawGraphNode(
			GuiGraphicsExtractor graphics,
			GraphNode node,
			int x,
			int y,
			boolean hovered,
			int mouseX,
			int mouseY
	) {
		String nodeSuffix = switch (node.style()) {
			case GOLD -> "node_gold";
			case LOCKED -> "node_locked";
			case UNLOCKED -> "node_unlocked";
		};
		int size = node.size();
		if (drawCustomSprite(graphics, nodeSuffix, x, y, size, size)) {
			if (hovered && !drawCustomSprite(graphics, "node_hovered", x, y, size, size)) {
				graphics.outline(x, y, size, size, 0xFFFFFFFF);
			}
		} else {
			int outerBorder = hovered ? 0xFFFFFFFF : switch (node.style()) {
				case GOLD -> 0xFFE8B828;
				case LOCKED -> 0xFF555555;
				case UNLOCKED -> 0xFFB8C4B8;
			};
			int fill = switch (node.style()) {
				case GOLD -> 0xFF6B5614;
				case LOCKED -> 0xFF2B2B2F;
				case UNLOCKED -> 0xFF344C34;
			};
			int innerShade = switch (node.style()) {
				case GOLD -> 0xFF4A3B0C;
				case LOCKED -> 0xFF1F1F23;
				case UNLOCKED -> 0xFF233623;
			};
			graphics.fill(x, y, x + size, y + size, fill);
			graphics.fill(x + 1, y + 1, x + size - 1, y + 2, innerShade);
			graphics.fill(x + 1, y + 1, x + 2, y + size - 1, innerShade);
			graphics.outline(x, y, size, size, outerBorder);
		}

		if (node.slotIndex() >= 0 && node.slotIndex() < getContainerSlotCount()) {
			renderContainerSlotItem(graphics, this.menu.getSlot(node.slotIndex()), x + 1, y + 1, mouseX, mouseY);
		} else if (!node.icon().isEmpty()) {
			graphics.item(node.icon(), x + 1, y + 1);
		}

		if (node.badgeText() != null && !node.badgeText().isEmpty()) {
			float scale = 0.68F;
			int textW = Math.round(this.font.width(node.badgeText()) * scale);
			int tx = x + size - 1 - textW;
			int ty = y + size - 7;
			GuiDrawer.drawScaledText(graphics, this.font, node.badgeText(), tx, ty, scale, 0xFFFFFFFF, true);
		}
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int vpX = boxX();
		int vpY = boxY();
		int vpW = boxW();
		int vpH = this.contentHeight;
		int treeAreaW = vpW - SCROLLBAR_W - 2;
		int innerH = vpH - 2;
		int sbX = vpX + vpW - SCROLLBAR_W - 1;

		if (button == 0 && isInside(mx, my, sbX, vpY + 2, SCROLLBAR_W, vpH - 4)) {
			if (onCustomScrollbarClick(mx, my, sbX, vpY + 2, SCROLLBAR_W, vpH - 4)) {
				return true;
			}
			int maxScroll = Math.max(0, getGraphContentHeight() - innerH);
			if (this.scrollbar.handleMouseDown(mx, my, sbX, vpY + 2, SCROLLBAR_W, vpH - 4, maxScroll)) {
				return true;
			}
		}

		if (isInside(mx, my, vpX + 1, vpY + 1, treeAreaW - 2, innerH)) {
			int originX = vpX + 1;
			int originY = vpY + 1 - this.scrollbar.offset();
			for (GraphNode node : buildNodes(treeAreaW - 2, innerH)) {
				if (!node.clickable()) continue;
				int nx = originX + node.x();
				int ny = originY + node.y();
				if (isInside(mx, my, nx, ny, node.size(), node.size())) {
					onNodeClicked(node, button, inputType);
					return true;
				}
			}
		}

		return handleUtilityBarClick(collectValidSlots(getUtilitySlots()), mx, my, button, inputType);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.scrollbar.handleMouseUp();
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		int maxScroll = Math.max(0, getGraphContentHeight() - (this.contentHeight - 2));
		if (this.scrollbar.handleMouseDrag(event.y(), boxY() + 2, this.contentHeight - 4, maxScroll)) {
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (isInside(mouseX, mouseY, boxX(), boxY(), boxW(), this.contentHeight) && verticalAmount != 0) {
			if (onCustomScroll(verticalAmount > 0)) {
				return true;
			}
			int maxScroll = Math.max(0, getGraphContentHeight() - (this.contentHeight - 2));
			if (maxScroll > 0) {
				this.scrollbar.scrollBy(verticalAmount > 0 ? -14 : 14, maxScroll);
				return true;
			}
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	protected final int boxX() {
		return wideBoxX(this.upperWidth);
	}
	protected final int boxY() {
		return wideBoxY();
	}
	protected final int boxW() {
		return wideBoxW(this.upperWidth);
	}
}
