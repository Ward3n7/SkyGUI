package mc.warden.client.gui.templates;

import mc.warden.SkyGUI;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import mc.warden.client.gui.core.SoundSuppressor;
import mc.warden.client.gui.progression.NodeTrack;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.Locale;

public class PerkTreeScreen extends SkyGuiScreen {
	public enum NodeStyle {
		LOCKED,
		UNLOCKED,
		GOLD
	}

	public record Spec(
			String spritePrefix,
			int viewportRows,
			int upperWidth,
			int visibleTiers,
			int totalTiers,
			int pageUpSlot,
			int pageDownSlot,
			int[] utilitySlots
	) {
		public static Spec hotm() {
			return new Spec("hotm", 6, 204, 5, 10, 8, 53, new int[]{47, 48, 49, 50, 51, 52});
		}

		public static Spec hotf() {
			return new Spec("hotf", 6, 204, 5, 10, 8, 53, new int[]{47, 48, 49, 50, 51, 52});
		}
	}

	private static final int NODE_SIZE = 18;
	private static final int VIEWPORT_PAD_Y = 1;
	private static final int ROW_PITCH = NODE_SIZE + 4;
	private static final int COL_PITCH = NODE_SIZE + 4;
	private static final int TIER_BADGE_SIZE = 16;
	private static final int RAIL_PAD_X = 3;
	private static final int RAIL_TO_TREE_GAP = 6;
	private static final int SCROLLBAR_W = 6;
	private static final long SCROLL_COOLDOWN_MS = 120L;

	private static final int TREE_BG_COLOR = 0xFF202024;
	private static final int LINE_UNLOCKED_COLOR = 0xFFD0D0D0;
	private static final int LINE_LOCKED_COLOR = 0xFF525252;

	private final Spec spec;
	private final SlimScrollbar scrollbar = new SlimScrollbar(false);
	private long lastScrollClickMs = 0L;

