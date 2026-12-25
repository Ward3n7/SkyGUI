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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class SkillDetailScreen extends SkyGuiScreen {
	private static final int LEVEL_ROWS = 4;
	private static final int LEVEL_AREA_SLOTS = LEVEL_ROWS * GRID_COLS;
	private static final int EXTRA_ROW_START = 36;
	private static final int EXTRA_ROW_END = 45;

	private static final int NODE_SIZE = 14;
	private static final int MILESTONE_SIZE = 18;

	private record LevelNode(int slot, int level, int relCx, int relCy, ItemStack stack, int state, boolean milestone) {}

	private final boolean isCollection;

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
	protected void buildLayout(SlotLayout.Builder builder) {
		if (this.isCollection) {
			int total = Math.min(GRID_COLS, getContainerSlotCount());
			for (int c = 0; c < total; c++) {
				if (isValidActionSlot(c)) {
					builder.set(c, SlotRole.BUTTON, CONTENT_X_OFFSET + c * SLOT_SIZE + SLOT_PADDING, CONTENT_Y_OFFSET + SLOT_PADDING, false);
				}
			}
		}

		for (LevelNode node : collectCurrentPageNodes()) {
			builder.set(node.slot(), SlotRole.BUTTON, node.relCx() - SLOT_SIZE / 2 + SLOT_PADDING, node.relCy() - SLOT_SIZE / 2 + SLOT_PADDING, false);
		}

		placeUtilitySlots(builder, getSkillUtilitySlots());
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		List<LevelNode> nodes = collectCurrentPageNodes();

		for (int i = 0; i < nodes.size() - 1; i++) {
			LevelNode a = nodes.get(i);
			LevelNode b = nodes.get(i + 1);
			NodeTrack.drawSegment(
					graphics,
					this.leftPos + a.relCx(),
					this.topPos + a.relCy(),
					this.leftPos + b.relCx(),
					this.topPos + b.relCy(),
					NodeTrack.trackColor(b.state())
			);
		}

		if (this.isCollection) {
			int total = Math.min(GRID_COLS, getContainerSlotCount());
			for (int c = 0; c < total; c++) {
				if (isValidActionSlot(c)) {
					drawRaisedButtonForSlot(graphics, mouseX, mouseY, c);
				}
			}
		}

		for (LevelNode node : nodes) {
			int size = node.milestone() ? MILESTONE_SIZE : NODE_SIZE;
			int bx = this.leftPos + node.relCx() - size / 2;
			int by = this.topPos + node.relCy() - size / 2;
			boolean hovered = isInside(mouseX, mouseY, bx, by, size, size);
			GuiDrawer.drawColoredNode(graphics, bx, by, size, node.state(), hovered);
			if (node.milestone() && SlotItemHelper.isExplicitlyEnchanted(node.stack())) {
				graphics.outline(bx, by, size, size, GuiDrawer.COLOR_ENCHANTED_OUTLINE);
			}

			if (!node.milestone()) {
				String label = String.valueOf(node.level());
				float scale = label.length() >= 2 ? 0.75F : 0.90F;
				int textY = label.length() >= 2 ? (this.topPos + node.relCy() - 3) : (this.topPos + node.relCy() - 4);
				GuiDrawer.drawCenteredScaledText(graphics, this.font, label, this.leftPos + node.relCx(), textY, scale, 0xFFFFFFFF, true);
			}
		}
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		if (slot.index >= 0 && slot.index < LEVEL_AREA_SLOTS) {
			ItemStack stack = slot.getItem();
			if (SlotItemHelper.isGlassPane(stack)) {
				return;
			}
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		if (this.isCollection) {
			int total = Math.min(GRID_COLS, getContainerSlotCount());
			for (int c = 0; c < total; c++) {
				if (isValidActionSlot(c) && isSlotEntryHit(event.x(), event.y(), c)) {
					playClickSound();
					return false;
				}
			}
		}
		for (LevelNode node : collectCurrentPageNodes()) {
			int hitSize = node.milestone() ? MILESTONE_SIZE : NODE_SIZE;
			int bx = this.leftPos + node.relCx() - hitSize / 2;
			int by = this.topPos + node.relCy() - hitSize / 2;
			if (isInside(event.x(), event.y(), bx, by, hitSize, hitSize)) {
				playClickSound();
				return false;
			}
		}
		return false;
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
			if (NodeTrack.paneState(stack) == NodeTrack.STATE_IN_PROGRESS) {
				activeLevelOnPage = SlotItemHelper.extractLevel(stack);
			}
		}

		List<LevelNode> nodes = new ArrayList<>(rawSlots.size());
		for (int slot : rawSlots) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			int level = SlotItemHelper.extractLevel(stack);
			if (level <= 0) continue;
			int relCx = CONTENT_X_OFFSET + (slot % GRID_COLS) * SLOT_SIZE + SLOT_SIZE / 2;
			int relCy = CONTENT_Y_OFFSET + (slot / GRID_COLS) * SLOT_SIZE + SLOT_SIZE / 2;
			boolean milestone = !SlotItemHelper.isGlassPane(stack);
			int state = resolveState(stack, level, activeLevelOnPage);
			nodes.add(new LevelNode(slot, level, relCx, relCy, stack, state, milestone));
		}

		nodes.sort(Comparator.comparingInt(LevelNode::level));
		return nodes;
	}

	private List<Integer> getSkillUtilitySlots() {
		List<Integer> slots = new ArrayList<>();
		if (isValidActionSlot(45)) slots.add(45);
		slots.addAll(collectUtilityRange(EXTRA_ROW_START, EXTRA_ROW_END));
		slots.addAll(collectUtilityRange(46, 53));
		if (isValidActionSlot(53)) slots.add(53);
		return slots;
	}

	private static int resolveState(ItemStack stack, int level, int activeLevelOnPage) {
		if (SlotItemHelper.isGlassPane(stack)) {
			return NodeTrack.paneState(stack);
		}
		if (SlotItemHelper.parseLorePercent(stack) >= 0.0F) {
			return NodeTrack.STATE_IN_PROGRESS;
		}
		String path = SlotItemHelper.itemPath(stack);
		if (path.startsWith("red_") || path.startsWith("pink_")) {
			return NodeTrack.STATE_LOCKED;
		}
		if (path.startsWith("yellow_") || path.startsWith("orange_")) {
			return NodeTrack.STATE_IN_PROGRESS;
		}
		if (path.startsWith("lime_") || path.startsWith("green_")) {
			return NodeTrack.STATE_UNLOCKED;
		}
		if (activeLevelOnPage > 0) {
			return level < activeLevelOnPage ? NodeTrack.STATE_UNLOCKED : NodeTrack.STATE_LOCKED;
		}
		return NodeTrack.STATE_UNLOCKED;
	}
}
