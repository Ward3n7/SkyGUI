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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class SkillDetailScreen extends NodeTrackScreen {
	private static final int LEVEL_ROWS = 4;
	private static final int LEVEL_AREA_SLOTS = LEVEL_ROWS * GRID_COLS; // 36
	private static final int EXTRA_ROW_START = 36;
	private static final int EXTRA_ROW_END = 45;

	private static final int NODE_SIZE = 14;
	private static final int MILESTONE_SIZE = 18;

	private final boolean isCollection;

	private record LevelNode(int slot, int level, int cx, int cy, ItemStack stack, int state, boolean milestone) {}

	public SkillDetailScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, LEVEL_ROWS, UTILITY_BAR_EXTRA_HEIGHT);
		this.isCollection = title.getString().trim().toLowerCase(Locale.ROOT).endsWith(" collection");
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.endsWith(" skill")
				|| lowerTitle.endsWith(" class perks")
				|| lowerTitle.endsWith(" collection");
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		List<LevelNode> nodes = collectCurrentPageNodes();

		for (int i = 0; i < nodes.size() - 1; i++) {
			LevelNode a = nodes.get(i);
			LevelNode b = nodes.get(i + 1);
			drawTrackSegment(graphics, a.cx(), a.cy(), b.cx(), b.cy(), trackColor(b.state()));
		}

		ItemStack hovered = ItemStack.EMPTY;
		if (this.isCollection) {
			int total = Math.min(GRID_COLS, getContainerSlotCount());
			for (int c = 0; c < total; c++) {
				if (isValidUtilitySlot(c)) {
					ItemStack h = renderServerButton(graphics, c, gridSlotX(c + 1), gridSlotY(1), mouseX, mouseY);
					if (!h.isEmpty()) hovered = h;
				}
			}
		}

		for (LevelNode node : nodes) {
			int hitSize = node.milestone() ? MILESTONE_SIZE : NODE_SIZE;
			boolean isHovered = isInside(mouseX, mouseY, node.cx() - hitSize / 2, node.cy() - hitSize / 2, hitSize, hitSize);
			drawLevelNode(graphics, node, isHovered);
			if (isHovered) hovered = node.stack();
		}

		ItemStack util = renderUtilityBar(graphics, getSkillUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		if (this.isCollection) {
			int total = Math.min(GRID_COLS, getContainerSlotCount());
			for (int c = 0; c < total; c++) {
				if (isValidUtilitySlot(c)) {
					int bx = gridSlotX(c + 1);
					int by = gridSlotY(1);
					if (isInside(mx, my, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
						playClickSound();
						clickServerButton(c, button, inputType);
						return true;
					}
				}
			}
		}
		for (LevelNode node : collectCurrentPageNodes()) {
			int hitSize = node.milestone() ? MILESTONE_SIZE : NODE_SIZE;
			if (isInside(mx, my, node.cx() - hitSize / 2, node.cy() - hitSize / 2, hitSize, hitSize)) {
				playClickSound();
				clickServerButton(node.slot(), button, inputType);
				return true;
			}
		}
		return handleUtilityBarClick(getSkillUtilitySlots(), mx, my, button, inputType);
	}

	private List<LevelNode> collectCurrentPageNodes() {
		int start = this.isCollection ? GRID_COLS : 0;
		int total = Math.min(LEVEL_AREA_SLOTS, getContainerSlotCount());
		int activeLevelOnPage = -1;
		List<Integer> rawSlots = new ArrayList<>();

		for (int i = start; i < total; i++) {
			ItemStack stack = this.menu.getSlot(i).getItem();
			if (stack.isEmpty() || SlotItemHelper.isFillerPane(stack)) continue;
			rawSlots.add(i);
			if (paneNodeState(stack) == STATE_IN_PROGRESS) {
				activeLevelOnPage = SlotItemHelper.extractLevel(stack);
			}
		}

		List<LevelNode> nodes = new ArrayList<>(rawSlots.size());
		for (int slot : rawSlots) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			int level = SlotItemHelper.extractLevel(stack);
			if (level <= 0) continue;
			int cx = gridSlotX((slot % GRID_COLS) + 1) + SLOT_SIZE / 2;
			int cy = gridSlotY((slot / GRID_COLS) + 1) + SLOT_SIZE / 2;
			boolean milestone = !isGlassPane(stack);
			int state = resolveState(stack, level, activeLevelOnPage);
			nodes.add(new LevelNode(slot, level, cx, cy, stack, state, milestone));
		}

		nodes.sort(Comparator.comparingInt(LevelNode::level));
		return nodes;
	}

	private void drawLevelNode(GuiGraphicsExtractor graphics, LevelNode node, boolean hovered) {
		if (node.milestone()) {
			int bx = node.cx() - MILESTONE_SIZE / 2;
			int by = node.cy() - MILESTONE_SIZE / 2;
			GuiDrawer.drawColoredNode(graphics, bx, by, MILESTONE_SIZE, node.state(), hovered);
			graphics.item(node.stack(), bx + 1, by + 1);
		} else {
			int bx = node.cx() - NODE_SIZE / 2;
			int by = node.cy() - NODE_SIZE / 2;
			GuiDrawer.drawColoredNode(graphics, bx, by, NODE_SIZE, node.state(), hovered);

			String label = String.valueOf(node.level());
			float scale = label.length() >= 2 ? 0.75F : 0.9F;
			int textY = label.length() >= 2 ? node.cy() - 3 : node.cy() - 4;
			GuiDrawer.drawCenteredScaledText(graphics, this.font, label, node.cx(), textY, scale, 0xFFFFFFFF, true);
		}
	}

	private List<Integer> getSkillUtilitySlots() {
		List<Integer> slots = new ArrayList<>();
		int total = getContainerSlotCount();
		if (total > 45 && isValidUtilitySlot(45)) slots.add(45);
		slots.addAll(collectUtilityRange(EXTRA_ROW_START, EXTRA_ROW_END));
		slots.addAll(collectUtilityRange(46, 53));
		if (total > 53 && isValidUtilitySlot(53)) slots.add(53);
		return slots;
	}

	private static int resolveState(ItemStack stack, int level, int activeLevelOnPage) {
		if (isGlassPane(stack)) {
			return paneNodeState(stack);
		}
		if (parseLorePercent(stack) >= 0.0F) {
			return STATE_IN_PROGRESS;
		}
		String path = SlotItemHelper.itemPath(stack);
		if (path.startsWith("red_") || path.startsWith("pink_")) {
			return STATE_LOCKED;
		}
		if (path.startsWith("yellow_") || path.startsWith("orange_")) {
			return STATE_IN_PROGRESS;
		}
		if (path.startsWith("lime_") || path.startsWith("green_")) {
			return STATE_UNLOCKED;
		}
		if (activeLevelOnPage > 0) {
			return level < activeLevelOnPage ? STATE_UNLOCKED : STATE_LOCKED;
		}
		return STATE_UNLOCKED;
	}
}