	public PerkTreeScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title, Spec spec) {
		super(menu, playerInventory, title, spec.viewportRows(), UTILITY_BAR_EXTRA_HEIGHT, spec.upperWidth());
		this.spec = spec;
	}

	@Override
	protected boolean drawContentTray() {
		return true;
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int treeLeftRel = treeOriginRelX() + RAIL_PAD_X + TIER_BADGE_SIZE + RAIL_TO_TREE_GAP;
		int originRelY = CONTENT_Y_OFFSET + 1 + VIEWPORT_PAD_Y;
		int total = getContainerSlotCount();

		for (int row = 0; row < this.spec.visibleTiers(); row++) {
			int nyRel = originRelY + row * ROW_PITCH;
			for (int col = 1; col <= 7; col++) {
				int slot = row * GRID_COLS + col;
				if (slot >= total) continue;
				ItemStack stack = this.menu.getSlot(slot).getItem();
				if (!isPerkSlot(stack)) continue;
				int nxRel = treeLeftRel + (col - 1) * COL_PITCH;
				builder.set(slot, SlotRole.BUTTON, nxRel + 1, nyRel + 1, false);
			}
		}

		placeUtilitySlots(builder, this.spec.utilitySlots());
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int vpX = boxX();
		int vpY = this.topPos + CONTENT_Y_OFFSET;
		int vpW = upperContentWidth();
		int vpH = this.contentHeight;
		int treeAreaW = vpW - SCROLLBAR_W - 2;
		int innerH = vpH - 2;

		graphics.fill(vpX + 1, vpY + 1, vpX + treeAreaW - 1, vpY + vpH - 1, TREE_BG_COLOR);
		graphics.enableScissor(vpX + 1, vpY + 1, vpX + treeAreaW - 1, vpY + vpH - 1);

		if (!drawCustomSprite(graphics, "background", vpX + 1, vpY + 1, treeAreaW - 2, innerH)) {
			drawSubtleStoneGrid(graphics, vpX + 1, vpY + 1, treeAreaW - 2, innerH);
		}

		ItemStack badgeHovered = drawTierRail(graphics, vpX + 1, vpY + 1, mouseX, mouseY);
		int treeOriginX = vpX + 1 + RAIL_PAD_X + TIER_BADGE_SIZE + RAIL_TO_TREE_GAP;
		int treeOriginY = vpY + 1 + VIEWPORT_PAD_Y;

		drawTreeEdges(graphics, treeOriginX, treeOriginY);

		int total = getContainerSlotCount();
		boolean inViewport = isInside(mouseX, mouseY, vpX + 1, vpY + 1, treeAreaW - 2, innerH);
		for (int row = 0; row < this.spec.visibleTiers(); row++) {
			int ny = treeOriginY + row * ROW_PITCH;
			if (ny + NODE_SIZE < vpY + 1 || ny > vpY + vpH - 1) continue;
			for (int col = 1; col <= 7; col++) {
				int slot = row * GRID_COLS + col;
				if (slot >= total) continue;
				ItemStack stack = this.menu.getSlot(slot).getItem();
				if (!isPerkSlot(stack)) continue;
				int nx = treeOriginX + (col - 1) * COL_PITCH;
				boolean hovered = inViewport && isInside(mouseX, mouseY, nx, ny, NODE_SIZE, NODE_SIZE);
				drawNodeFrame(graphics, stack, nx, ny, hovered);
			}
		}

		graphics.disableScissor();

		int maxScroll = Math.max(0, this.spec.totalTiers() - this.spec.visibleTiers());
		int topTier = detectTopTier();
		this.scrollbar.setOffset(Math.max(0, Math.min(maxScroll, this.spec.totalTiers() - topTier)), maxScroll);
		renderScrollbar(graphics, activeScrollbarRegion());

		if (!badgeHovered.isEmpty()) {
			graphics.setTooltipForNextFrame(this.font, badgeHovered, mouseX, mouseY);
		}
	}

	@Override
	protected ScrollbarRegion activeScrollbarRegion() {
		int vpX = boxX();
		int vpY = this.topPos + CONTENT_Y_OFFSET;
		int vpW = upperContentWidth();
		int maxScroll = Math.max(0, this.spec.totalTiers() - this.spec.visibleTiers());
		return new ScrollbarRegion(
				this.scrollbar,
				vpX + vpW - SCROLLBAR_W - 1,
				vpY + 2,
				SCROLLBAR_W,
				this.contentHeight - 4,
				vpX,
				vpY,
				vpW,
				this.contentHeight,
				maxScroll,
				this.spec.visibleTiers(),
				this.spec.totalTiers(),
				1
		);
	}

	@Override
	protected void onScrollbarDragged(ScrollbarRegion region, int previousOffset) {
		int targetOffset = region.scrollbar().offset();
		if (targetOffset < previousOffset) {
			triggerServerScroll(true);
		} else if (targetOffset > previousOffset) {
			triggerServerScroll(false);
		}
	}

	@Override
	protected void onScrollbarScrolled(ScrollbarRegion region, boolean scrollUp) {
		triggerServerScroll(scrollUp);
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, net.minecraft.world.inventory.Slot slot, int mouseX, int mouseY) {
		if (slot.x < 0 || slot.y < 0) {
			return;
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
		if (slot.index >= 0 && slot.index < getContainerSlotCount()) {
			SlotLayout.SlotEntry entry = getCurrentLayout().entryOf(slot.index);
			if (entry != null && entry.role() == SlotRole.BUTTON) {
				ItemStack stack = slot.getItem();
				if (!isLockedPerk(stack)) {
					int lvl = extractPerkLevel(stack);
					if (lvl > 0) {
						String badge = String.valueOf(lvl);
						float scale = 0.68F;
						int textW = Math.round(this.font.width(badge) * scale);
						int tx = entry.x() - 1 + NODE_SIZE - 1 - textW;
						int ty = entry.y() - 1 + NODE_SIZE - 7;
						GuiDrawer.drawScaledText(graphics, this.font, badge, tx, ty, scale, 0xFFFFFFFF, true);
					}
				}
			}
		}
	}

	private ItemStack drawTierRail(GuiGraphicsExtractor graphics, int innerX, int innerY, int mouseX, int mouseY) {
		int railX = innerX + RAIL_PAD_X;
		int cx = railX + TIER_BADGE_SIZE / 2;
		int visibleTiers = this.spec.visibleTiers();
		int topTier = detectTopTier();
		int total = getContainerSlotCount();

		for (int row = 0; row < visibleTiers - 1; row++) {
			int lowerSlot = (row + 1) * GRID_COLS;
			if (lowerSlot >= total) continue;
			ItemStack lower = this.menu.getSlot(lowerSlot).getItem();
			if (lower.isEmpty()) continue;
			int y1 = innerY + VIEWPORT_PAD_Y + row * ROW_PITCH + NODE_SIZE / 2;
			int y2 = innerY + VIEWPORT_PAD_Y + (row + 1) * ROW_PITCH + NODE_SIZE / 2;
			NodeTrack.drawSegment(graphics, cx, y1, cx, y2, NodeTrack.trackColor(NodeTrack.paneState(lower)));
		}

		ItemStack hovered = ItemStack.EMPTY;
		for (int row = 0; row < visibleTiers; row++) {
			int badgeSlot = row * GRID_COLS;
			if (badgeSlot >= total) continue;
			ItemStack badgeStack = this.menu.getSlot(badgeSlot).getItem();
			if (badgeStack.isEmpty()) continue;

			int by = innerY + VIEWPORT_PAD_Y + row * ROW_PITCH + (NODE_SIZE - TIER_BADGE_SIZE) / 2;
			boolean badgeHovered = isInside(mouseX, mouseY, railX, by, TIER_BADGE_SIZE, TIER_BADGE_SIZE);
			int tier = extractRowTier(row, topTier);
			drawTierBadge(graphics, badgeStack, tier, railX, by, badgeHovered);
			if (badgeHovered) {
				hovered = badgeStack;
			}
		}
		return hovered;
	}

	private void drawTierBadge(GuiGraphicsExtractor graphics, ItemStack badgeStack, int tier, int x, int y, boolean hovered) {
		if (drawCustomSprite(graphics, "tier_" + tier, x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE)) {
			if (hovered && !drawCustomSprite(graphics, "tier_hovered", x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE)) {
				graphics.outline(x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE, 0xFFFFFFFF);
			}
			return;
		}

		int state = NodeTrack.paneState(badgeStack);
		float pct = SlotItemHelper.parseLorePercent(badgeStack);
		String stateSuffix = switch (state) {
			case NodeTrack.STATE_UNLOCKED -> "tier_unlocked";
			case NodeTrack.STATE_IN_PROGRESS -> "tier_in_progress";
			default -> "tier_locked";
		};
		if (drawCustomSprite(graphics, stateSuffix, x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE)) {
			if (hovered && !drawCustomSprite(graphics, "tier_hovered", x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE)) {
				graphics.outline(x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE, 0xFFFFFFFF);
			}
		} else if (state == NodeTrack.STATE_IN_PROGRESS && pct >= 0.0F) {
			graphics.fill(x, y, x + TIER_BADGE_SIZE, y + TIER_BADGE_SIZE, 0xFF2B2B2F);
			int innerH = TIER_BADGE_SIZE - 2;
			int fillH = Math.max(1, Math.min(innerH, Math.round(innerH * pct)));
			int fillTop = y + 1 + (innerH - fillH);
			graphics.fill(x + 1, fillTop, x + TIER_BADGE_SIZE - 1, y + TIER_BADGE_SIZE - 1, 0xFF3E8E41);
			graphics.fill(x + 1, fillTop, x + TIER_BADGE_SIZE - 1, fillTop + 1, 0xFFE8B828);
			graphics.outline(x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE, hovered ? 0xFFFFFFFF : 0xFFE8B828);
		} else {
			int fill = switch (state) {
				case NodeTrack.STATE_UNLOCKED -> 0xFF344C34;
				case NodeTrack.STATE_IN_PROGRESS -> 0xFF6B5614;
				default -> 0xFF2B2B2F;
			};
			int border = hovered ? 0xFFFFFFFF : switch (state) {
				case NodeTrack.STATE_UNLOCKED -> 0xFF59B85C;
				case NodeTrack.STATE_IN_PROGRESS -> 0xFFE8B828;
				default -> 0xFF555555;
			};
			graphics.fill(x, y, x + TIER_BADGE_SIZE, y + TIER_BADGE_SIZE, fill);
			graphics.outline(x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE, border);
		}

		String label = "T" + tier;
		float scale = tier >= 10 ? 0.65F : 0.75F;
		int textY = tier >= 10 ? y + 5 : y + 4;
		GuiDrawer.drawCenteredScaledText(graphics, this.font, label, x + TIER_BADGE_SIZE / 2, textY, scale, 0xFFFFFFFF, true);
	}

	private void drawTreeEdges(GuiGraphicsExtractor graphics, int originX, int originY) {
		int visibleTiers = this.spec.visibleTiers();
		int total = getContainerSlotCount();

		for (int row = 0; row < visibleTiers; row++) {
			int cy = originY + row * ROW_PITCH + NODE_SIZE / 2;
			int firstCol = -1;
			int lastCol = -1;
			boolean rowUnlocked = false;
			for (int col = 1; col <= 7; col++) {
				int slot = row * GRID_COLS + col;
				if (slot >= total) continue;
				ItemStack stack = this.menu.getSlot(slot).getItem();
				if (!isPerkSlot(stack)) continue;
				if (firstCol < 0) firstCol = col;
				lastCol = col;
				if (!isLockedPerk(stack)) rowUnlocked = true;
			}
			if (firstCol > 0 && lastCol > firstCol) {
				int x1 = originX + (firstCol - 1) * COL_PITCH + NODE_SIZE / 2;
				int x2 = originX + (lastCol - 1) * COL_PITCH + NODE_SIZE / 2;
				NodeTrack.drawSegment(graphics, x1, cy, x2, cy, rowUnlocked ? LINE_UNLOCKED_COLOR : LINE_LOCKED_COLOR);
			}

			if (row < visibleTiers - 1) {
				int nextCy = originY + (row + 1) * ROW_PITCH + NODE_SIZE / 2;
				for (int col = 1; col <= 7; col++) {
					int upperSlot = row * GRID_COLS + col;
					int lowerSlot = (row + 1) * GRID_COLS + col;
					if (upperSlot >= total || lowerSlot >= total) continue;
					ItemStack upper = this.menu.getSlot(upperSlot).getItem();
					ItemStack lower = this.menu.getSlot(lowerSlot).getItem();
					if (isPerkSlot(upper) && isPerkSlot(lower)) {
						int cx = originX + (col - 1) * COL_PITCH + NODE_SIZE / 2;
						boolean unlocked = !isLockedPerk(upper) && !isLockedPerk(lower);
						NodeTrack.drawSegment(graphics, cx, cy, cx, nextCy, unlocked ? LINE_UNLOCKED_COLOR : LINE_LOCKED_COLOR);
					}
				}
			}
		}
	}

	private void drawNodeFrame(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, boolean hovered) {
		boolean locked = isLockedPerk(stack);
		NodeStyle style = isGoldPerk(stack) ? NodeStyle.GOLD : (locked ? NodeStyle.LOCKED : NodeStyle.UNLOCKED);
		String nodeSuffix = switch (style) {
			case GOLD -> "node_gold";
			case LOCKED -> "node_locked";
			case UNLOCKED -> "node_unlocked";
		};
		if (drawCustomSprite(graphics, nodeSuffix, x, y, NODE_SIZE, NODE_SIZE)) {
			if (hovered && !drawCustomSprite(graphics, "node_hovered", x, y, NODE_SIZE, NODE_SIZE)) {
				graphics.outline(x, y, NODE_SIZE, NODE_SIZE, 0xFFFFFFFF);
			}
			return;
		}
		int outerBorder = hovered ? 0xFFFFFFFF : switch (style) {
			case GOLD -> 0xFFE8B828;
			case LOCKED -> 0xFF555555;
			case UNLOCKED -> 0xFFB8C4B8;
		};
		int fill = switch (style) {
			case GOLD -> 0xFF6B5614;
			case LOCKED -> 0xFF2B2B2F;
			case UNLOCKED -> 0xFF344C34;
		};
		int innerShade = switch (style) {
			case GOLD -> 0xFF4A3B0C;
			case LOCKED -> 0xFF1F1F23;
			case UNLOCKED -> 0xFF233623;
		};
		graphics.fill(x, y, x + NODE_SIZE, y + NODE_SIZE, fill);
		graphics.fill(x + 1, y + 1, x + NODE_SIZE - 1, y + 2, innerShade);
		graphics.fill(x + 1, y + 1, x + 2, y + NODE_SIZE - 1, innerShade);
		graphics.outline(x, y, NODE_SIZE, NODE_SIZE, outerBorder);
	}

	private void drawSubtleStoneGrid(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
		int step = 16;
		for (int gy = y; gy < y + h; gy += step) {
			graphics.fill(x, gy, x + w, gy + 1, 0x16FFFFFF);
		}
		for (int gx = x; gx < x + w; gx += step) {
			graphics.fill(gx, y, gx + 1, y + h, 0x10FFFFFF);
		}
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		int total = getContainerSlotCount();
		for (int row = 0; row < this.spec.visibleTiers(); row++) {
			for (int col = 1; col <= 7; col++) {
				int slot = row * GRID_COLS + col;
				if (slot >= total) continue;
				SlotLayout.SlotEntry entry = getCurrentLayout().entryOf(slot);
				if (entry != null && entry.role() == SlotRole.BUTTON
						&& isInside(event.x(), event.y(), this.leftPos + entry.x() - 1, this.topPos + entry.y() - 1, NODE_SIZE, NODE_SIZE)) {
					playClickSound();
					return false;
				}
			}
		}
		return false;
	}

	private void triggerServerScroll(boolean scrollUp) {
		long now = System.currentTimeMillis();
		if (now - this.lastScrollClickMs < SCROLL_COOLDOWN_MS) {
			return;
		}
		int arrowSlot = scrollUp ? this.spec.pageUpSlot() : this.spec.pageDownSlot();
		if (arrowSlot >= 0 && arrowSlot < getContainerSlotCount() && this.menu.getSlot(arrowSlot).getItem().is(Items.ARROW)) {
			this.lastScrollClickMs = now;
			SoundSuppressor.suppressNextClick(600L);
			if (this.minecraft != null) {
				this.minecraft.getSoundManager().play(
						SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, scrollUp ? 1.15F : 0.95F, 0.09F)
				);
			}
			clickHiddenButtonSlot(arrowSlot, 0, ContainerInput.PICKUP);
		}
	}

	private boolean drawCustomSprite(GuiGraphicsExtractor graphics, String suffix, int x, int y, int w, int h) {
		String prefix = this.spec.spritePrefix();
		if (!prefix.equals("tree") && GuiDrawer.drawOptionalSprite(graphics, SkyGUI.id(prefix + "/" + suffix), x, y, w, h)) {
			return true;
		}
		return GuiDrawer.drawOptionalSprite(graphics, SkyGUI.id("tree/" + suffix), x, y, w, h);
	}

	private int detectTopTier() {
		int visibleTiers = this.spec.visibleTiers();
		int totalTiers = this.spec.totalTiers();
		int total = getContainerSlotCount();
		for (int row = 0; row < visibleTiers; row++) {
			int slot = row * GRID_COLS;
			if (slot >= total) continue;
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (!stack.isEmpty()) {
				int lvl = SlotItemHelper.extractLevel(stack);
				if (lvl >= 1 && lvl <= totalTiers) {
					return Math.min(totalTiers, Math.max(visibleTiers, lvl + row));
				}
			}
		}
		return visibleTiers;
	}

	private int extractRowTier(int row, int topTier) {
		int slot = row * GRID_COLS;
		if (slot < getContainerSlotCount()) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (!stack.isEmpty()) {
				int lvl = SlotItemHelper.extractLevel(stack);
				if (lvl >= 1 && lvl <= this.spec.totalTiers()) {
					return lvl;
				}
			}
		}
		return Math.max(1, topTier - row);
	}

	private static boolean isPerkSlot(ItemStack stack) {
		return !stack.isEmpty() && !SlotItemHelper.isFillerPane(stack);
	}

	private static boolean isLockedPerk(ItemStack stack) {
		if (stack.isEmpty()) return true;
		String path = SlotItemHelper.itemPath(stack);
		return path.equals("coal") || path.equals("coal_block");
	}

	private static boolean isGoldPerk(ItemStack stack) {
		if (stack.isEmpty()) return false;
		String path = SlotItemHelper.itemPath(stack);
		return path.equals("diamond") || path.equals("emerald_block") || path.equals("redstone_block");
	}

	private static int extractPerkLevel(ItemStack stack) {
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) {
			return 0;
		}
		for (Component line : lore.lines()) {
			String text = line.getString().trim();
			if (!text.toLowerCase(Locale.ROOT).startsWith("level ")) {
				continue;
			}
			int start = 6;
			int end = start;
			while (end < text.length() && Character.isDigit(text.charAt(end))) {
				end++;
			}
			if (end > start) {
				try {
					return Integer.parseInt(text.substring(start, end));
				} catch (NumberFormatException ignored) {
					return 0;
				}
			}
		}
		return 0;
	}

	private int treeOriginRelX() {
		return -(this.upperPanelWidth - PANEL_WIDTH) / 2 + CONTENT_X_OFFSET;
	}

	private int boxX() {
		return upperPanelX() + CONTENT_X_OFFSET;
	}
}
