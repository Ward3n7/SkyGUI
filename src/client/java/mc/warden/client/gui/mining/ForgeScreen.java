package mc.warden.client.gui.mining;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.ServerScreen;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class ForgeScreen extends ServerScreen {
	private static final int UPPER_W = 212;
	private static final int VIEWPORT_ROWS = 6;
	private static final int FORGE_SLOTS = 7;
	private static final int FORGE_START_SLOT = 10;

	private static final int CARD_W = 182;
	private static final int CARD_H = 25;
	private static final int CARD_GAP = 2;
	private static final int CARD_PAD_Y = 2;
	private static final int BAR_H = 4;
	private static final int SCROLLBAR_W = 6;

	private static final int COLOR_GREEN = 0xFF55FF55;
	private static final int COLOR_YELLOW = 0xFFFFFF55;
	private static final int COLOR_GRAY = 0xFFAAAAAA;

	private static final Pattern TIME_TOKEN_PATTERN = Pattern.compile("(\\d+)\\s*([dhms])");

	private final SlimScrollbar scrollbar = new SlimScrollbar(false);

	public ForgeScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, VIEWPORT_ROWS, UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("the forge");
	}

	@Override
	protected void init() {
		super.init();
		this.scrollbar.setOffset(0, maxScroll());
	}

	@Override
	protected void drawUpperPanelFrame(GuiGraphicsExtractor graphics) {
		drawWideUpperPanelFrame(graphics, UPPER_W);
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int vpX = wideBoxX(UPPER_W);
		int vpY = wideBoxY();
		int vpW = wideBoxW(UPPER_W);
		int vpH = this.contentHeight;
		int maxScroll = maxScroll();
		this.scrollbar.clamp(maxScroll);
		int scrollY = this.scrollbar.offset();

		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();
		int cardX = vpX + 4;
		int startY = vpY + 1 + CARD_PAD_Y - scrollY;
		boolean inViewport = isInside(mouseX, mouseY, vpX + 1, vpY + 1, vpW - SCROLLBAR_W - 4, vpH - 2);

		graphics.enableScissor(vpX + 1, vpY + 1, vpX + vpW - SCROLLBAR_W - 3, vpY + vpH - 1);
		for (int i = 0; i < FORGE_SLOTS; i++) {
			int forgeSlot = FORGE_START_SLOT + i;
			if (forgeSlot >= total) continue;

			int cy = startY + i * (CARD_H + CARD_GAP);
			if (cy + CARD_H < vpY + 1 || cy > vpY + vpH - 1) {
				continue;
			}

			ItemStack cardHovered = renderForgeCard(graphics, forgeSlot, total, cardX, cy, mouseX, mouseY, inViewport);
			if (!cardHovered.isEmpty()) {
				hovered = cardHovered;
			}
		}
		graphics.disableScissor();

		int sbX = vpX + vpW - SCROLLBAR_W - 2;
		this.scrollbar.render(graphics, sbX, vpY + 2, SCROLLBAR_W, vpH - 4, maxScroll, vpH - 2, totalContentHeight());

		ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	private ItemStack renderForgeCard(
			GuiGraphicsExtractor graphics,
			int forgeSlot,
			int total,
			int cardX,
			int cy,
			int mouseX,
			int mouseY,
			boolean inViewport
	) {
		boolean cardHovered = inViewport && isInside(mouseX, mouseY, cardX, cy, CARD_W, CARD_H);
		GuiDrawer.drawRaisedButton(graphics, cardX, cy, CARD_W, CARD_H, cardHovered);

		int slotX = cardX + 4;
		int slotY = cy + (CARD_H - SLOT_SIZE) / 2;
		ItemStack itemHovered = renderServerSlot(graphics, forgeSlot, slotX, slotY, mouseX, mouseY);
		ItemStack slotStack = this.menu.getSlot(forgeSlot).getItem();
		ForgeInfo info = readForgeInfo(forgeSlot, total);

		int textX = slotX + SLOT_SIZE + 5;
		int textMaxW = CARD_W - (textX - cardX) - 5;

		if (!slotStack.isEmpty()) {
			float nameScale = 0.88F;
			List<FormattedCharSequence> lines = this.font.split(slotStack.getHoverName(), Math.round(textMaxW / nameScale));
			if (!lines.isEmpty()) {
				GuiDrawer.drawScaledText(graphics, this.font, lines.getFirst(), textX, cy + 3, nameScale, 0xFFFFFFFF, true);
			}
		}

		float timeScale = 0.68F;
		int timeY = cy + 12;
		int remColor = info.ready() ? COLOR_GREEN : (info.active() ? (info.fraction() >= 0.5F ? COLOR_GREEN : COLOR_YELLOW) : COLOR_GRAY);
		GuiDrawer.drawScaledText(graphics, this.font, info.remainingLabel(), textX, timeY, timeScale, remColor, true);
		if (!info.totalLabel().isEmpty()) {
			float sepX = textX + this.font.width(info.remainingLabel()) * timeScale;
			GuiDrawer.drawScaledText(graphics, this.font, " / " + info.totalLabel(), sepX, timeY, timeScale, COLOR_GRAY, true);
		}

		int barY = cy + CARD_H - BAR_H - 2;
		if (info.ready()) {
			GuiDrawer.drawScaledText(graphics, this.font, "finish!!", textX, barY - 1, 0.70F, COLOR_GREEN, true);
		} else {
			drawProgressBar(graphics, textX, barY, textMaxW, info.fraction(), info.active());
		}

		if (!inViewport) {
			return ItemStack.EMPTY;
		}
		return !itemHovered.isEmpty() ? itemHovered : (cardHovered ? info.tooltipStack() : ItemStack.EMPTY);
	}

	private void drawProgressBar(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int w,
			float fraction,
			boolean active
	) {
		graphics.fill(x, y, x + w, y + BAR_H, 0xFF1D1D20);
		graphics.outline(x, y, w, BAR_H, 0xFF45454B);
		if (!active || fraction <= 0.0F) {
			return;
		}
		int innerW = Math.max(0, w - 2);
		int fillW = Math.max(1, Math.min(innerW, Math.round(innerW * fraction)));
		int fillColor = fraction >= 0.5F ? 0xFF3E8E41 : 0xFFE0A818;
		graphics.fill(x + 1, y + 1, x + 1 + fillW, y + BAR_H - 1, fillColor);
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int vpX = boxX();
		int vpY = boxY();
		int vpW = boxW();
		int vpH = this.contentHeight;
		int maxScroll = maxScroll();

		int sbX = vpX + vpW - SCROLLBAR_W - 2;
		if (button == 0 && this.scrollbar.handleMouseDown(mx, my, sbX, vpY + 2, SCROLLBAR_W, vpH - 4, maxScroll)) {
			return true;
		}

		if (isInside(mx, my, vpX + 1, vpY + 1, vpW - SCROLLBAR_W - 4, vpH - 2)) {
			int total = getContainerSlotCount();
			int cardX = vpX + 4;
			int startY = vpY + 1 + CARD_PAD_Y - this.scrollbar.offset();
			for (int i = 0; i < FORGE_SLOTS; i++) {
				int forgeSlot = FORGE_START_SLOT + i;
				if (forgeSlot >= total) continue;
				int cy = startY + i * (CARD_H + CARD_GAP);
				if (isInside(mx, my, cardX, cy, CARD_W, CARD_H)) {
					playClickSound();
					clickServerButton(forgeSlot, button, inputType);
					return true;
				}
			}
		}

		return handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, inputType);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.scrollbar.handleMouseUp();
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (this.scrollbar.handleMouseDrag(event.y(), boxY() + 2, this.contentHeight - 4, maxScroll())) {
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (isInside(mouseX, mouseY, boxX(), boxY(), boxW(), this.contentHeight) && verticalAmount != 0) {
			int maxScroll = maxScroll();
			if (maxScroll > 0) {
				this.scrollbar.scrollBy(verticalAmount > 0 ? -14 : 14, maxScroll);
				return true;
			}
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	private int totalContentHeight() {
		return CARD_PAD_Y * 2 + FORGE_SLOTS * CARD_H + (FORGE_SLOTS - 1) * CARD_GAP;
	}

	private int maxScroll() {
		return Math.max(0, totalContentHeight() - (this.contentHeight - 2));
	}

	private int boxX() {
		return wideBoxX(UPPER_W);
	}

	private int boxY() {
		return wideBoxY();
	}

	private int boxW() {
		return wideBoxW(UPPER_W);
	}

	private ForgeInfo readForgeInfo(int forgeSlot, int total) {
		ItemStack slotStack = this.menu.getSlot(forgeSlot).getItem();
		ItemStack tooltipStack = slotStack;

		float pct = SlotItemHelper.parseLorePercent(slotStack);
		long remSeconds = extractDurationSeconds(slotStack, "remaining", "time", "left");
		long totalSeconds = extractDurationSeconds(slotStack, "duration", "total");

		int greenCount = 0;
		for (int rowOffset = 1; rowOffset <= 3; rowOffset++) {
			int paneSlot = forgeSlot + rowOffset * GRID_COLS;
			if (paneSlot >= total) continue;
			ItemStack pane = this.menu.getSlot(paneSlot).getItem();
			if (pane.isEmpty()) continue;

			String path = SlotItemHelper.itemPath(pane);
			if (path.equals("lime_stained_glass_pane") || path.equals("green_stained_glass_pane")) {
				greenCount++;
			}
			if (pct < 0.0F) {
				pct = SlotItemHelper.parseLorePercent(pane);
			}
			if (remSeconds < 0) {
				remSeconds = extractDurationSeconds(pane, "remaining", "time", "left");
			}
			if (totalSeconds < 0) {
				totalSeconds = extractDurationSeconds(pane, "duration", "total");
			}
			if (tooltipStack.isEmpty() || SlotItemHelper.isGlassPane(tooltipStack)) {
				tooltipStack = pane;
			}
		}

		boolean ready = greenCount == 3
				|| SlotItemHelper.hasLoreContaining(slotStack, "click to claim", "ready!");
		boolean locked = SlotItemHelper.hasLoreContaining(slotStack, "locked")
				|| slotStack.getHoverName().getString().toLowerCase(Locale.ROOT).contains("locked");
		boolean empty = !ready && !locked
				&& (SlotItemHelper.hasLoreContaining(slotStack, "empty", "start forging")
				|| slotStack.getHoverName().getString().toLowerCase(Locale.ROOT).contains("empty"));

		float fraction;
		if (ready) {
			fraction = 1.0F;
		} else if (pct >= 0.0F) {
			fraction = pct;
		} else if (remSeconds >= 0 && totalSeconds > 0) {
			fraction = Math.max(0.0F, Math.min(1.0F, 1.0F - (float) remSeconds / (float) totalSeconds));
		} else if (!empty && !locked) {
			fraction = Math.min(1.0F, Math.max(0.05F, greenCount / 3.0F));
		} else {
			fraction = 0.0F;
		}

		if (totalSeconds < 0 && remSeconds > 0 && fraction > 0.0F && fraction < 0.99F) {
			totalSeconds = Math.round(remSeconds / (1.0F - fraction));
		}

		String remLabel;
		if (ready) {
			remLabel = "Ready";
		} else if (remSeconds >= 0) {
			remLabel = formatShortDuration(remSeconds);
		} else if (locked) {
			remLabel = "Locked";
		} else if (empty) {
			remLabel = "Empty";
		} else {
			remLabel = Math.round(fraction * 100.0F) + "%";
		}

		String totalLabel = (!ready && !empty && !locked && totalSeconds > 0)
				? formatShortDuration(totalSeconds)
				: "";

		return new ForgeInfo(fraction, ready, !empty && !locked, remLabel, totalLabel, tooltipStack);
	}

	private static long extractDurationSeconds(ItemStack stack, String... lineKeywords) {
		if (stack.isEmpty()) return -1L;
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) return -1L;

		for (Component line : lore.lines()) {
			String lower = line.getString().trim().toLowerCase(Locale.ROOT);
			boolean matchesKeyword = false;
			for (String kw : lineKeywords) {
				if (lower.contains(kw)) {
					matchesKeyword = true;
					break;
				}
			}
			if (!matchesKeyword) continue;

			Matcher m = TIME_TOKEN_PATTERN.matcher(lower);
			long totalSec = 0L;
			boolean found = false;
			while (m.find()) {
				found = true;
				long val = Long.parseLong(m.group(1));
				switch (m.group(2)) {
					case "d" -> totalSec += val * 86400L;
					case "h" -> totalSec += val * 3600L;
					case "m" -> totalSec += val * 60L;
					case "s" -> totalSec += val;
				}
			}
			if (found) {
				return totalSec;
			}
		}
		return -1L;
	}

	private static String formatShortDuration(long seconds) {
		if (seconds <= 0) return "0s";
		long d = seconds / 86400L;
		long h = (seconds % 86400L) / 3600L;
		long m = (seconds % 3600L) / 60L;
		long s = seconds % 60L;
		if (d > 0) return d + "d " + h + "h";
		if (h > 0) return h + "h " + m + "m";
		if (m > 0) return m + "m " + s + "s";
		return s + "s";
	}

	private record ForgeInfo(
			float fraction,
			boolean ready,
			boolean active,
			String remainingLabel,
			String totalLabel,
			ItemStack tooltipStack
	) {}
}
