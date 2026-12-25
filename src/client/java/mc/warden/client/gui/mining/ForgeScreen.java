package mc.warden.client.gui.mining;

import mc.warden.client.data.MenuTextParsers;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;
import java.util.Locale;

public class ForgeScreen extends SkyGuiScreen {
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

	private record ForgeInfo(
			float fraction,
			boolean ready,
			boolean active,
			String remainingLabel,
			String totalLabel,
			ItemStack tooltipStack
	) {}

	private final SlimScrollbar scrollbar = new SlimScrollbar(false);

	public ForgeScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, VIEWPORT_ROWS, UTILITY_BAR_EXTRA_HEIGHT, UPPER_W);
	}

	@Override
	protected void init() {
		super.init();
		this.scrollbar.setOffset(0, maxScroll());
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int maxScroll = maxScroll();
		this.scrollbar.clamp(maxScroll);
		int scrollY = this.scrollbar.offset();
		int total = getContainerSlotCount();

		int vpTopRel = CONTENT_Y_OFFSET + 1;
		int vpBottomRel = CONTENT_Y_OFFSET + this.contentHeight - 1;
		int cardRelX = boxRelX() + 4;
		int startRelY = vpTopRel + CARD_PAD_Y - scrollY;

		for (int i = 0; i < FORGE_SLOTS; i++) {
			int forgeSlot = FORGE_START_SLOT + i;
			if (forgeSlot >= total) continue;
			int cyRel = startRelY + i * (CARD_H + CARD_GAP);
			if (cyRel + CARD_H < vpTopRel || cyRel > vpBottomRel) {
				continue;
			}
			int slotRelX = cardRelX + 4;
			int slotRelY = cyRel + (CARD_H - SLOT_SIZE) / 2;
			builder.set(forgeSlot, SlotRole.BUTTON, slotRelX + SLOT_PADDING, slotRelY + SLOT_PADDING, false);
		}

		placeBottomUtilityBar(builder);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int vpX = upperPanelX() + CONTENT_X_OFFSET;
		int vpY = this.topPos + CONTENT_Y_OFFSET;
		int vpW = upperContentWidth();
		int vpH = this.contentHeight;
		int maxScroll = maxScroll();
		this.scrollbar.clamp(maxScroll);
		int scrollY = this.scrollbar.offset();

		int total = getContainerSlotCount();
		int cardX = vpX + 4;
		int startY = vpY + 1 + CARD_PAD_Y - scrollY;
		boolean inViewport = isInside(mouseX, mouseY, vpX + 1, vpY + 1, vpW - SCROLLBAR_W - 4, vpH - 2);
		ItemStack cardHoverTooltip = ItemStack.EMPTY;

		graphics.enableScissor(vpX + 1, vpY + 1, vpX + vpW - SCROLLBAR_W - 3, vpY + vpH - 1);
		for (int i = 0; i < FORGE_SLOTS; i++) {
			int forgeSlot = FORGE_START_SLOT + i;
			if (forgeSlot >= total) continue;
			int cy = startY + i * (CARD_H + CARD_GAP);
			if (cy + CARD_H < vpY + 1 || cy > vpY + vpH - 1) {
				continue;
			}
			ItemStack hovered = drawForgeCard(graphics, forgeSlot, total, cardX, cy, mouseX, mouseY, inViewport);
			if (!hovered.isEmpty()) {
				cardHoverTooltip = hovered;
			}
		}
		graphics.disableScissor();

		renderScrollbar(graphics, activeScrollbarRegion());

		if (!cardHoverTooltip.isEmpty()) {
			graphics.setTooltipForNextFrame(this.font, cardHoverTooltip, mouseX, mouseY);
		}
	}

	@Override
	protected ScrollbarRegion activeScrollbarRegion() {
		int vpX = upperPanelX() + CONTENT_X_OFFSET;
		int vpY = this.topPos + CONTENT_Y_OFFSET;
		int vpW = upperContentWidth();
		return new ScrollbarRegion(
				this.scrollbar,
				vpX + vpW - SCROLLBAR_W - 2,
				vpY + 2,
				SCROLLBAR_W,
				this.contentHeight - 4,
				vpX,
				vpY,
				vpW,
				this.contentHeight,
				maxScroll(),
				this.contentHeight - 2,
				totalContentHeight(),
				14
		);
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		if (slot.x < 0 || slot.y < 0) {
			return;
		}
		if (slot.index >= FORGE_START_SLOT && slot.index < FORGE_START_SLOT + FORGE_SLOTS) {
			return;
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	private ItemStack drawForgeCard(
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
		GuiDrawer.drawRecessedBox(graphics, slotX, slotY, SLOT_SIZE, SLOT_SIZE);

		ItemStack slotStack = this.menu.getSlot(forgeSlot).getItem();
		if (!slotStack.isEmpty()) {
			graphics.item(slotStack, slotX + 1, slotY + 1);
			graphics.itemDecorations(this.font, slotStack, slotX + 1, slotY + 1);
		}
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

		boolean iconHovered = isInside(mouseX, mouseY, slotX, slotY, SLOT_SIZE, SLOT_SIZE);
		if (cardHovered && !iconHovered) {
			return info.tooltipStack();
		}
		return ItemStack.EMPTY;
	}

	private void drawProgressBar(GuiGraphicsExtractor graphics, int x, int y, int w, float fraction, boolean active) {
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
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		int vpX = upperPanelX() + CONTENT_X_OFFSET;
		int vpY = this.topPos + CONTENT_Y_OFFSET;
		int vpW = upperContentWidth();
		int vpH = this.contentHeight;

		if (isInside(event.x(), event.y(), vpX + 1, vpY + 1, vpW - SCROLLBAR_W - 4, vpH - 2)) {
			int total = getContainerSlotCount();
			int cardX = vpX + 4;
			int startY = vpY + 1 + CARD_PAD_Y - this.scrollbar.offset();
			ContainerInput inputType = event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
			for (int i = 0; i < FORGE_SLOTS; i++) {
				int forgeSlot = FORGE_START_SLOT + i;
				if (forgeSlot >= total) continue;
				int cy = startY + i * (CARD_H + CARD_GAP);
				if (isInside(event.x(), event.y(), cardX, cy, CARD_W, CARD_H)) {
					playClickSound();
					clickSlotSafely(forgeSlot, event.button(), inputType);
					return true;
				}
			}
		}
		return false;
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
			if (pct < 0.0F) pct = SlotItemHelper.parseLorePercent(pane);
			if (remSeconds < 0) remSeconds = extractDurationSeconds(pane, "remaining", "time", "left");
			if (totalSeconds < 0) totalSeconds = extractDurationSeconds(pane, "duration", "total");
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

		float fraction = resolveForgeFraction(ready, locked, empty, pct, remSeconds, totalSeconds, greenCount);
		if (totalSeconds < 0 && remSeconds > 0 && fraction > 0.0F && fraction < 0.99F) {
			totalSeconds = Math.round(remSeconds / (1.0F - fraction));
		}

		String remLabel = formatRemainingLabel(ready, locked, empty, remSeconds, fraction);
		String totalLabel = (!ready && !empty && !locked && totalSeconds > 0)
				? formatShortDuration(totalSeconds)
				: "";

		return new ForgeInfo(fraction, ready, !empty && !locked, remLabel, totalLabel, tooltipStack);
	}

	private static float resolveForgeFraction(
			boolean ready, boolean locked, boolean empty, float pct, long remSeconds, long totalSeconds, int greenCount) {
		if (ready) return 1.0F;
		if (pct >= 0.0F) return pct;
		if (remSeconds >= 0 && totalSeconds > 0) {
			return Math.max(0.0F, Math.min(1.0F, 1.0F - (float) remSeconds / (float) totalSeconds));
		}
		if (!empty && !locked) {
			return Math.min(1.0F, Math.max(0.05F, greenCount / 3.0F));
		}
		return 0.0F;
	}

	private static String formatRemainingLabel(
			boolean ready, boolean locked, boolean empty, long remSeconds, float fraction) {
		if (ready) return "Ready";
		if (remSeconds >= 0) return formatShortDuration(remSeconds);
		if (locked) return "Locked";
		if (empty) return "Empty";
		return Math.round(fraction * 100.0F) + "%";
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

			long parsed = MenuTextParsers.parseDurationSeconds(lower);
			if (parsed >= 0L) {
				return parsed;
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

	private int totalContentHeight() {
		return CARD_PAD_Y * 2 + FORGE_SLOTS * CARD_H + (FORGE_SLOTS - 1) * CARD_GAP;
	}

	private int maxScroll() {
		return Math.max(0, totalContentHeight() - (this.contentHeight - 2));
	}

	private int boxRelX() {
		return -(this.upperPanelWidth - PANEL_WIDTH) / 2 + CONTENT_X_OFFSET;
	}
}
