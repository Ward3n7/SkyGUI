package mc.warden.client.gui.skyblockmenu.utility;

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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EnchantItemScreen extends SkyGuiScreen {
	private static final int ITEM_SLOT = 19;
	private static final int INFO_SLOT = 28;
	private static final int PREV_PAGE_SLOT = 17;
	private static final int NEXT_PAGE_SLOT = 35;
	private static final int[] ENCHANT_GRID_SLOTS = {
			12, 13, 14, 15, 16,
			21, 22, 23, 24, 25,
			30, 31, 32, 33, 34
	};
	private static final int[] UTILITY_SLOTS = {PREV_PAGE_SLOT, 45, 48, 49, 50, 51, NEXT_PAGE_SLOT};

	private static final int VIEWPORT_ROWS = 6;
	private static final int LEFT_COL_X_OFFSET = 19;
	private static final int LEFT_COL_GAP = 6;
	private static final int CARDS_X_OFFSET = 44;
	private static final int CARD_W = 114;
	private static final int CARD_H = 18;
	private static final int CARD_GAP = 2;
	private static final int CARD_PAD_Y = 2;
	private static final int SCROLLBAR_W = 6;

	private static final int COLOR_XP_GREEN = 0xFF80FF20;
	private static final int COLOR_APPLIED = 0xFF55FF55;
	private static final int COLOR_LOCKED = 0xFFFF5555;
	private static final int COLOR_AVAILABLE = 0xFFAAAAAA;

	private static final Pattern XP_LEVEL_PATTERN = Pattern.compile("(\\d+)\\s*(?:exp|xp)?\\s*levels?");

	private record EnchantMeta(String status, int statusColor, String xpLabel) {}

	private final SlimScrollbar scrollbar = new SlimScrollbar(false);

	public EnchantItemScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, VIEWPORT_ROWS, UTILITY_BAR_EXTRA_HEIGHT);
	}

	@Override
	protected void init() {
		super.init();
		this.scrollbar.setOffset(0, maxScroll(collectEnchantSlots().size()));
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int topRelY = leftColTopRelY();

		if (ITEM_SLOT < total) {
			builder.set(ITEM_SLOT, SlotRole.BUTTON, LEFT_COL_X_OFFSET + SLOT_PADDING, topRelY + SLOT_PADDING, true);
		}
		if (INFO_SLOT < total) {
			builder.set(INFO_SLOT, SlotRole.BUTTON, LEFT_COL_X_OFFSET, topRelY + SLOT_SIZE + LEFT_COL_GAP + SLOT_PADDING, false);
		}

		placeUtilitySlots(builder, UTILITY_SLOTS);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int total = getContainerSlotCount();
		if (INFO_SLOT < total) {
			int bx = this.leftPos + LEFT_COL_X_OFFSET - 1;
			int by = this.topPos + leftColTopRelY() + SLOT_SIZE + LEFT_COL_GAP;
			GuiDrawer.drawRaisedButton(graphics, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE, isInside(mouseX, mouseY, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE));
		}

		List<Integer> enchantSlots = collectEnchantSlots();
		int vpX = this.leftPos + CARDS_X_OFFSET;
		int vpY = this.topPos + CONTENT_Y_OFFSET + 1;
		int vpH = this.contentHeight - 2;
		int maxScroll = maxScroll(enchantSlots.size());
		this.scrollbar.clamp(maxScroll);
		int scrollY = this.scrollbar.offset();

		boolean inViewport = isInside(mouseX, mouseY, vpX, vpY, CARD_W, vpH);
		ItemStack cardHovered = ItemStack.EMPTY;
		graphics.enableScissor(vpX, vpY, vpX + CARD_W, vpY + vpH);
		if (enchantSlots.isEmpty()) {
			GuiDrawer.drawCenteredScaledText(
					graphics,
					this.font,
					"Place an item",
					vpX + CARD_W / 2,
					vpY + vpH / 2 - 4,
					0.80F,
					COLOR_AVAILABLE,
					true
			);
		} else {
			for (int i = 0; i < enchantSlots.size(); i++) {
				int cy = vpY + CARD_PAD_Y + i * (CARD_H + CARD_GAP) - scrollY;
				if (cy + CARD_H < vpY || cy > vpY + vpH) continue;
				ItemStack h = drawEnchantCard(graphics, enchantSlots.get(i), vpX, cy, mouseX, mouseY, inViewport);
				if (!h.isEmpty()) {
					cardHovered = h;
				}
			}
		}
		graphics.disableScissor();

		int sbX = vpX + CARD_W + 3;
		this.scrollbar.render(graphics, sbX, vpY + 1, SCROLLBAR_W, vpH - 2, maxScroll, vpH, totalContentHeight(enchantSlots.size()));

		if (!cardHovered.isEmpty()) {
			graphics.setTooltipForNextFrame(this.font, cardHovered, mouseX, mouseY);
		}
	}

	private ItemStack drawEnchantCard(
			GuiGraphicsExtractor graphics,
			int slot,
			int cardX,
			int cy,
			int mouseX,
			int mouseY,
			boolean inViewport
	) {
		boolean hovered = inViewport && isInside(mouseX, mouseY, cardX, cy, CARD_W, CARD_H);
		GuiDrawer.drawRaisedButton(graphics, cardX, cy, CARD_W, CARD_H, hovered);

		ItemStack stack = this.menu.getSlot(slot).getItem();
		graphics.item(stack, cardX + 2, cy + 1);
		graphics.itemDecorations(this.font, stack, cardX + 2, cy + 1);
		EnchantMeta meta = parseEnchantMeta(stack);

		float xpScale = 0.70F;
		int xpW = meta.xpLabel().isEmpty() ? 0 : Math.round(this.font.width(meta.xpLabel()) * xpScale) + 4;
		int textX = cardX + 20;
		int nameMaxW = CARD_W - 23 - xpW;
		float nameScale = 0.76F;
		List<FormattedCharSequence> lines = this.font.split(stack.getHoverName(), Math.max(20, Math.round(nameMaxW / nameScale)));
		if (!lines.isEmpty()) {
			GuiDrawer.drawScaledText(graphics, this.font, lines.getFirst(), textX, cy + 2, nameScale, 0xFFFFFFFF, true);
		}

		if (!meta.status().isEmpty()) {
			String clipped = this.font.plainSubstrByWidth(meta.status(), Math.max(20, Math.round(nameMaxW / 0.60F)));
			GuiDrawer.drawScaledText(graphics, this.font, clipped, textX, cy + 10, 0.60F, meta.statusColor(), true);
		}

		if (!meta.xpLabel().isEmpty()) {
			int xpX = cardX + CARD_W - 4 - Math.round(this.font.width(meta.xpLabel()) * xpScale);
			int xpY = cy + (CARD_H - 6) / 2;
			GuiDrawer.drawScaledText(graphics, this.font, meta.xpLabel(), xpX, xpY, xpScale, COLOR_XP_GREEN, true);
		}

		return hovered ? stack : ItemStack.EMPTY;
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		int total = getContainerSlotCount();
		if (INFO_SLOT < total) {
			int bx = this.leftPos + LEFT_COL_X_OFFSET - 1;
			int by = this.topPos + leftColTopRelY() + SLOT_SIZE + LEFT_COL_GAP;
			if (isInside(event.x(), event.y(), bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
				playClickSound();
				return false;
			}
		}

		List<Integer> enchantSlots = collectEnchantSlots();
		int vpX = this.leftPos + CARDS_X_OFFSET;
		int vpY = this.topPos + CONTENT_Y_OFFSET + 1;
		int vpH = this.contentHeight - 2;
		int sbX = vpX + CARD_W + 3;
		int maxScroll = maxScroll(enchantSlots.size());

		if (event.button() == 0 && this.scrollbar.handleMouseDown(event.x(), event.y(), sbX, vpY + 1, SCROLLBAR_W, vpH - 2, maxScroll)) {
			return true;
		}

		if (isInside(event.x(), event.y(), vpX, vpY, CARD_W, vpH)) {
			int scrollY = this.scrollbar.offset();
			ContainerInput inputType = event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
			for (int i = 0; i < enchantSlots.size(); i++) {
				int cy = vpY + CARD_PAD_Y + i * (CARD_H + CARD_GAP) - scrollY;
				if (isInside(event.x(), event.y(), vpX, cy, CARD_W, CARD_H)) {
					playClickSound();
					clickHiddenButtonSlot(enchantSlots.get(i), event.button(), inputType);
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.scrollbar.handleMouseUp();
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		int vpY = this.topPos + CONTENT_Y_OFFSET + 1;
		int vpH = this.contentHeight - 2;
		if (this.scrollbar.handleMouseDrag(event.y(), vpY + 1, vpH - 2, maxScroll(collectEnchantSlots().size()))) {
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		int vpX = this.leftPos + CARDS_X_OFFSET;
		int vpY = this.topPos + CONTENT_Y_OFFSET + 1;
		int vpH = this.contentHeight - 2;
		if (isInside(mouseX, mouseY, vpX, vpY, CARD_W + 3 + SCROLLBAR_W, vpH) && verticalAmount != 0) {
			int maxScroll = maxScroll(collectEnchantSlots().size());
			if (maxScroll > 0) {
				this.scrollbar.scrollBy(verticalAmount > 0 ? -12 : 12, maxScroll);
				return true;
			}
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	private int leftColTopRelY() {
		int colHeight = SLOT_SIZE + LEFT_COL_GAP + UTILITY_BTN_SIZE;
		return CONTENT_Y_OFFSET + (this.contentHeight - colHeight) / 2;
	}

	private List<Integer> collectEnchantSlots() {
		int total = getContainerSlotCount();
		List<Integer> slots = new ArrayList<>();
		for (int slot : ENCHANT_GRID_SLOTS) {
			if (slot >= total) continue;
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (!stack.isEmpty() && !SlotItemHelper.isGlassPane(stack)) {
				slots.add(slot);
			}
		}
		return slots;
	}

	private int totalContentHeight(int count) {
		if (count <= 0) return 0;
		return CARD_PAD_Y * 2 + count * CARD_H + (count - 1) * CARD_GAP;
	}

	private int maxScroll(int count) {
		return Math.max(0, totalContentHeight(count) - (this.contentHeight - 2));
	}

	private static EnchantMeta parseEnchantMeta(ItemStack stack) {
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) {
			return new EnchantMeta("Available", COLOR_AVAILABLE, "");
		}
		String status = "Available";
		int statusColor = COLOR_AVAILABLE;
		String xpLabel = "";

		for (Component line : lore.lines()) {
			String text = line.getString().trim();
			String lower = text.toLowerCase(Locale.ROOT);

			if (xpLabel.isEmpty()) {
				Matcher m = XP_LEVEL_PATTERN.matcher(lower);
				if (m.find()) {
					xpLabel = m.group(1) + " XP";
				}
			}

			if (text.contains("✔") || text.contains("✓")
					|| lower.contains("present") || lower.contains("already applied") || lower.equals("applied")) {
				String clean = text.replace("✔", "").replace("✓", "").trim();
				status = clean.isEmpty() ? "Applied" : clean;
				statusColor = COLOR_APPLIED;
			} else if (text.contains("✘") || text.contains("✗") || text.contains("✖")) {
				status = "Not Applied";
				statusColor = COLOR_LOCKED;
			} else if (lower.contains("conflicts")) {
				status = "Conflicts";
				statusColor = COLOR_LOCKED;
			} else if (lower.contains("requires enchanting") || lower.contains("enchanting skill")) {
				status = text;
				statusColor = COLOR_LOCKED;
			}
		}
		return new EnchantMeta(status, statusColor, xpLabel);
	}
}
