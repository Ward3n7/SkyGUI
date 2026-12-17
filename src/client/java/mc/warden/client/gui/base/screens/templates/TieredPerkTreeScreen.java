package mc.warden.client.gui.base.screens.templates;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public abstract class TieredPerkTreeScreen extends AdvancementTreeScreen {
	protected static final int DEFAULT_VISIBLE_TIERS = 5;
	protected static final int DEFAULT_TOTAL_TIERS = 10;

	protected static final int VIEWPORT_PAD_Y = 1;
	//22x22
	protected static final int ROW_PITCH = DEFAULT_NODE_SIZE + 4;
	protected static final int COL_PITCH = DEFAULT_NODE_SIZE + 4;
	protected static final int TIER_BADGE_SIZE = 16;
	protected static final int RAIL_PAD_X = 3;
	protected static final int RAIL_TO_TREE_GAP = 6;
	protected static final long SCROLL_COOLDOWN_MS = 120L;

	private static volatile long suppressButtonClickUntilMs = 0L;
	private long lastScrollClickMs = 0L;

	protected TieredPerkTreeScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
	}

	protected TieredPerkTreeScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title,
			int viewportRows,
			int upperWidth
	) {
		super(menu, playerInventory, title, viewportRows, upperWidth);
	}

	protected int getPageUpSlot() {
		return 8;
	}
	protected int getPageDownSlot() {
		return 53;
	}
	protected int getVisibleTiers() {
		return DEFAULT_VISIBLE_TIERS;
	}
	protected int getTotalTiers() {
		return DEFAULT_TOTAL_TIERS;
	}

	protected boolean isPerkSlot(ItemStack stack) {
		return !stack.isEmpty() && !SlotItemHelper.isFillerPane(stack);
	}

	protected boolean isLockedPerk(ItemStack stack) {
		if (stack.isEmpty()) return true;
		String path = SlotItemHelper.itemPath(stack);
		return path.equals("coal") || path.equals("coal_block");
	}

	protected boolean isGoldPerk(ItemStack stack) {
		if (stack.isEmpty()) return false;
		String path = SlotItemHelper.itemPath(stack);
		return path.equals("diamond") || path.equals("emerald_block") || path.equals("redstone_block");
	}

	protected int extractPerkLevel(ItemStack stack) {
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) {
			return 0;
		}
		for (Component line : lore.lines()) {
			String text = line.getString().trim();
			String lower = text.toLowerCase(Locale.ROOT);
			if (!lower.startsWith("level ")) {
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

	@Override
	protected List<GraphNode> buildNodes(int viewportWidth, int viewportHeight) {
		int treeLeft = RAIL_PAD_X + TIER_BADGE_SIZE + RAIL_TO_TREE_GAP;
		int visibleTiers = getVisibleTiers();
		int total = getContainerSlotCount();
		List<GraphNode> nodes = new ArrayList<>();

		for (int row = 0; row < visibleTiers; row++) {
			int ny = VIEWPORT_PAD_Y + row * ROW_PITCH;
			for (int col = 1; col <= 7; col++) {
				int slot = row * 9 + col;
				if (slot >= total) continue;
				ItemStack stack = this.menu.getSlot(slot).getItem();
				if (!isPerkSlot(stack)) continue;

				boolean locked = isLockedPerk(stack);
				NodeStyle style = isGoldPerk(stack) ? NodeStyle.GOLD : (locked ? NodeStyle.LOCKED : NodeStyle.UNLOCKED);
				String badge = "";
				if (!locked) {
					int lvl = extractPerkLevel(stack);
					if (lvl > 0) {
						badge = String.valueOf(lvl);
					}
				}
				int nx = treeLeft + (col - 1) * COL_PITCH;
				nodes.add(new GraphNode(slot, nx, ny, stack, slot, style, badge));
			}
		}
		return nodes;
	}

	@Override
	protected List<GraphEdge> buildEdges(int viewportWidth, int viewportHeight) {
		int treeLeft = RAIL_PAD_X + TIER_BADGE_SIZE + RAIL_TO_TREE_GAP;
		int visibleTiers = getVisibleTiers();
		int total = getContainerSlotCount();
		List<GraphEdge> edges = new ArrayList<>();

		for (int row = 0; row < visibleTiers; row++) {
			int cy = VIEWPORT_PAD_Y + row * ROW_PITCH + DEFAULT_NODE_SIZE / 2;
			int firstCol = -1;
			int lastCol = -1;
			boolean rowUnlocked = false;
			for (int col = 1; col <= 7; col++) {
				int slot = row * 9 + col;
				if (slot >= total) continue;
				ItemStack stack = this.menu.getSlot(slot).getItem();
				if (!isPerkSlot(stack)) continue;
				if (firstCol < 0) firstCol = col;
				lastCol = col;
				if (!isLockedPerk(stack)) rowUnlocked = true;
			}
			if (firstCol > 0 && lastCol > firstCol) {
				int x1 = treeLeft + (firstCol - 1) * COL_PITCH + DEFAULT_NODE_SIZE / 2;
				int x2 = treeLeft + (lastCol - 1) * COL_PITCH + DEFAULT_NODE_SIZE / 2;
				edges.add(new GraphEdge(x1, cy, x2, cy, rowUnlocked));
			}

			if (row < visibleTiers - 1) {
				int nextCy = VIEWPORT_PAD_Y + (row + 1) * ROW_PITCH + DEFAULT_NODE_SIZE / 2;
				for (int col = 1; col <= 7; col++) {
					int upperSlot = row * 9 + col;
					int lowerSlot = (row + 1) * 9 + col;
					if (upperSlot >= total || lowerSlot >= total) continue;
					ItemStack upper = this.menu.getSlot(upperSlot).getItem();
					ItemStack lower = this.menu.getSlot(lowerSlot).getItem();
					if (isPerkSlot(upper) && isPerkSlot(lower)) {
						int cx = treeLeft + (col - 1) * COL_PITCH + DEFAULT_NODE_SIZE / 2;
						edges.add(new GraphEdge(cx, cy, cx, nextCy, !isLockedPerk(upper) && !isLockedPerk(lower)));
					}
				}
			}
		}
		return edges;
	}

	@Override
	protected ItemStack renderViewportExtras(
			GuiGraphicsExtractor graphics,
			int vpX,
			int vpY,
			int treeAreaW,
			int innerH,
			int scrollY,
			int mouseX,
			int mouseY
	) {
		int railX = vpX + RAIL_PAD_X;
		int cx = railX + TIER_BADGE_SIZE / 2;
		int visibleTiers = getVisibleTiers();
		int totalTiers = getTotalTiers();
		int topTier = detectTopTier(visibleTiers, totalTiers);
		int total = getContainerSlotCount();

		for (int row = 0; row < visibleTiers - 1; row++) {
			int lowerSlot = (row + 1) * 9;
			if (lowerSlot >= total) continue;
			ItemStack lower = this.menu.getSlot(lowerSlot).getItem();
			if (lower.isEmpty()) continue;
			int y1 = vpY + VIEWPORT_PAD_Y + row * ROW_PITCH + DEFAULT_NODE_SIZE / 2;
			int y2 = vpY + VIEWPORT_PAD_Y + (row + 1) * ROW_PITCH + DEFAULT_NODE_SIZE / 2;
			drawTrackSegment(graphics, cx, y1, cx, y2, trackColor(paneNodeState(lower)));
		}

		ItemStack hovered = ItemStack.EMPTY;
		for (int row = 0; row < visibleTiers; row++) {
			int badgeSlot = row * 9;
			if (badgeSlot >= total) continue;
			ItemStack badgeStack = this.menu.getSlot(badgeSlot).getItem();
			if (badgeStack.isEmpty()) continue;

			int by = vpY + VIEWPORT_PAD_Y + row * ROW_PITCH + (DEFAULT_NODE_SIZE - TIER_BADGE_SIZE) / 2;
			boolean badgeHovered = isInside(mouseX, mouseY, railX, by, TIER_BADGE_SIZE, TIER_BADGE_SIZE);
			int tier = extractRowTier(row, topTier, totalTiers);
			drawTierBadge(graphics, badgeStack, tier, railX, by, badgeHovered);
			if (badgeHovered) {
				hovered = badgeStack;
			}
		}
		return hovered;
	}

	private void drawTierBadge(
			GuiGraphicsExtractor graphics,
			ItemStack badgeStack,
			int tier,
			int x,
			int y,
			boolean hovered
	) {
		if (drawCustomSprite(graphics, "tier_" + tier, x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE)) {
			if (hovered && !drawCustomSprite(graphics, "tier_hovered", x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE)) {
				graphics.outline(x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE, 0xFFFFFFFF);
			}
			return;
		}

		int state = paneNodeState(badgeStack);
		float pct = SlotItemHelper.parseLorePercent(badgeStack);
		String stateSuffix = switch (state) {
			case STATE_UNLOCKED -> "tier_unlocked";
			case STATE_IN_PROGRESS -> "tier_in_progress";
			default -> "tier_locked";
		};
		if (drawCustomSprite(graphics, stateSuffix, x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE)) {
			if (hovered && !drawCustomSprite(graphics, "tier_hovered", x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE)) {
				graphics.outline(x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE, 0xFFFFFFFF);
			}
		} else if (state == STATE_IN_PROGRESS && pct >= 0.0F) {
			graphics.fill(x, y, x + TIER_BADGE_SIZE, y + TIER_BADGE_SIZE, 0xFF2B2B2F);
			int innerH = TIER_BADGE_SIZE - 2;
			int fillH = Math.max(1, Math.min(innerH, Math.round(innerH * pct)));
			int fillTop = y + 1 + (innerH - fillH);
			graphics.fill(x + 1, fillTop, x + TIER_BADGE_SIZE - 1, y + TIER_BADGE_SIZE - 1, 0xFF3E8E41);
			graphics.fill(x + 1, fillTop, x + TIER_BADGE_SIZE - 1, fillTop + 1, 0xFFE8B828);
			graphics.outline(x, y, TIER_BADGE_SIZE, TIER_BADGE_SIZE, hovered ? 0xFFFFFFFF : 0xFFE8B828);
		} else {
			int fill = switch (state) {
				case STATE_UNLOCKED -> 0xFF344C34;
				case STATE_IN_PROGRESS -> 0xFF6B5614;
				default -> 0xFF2B2B2F;
			};
			int border = hovered ? 0xFFFFFFFF : switch (state) {
				case STATE_UNLOCKED -> 0xFF59B85C;
				case STATE_IN_PROGRESS -> 0xFFE8B828;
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

	@Override
	protected void renderScrollbar(GuiGraphicsExtractor graphics, int sbX, int sbY, int sbW, int sbH, int innerH) {
		int visibleTiers = getVisibleTiers();
		int totalTiers = getTotalTiers();
		int maxScroll = Math.max(0, totalTiers - visibleTiers);
		int topTier = detectTopTier(visibleTiers, totalTiers);
		this.scrollbar.setOffset(Math.max(0, Math.min(maxScroll, totalTiers - topTier)), maxScroll);
		this.scrollbar.render(graphics, sbX, sbY, sbW, sbH, maxScroll, visibleTiers, totalTiers);
	}

	@Override
	protected boolean onCustomScrollbarClick(double mx, double my, int sbX, int sbY, int sbW, int sbH) {
		int visibleTiers = getVisibleTiers();
		int totalTiers = getTotalTiers();
		int maxScroll = Math.max(0, totalTiers - visibleTiers);
		int topTier = detectTopTier(visibleTiers, totalTiers);
		int currentOffset = Math.max(0, Math.min(maxScroll, totalTiers - topTier));
		int targetOffset = (int) Math.round(Math.max(0.0, Math.min(1.0, (my - sbY) / sbH)) * maxScroll);
		if (targetOffset < currentOffset) {
			triggerServerScroll(true);
		} else if (targetOffset > currentOffset) {
			triggerServerScroll(false);
		}
		return true;
	}

	@Override
	protected boolean onCustomScroll(boolean scrollUp) {
		triggerServerScroll(scrollUp);
		return true;
	}

	private void triggerServerScroll(boolean scrollUp) {
		long now = System.currentTimeMillis();
		if (now - this.lastScrollClickMs < SCROLL_COOLDOWN_MS) {
			return;
		}
		int arrowSlot = scrollUp ? getPageUpSlot() : getPageDownSlot();
		if (arrowSlot < getContainerSlotCount() && this.menu.getSlot(arrowSlot).getItem().is(Items.ARROW)) {
			this.lastScrollClickMs = now;
			suppressButtonClickUntilMs = now + 600L;
			if (this.minecraft != null) {
				this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, scrollUp ? 1.15F : 0.95F, 0.09F));
			}
			clickServerButton(arrowSlot, 0, ContainerInput.PICKUP);
		}
	}

	public static boolean shouldSuppressButtonClick(SoundInstance sound) {
		if (sound == null || System.currentTimeMillis() >= suppressButtonClickUntilMs) {
			return false;
		}
		String path = sound.getIdentifier().getPath();
		if (path.contains("click") || path.contains("button")) {
			suppressButtonClickUntilMs = 0L;
			return true;
		}
		return false;
	}

	private int detectTopTier(int visibleTiers, int totalTiers) {
		int total = getContainerSlotCount();
		for (int row = 0; row < visibleTiers; row++) {
			int slot = row * 9;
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

	private int extractRowTier(int row, int topTier, int totalTiers) {
		int slot = row * 9;
		if (slot < getContainerSlotCount()) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (!stack.isEmpty()) {
				int lvl = SlotItemHelper.extractLevel(stack);
				if (lvl >= 1 && lvl <= totalTiers) {
					return lvl;
				}
			}
		}
		return Math.max(1, topTier - row);
	}
}
