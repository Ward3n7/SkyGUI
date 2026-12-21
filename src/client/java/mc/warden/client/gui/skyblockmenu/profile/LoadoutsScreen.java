package mc.warden.client.gui.skyblockmenu.profile;

import mc.warden.client.data.LoadoutStorage;
import mc.warden.client.data.LoadoutStorage.LoadoutSnapshot;
import mc.warden.client.data.ProfileCache;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.ServerScreen;
import mc.warden.client.gui.base.widgets.SideTab;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LoadoutsScreen extends ServerScreen {
	private static final int UPPER_W = 344;
	private static final int CARD_COLS = 4;
	private static final int CARD_W = 74;
	private static final int CARD_H = 104;
	private static final int CARD_GAP = 4;
	private static final int CELL = 17;
	private static final int SCROLLBAR_W = 6;

	private static final int PREV_PAGE_SLOT = 17;
	private static final int NEXT_PAGE_SLOT = 44;
	private static volatile String lastEditedLoadoutTitle = "";

	private static final int[] PREVIEW_SLOTS = {
			9,  18, 27, 36, // Col 0: HOTF, HOTM, Power Stone, Tuning
			10, 19, 28, 37, //     1: Necklace, Cloak, Belt, Gloves
			11, 20, 29, 38, //     2: Helmet, Chestplate, Leggings, Boots
			21              //     3: Pet
	};

	private final SlimScrollbar scrollbar = new SlimScrollbar(false);

	public LoadoutsScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 6, UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("loadouts") || lowerTitle.endsWith(" loadouts");
	}

	public static boolean isEditingLoadoutTitle(String lowerTitle) {
		String expected = lastEditedLoadoutTitle;
		return !expected.isEmpty() && lowerTitle.equals(expected);
	}

	@Override
	protected void setupTabs() {}
	@Override
	protected void onTabSelected(SideTab tab) {}

	@Override
	protected void containerTick() {
		super.containerTick();
		syncActiveLoadout();
	}

	@Override
	protected void drawUpperPanelFrame(GuiGraphicsExtractor graphics) {drawWideUpperPanelFrame(graphics, UPPER_W);}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		syncActiveLoadout();

		List<Integer> loadoutSlots = collectLoadoutSlots();
		int totalRows = Math.max(1, (loadoutSlots.size() + CARD_COLS - 1) / CARD_COLS);
		int maxScroll = Math.max(0, totalRows - 1);
		this.scrollbar.clamp(maxScroll);

		ItemStack hovered = ItemStack.EMPTY;
		int startIdx = this.scrollbar.offset() * CARD_COLS;
		int maxVisible = Math.clamp(loadoutSlots.size() - startIdx, 0, CARD_COLS);

		for (int i = 0; i < maxVisible; i++) {
			int serverSlot = loadoutSlots.get(startIdx + i);
			int cx = cardX(i, maxScroll > 0);
			int cy = cardY();

			ItemStack slotStack = this.menu.getSlot(serverSlot).getItem();
			String name = LoadoutStorage.cleanDisplayName(slotStack.getHoverName().getString());
			boolean locked = isLockedLoadout(slotStack);
			boolean active = !locked && isSelectedLoadout(slotStack);
			LoadoutSnapshot snapshot = locked ? null : LoadoutStorage.getByKey(loadoutKey(serverSlot, name));

			boolean cardHovered = isInside(mouseX, mouseY, cx, cy, CARD_W, CARD_H);
			GuiDrawer.drawRaisedButton(graphics, cx, cy, CARD_W, CARD_H, cardHovered || active);

			ItemStack h = locked
					? renderLockedCard(graphics, name, slotStack, cx, cy)
					: renderLoadoutCard(graphics, name, active, snapshot, cx, cy, mouseX, mouseY);
			hovered = !h.isEmpty() ? h : hovered;
		}

		this.scrollbar.render(
				graphics,
				boxX() + boxW() - SCROLLBAR_W - 2,
				boxY() + 3,
				SCROLLBAR_W,
				this.contentHeight - 6,
				maxScroll,
				1,
				totalRows
		);

		ItemStack util = renderUtilityBar(graphics, getLoadoutUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	private ItemStack renderLoadoutCard(
			GuiGraphicsExtractor graphics,
			String name,
			boolean active,
			LoadoutSnapshot snapshot,
			int cx,
			int cy,
			int mouseX,
			int mouseY
	) {
		String titleText = this.font.plainSubstrByWidth(name, Math.round((CARD_W - 8) / 0.85F));
		GuiDrawer.drawCenteredScaledText(graphics, this.font, titleText, cx + CARD_W / 2, cy + 4, 0.85F, active ? 0xFF55FF55 : 0xFFFFFFFF, true);

		ItemStack hovered = ItemStack.EMPTY;
		int gridX = cx + (CARD_W - 3 * CELL) / 2;
		int gridY = cy + 14;

		if (snapshot == null) {
			GuiDrawer.drawCenteredScaledText(graphics, this.font, "Equip", cx + CARD_W / 2, cy + 34, 0.85F, 0xFFFFCC55, true);
			GuiDrawer.drawCenteredScaledText(graphics, this.font, "loadout", cx + CARD_W / 2, cy + 44, 0.85F, 0xFFFFCC55, true);
			GuiDrawer.drawCenteredScaledText(graphics, this.font, "first", cx + CARD_W / 2, cy + 54, 0.85F, 0xFFFFCC55, true);
		} else {
			ItemStack[] items = snapshot.items();
			for (int col = 0; col < 3; col++) {
				for (int row = 0; row < 4; row++) {
					int idx = col * 4 + row;
					int sx = gridX + col * CELL;
					int sy = gridY + row * CELL;
					GuiDrawer.drawRecessedBox(graphics, sx, sy, CELL, CELL);
					ItemStack item = items[idx];
					if (item != null && !item.isEmpty() && !isGlassPane(item)) {
						GuiDrawer.drawScaledItem(graphics, item, sx + 1, sy + 1, 0.90F);
						if (isInside(mouseX, mouseY, sx, sy, CELL, CELL)) {
							hovered = item;
						}
					}
				}
			}

			int petX = gridX;
			int petY = gridY + 4 * CELL + 2;
			GuiDrawer.drawRecessedBox(graphics, petX, petY, CELL, CELL);
			ItemStack pet = items[12];
			if (pet != null && !pet.isEmpty() && !isGlassPane(pet)) {
				GuiDrawer.drawScaledItem(graphics, pet, petX + 1, petY + 1, 0.90F);
				if (isInside(mouseX, mouseY, petX, petY, CELL, CELL)) {
					hovered = pet;
				}
			}
		}

		int editX = editBtnX(cx);
		int editY = editBtnY(cy);
		boolean editHovered = isInside(mouseX, mouseY, editX, editY, editBtnW(), 16);
		GuiDrawer.drawRaisedButton(graphics, editX, editY, editBtnW(), 16, editHovered);
		GuiDrawer.drawCenteredScaledText(graphics, this.font, "Edit", editX + editBtnW() / 2, editY + 5, 0.85F, 0xFFFFFFFF, true);

		return hovered;
	}

	private ItemStack renderLockedCard(
			GuiGraphicsExtractor graphics,
			String name,
			ItemStack slotStack,
			int cx,
			int cy
	) {
		String baseName = name.replaceAll("(?i)\\s*lock(ed)?\\s*$", "").trim();
		String header = (baseName.isEmpty() ? name : baseName) + " is Locked";

		float titleScale = 0.68F;
		int titleMaxW = Math.round((CARD_W - 8) / titleScale);
		String titleText = this.font.plainSubstrByWidth(header, titleMaxW);
		GuiDrawer.drawCenteredScaledText(graphics, this.font, titleText, cx + CARD_W / 2, cy + 5, titleScale, 0xFFFF6B6B, true);

		Component rankMsg = buildRankUnlockMessage(baseName);
		float scale = 0.72F;
		int maxScaledW = Math.round((CARD_W - 10) / scale);
		int lineY = cy + 24;

		Component body = rankMsg != null
				? rankMsg
				: Component.literal("Requires Profile Upgrade to unlock").withStyle(ChatFormatting.GRAY);
		for (FormattedCharSequence wrapped : this.font.split(body, maxScaledW)) {
			if (lineY > cy + CARD_H - 9) break;
			float x = cx + (CARD_W - this.font.width(wrapped) * scale) / 2.0F;
			GuiDrawer.drawScaledText(graphics, this.font, wrapped, x, lineY, scale, 0xFFD0D0D0, true);
			lineY += 9;
		}
		return ItemStack.EMPTY;
	}

	private static Component buildRankUnlockMessage(String baseName) {
		int loadoutNum = parseTrailingInt(baseName);
		if (loadoutNum <= 4) {
			return null;
		}
		MutableComponent rankBadge;
		if (loadoutNum <= 6) {
			rankBadge = Component.literal("[VIP]").withStyle(ChatFormatting.GREEN);
		} else if (loadoutNum <= 10) {
			rankBadge = Component.literal("[VIP").withStyle(ChatFormatting.GREEN)
					.append(Component.literal("+").withStyle(ChatFormatting.GOLD))
					.append(Component.literal("]").withStyle(ChatFormatting.GREEN));
		} else if (loadoutNum <= 14) {
			rankBadge = Component.literal("[MVP]").withStyle(ChatFormatting.AQUA);
		} else {
			rankBadge = Component.literal("[MVP").withStyle(ChatFormatting.AQUA)
					.append(Component.literal("+").withStyle(ChatFormatting.RED))
					.append(Component.literal("]").withStyle(ChatFormatting.AQUA));
		}
		return rankBadge.append(Component.literal(" rank to unlock this loadout").withStyle(ChatFormatting.GRAY));
	}

	private static int parseTrailingInt(String text) {
		if (text == null || text.isEmpty()) return -1;
		int end = text.length() - 1;
		while (end >= 0 && !Character.isDigit(text.charAt(end))) {
			end--;
		}
		if (end < 0) return -1;
		int start = end;
		while (start >= 0 && Character.isDigit(text.charAt(start))) {
			start--;
		}
		try {
			return Integer.parseInt(text.substring(start + 1, end + 1));
		} catch (NumberFormatException ignored) {
			return -1;
		}
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		List<Integer> loadoutSlots = collectLoadoutSlots();
		int totalRows = Math.max(1, (loadoutSlots.size() + CARD_COLS - 1) / CARD_COLS);
		int maxScroll = Math.max(0, totalRows - 1);

		if (button == 0 && this.scrollbar.handleMouseDown(
				mx, my, boxX() + boxW() - SCROLLBAR_W - 2, boxY() + 3, SCROLLBAR_W, this.contentHeight - 6, maxScroll)) {
			return true;
		}

		int startIdx = this.scrollbar.offset() * CARD_COLS;
		int maxVisible = Math.clamp(loadoutSlots.size() - startIdx, 0, CARD_COLS);

		for (int i = 0; i < maxVisible; i++) {
			int serverSlot = loadoutSlots.get(startIdx + i);
			int cx = cardX(i, maxScroll > 0);
			int cy = cardY();
			boolean locked = isLockedLoadout(this.menu.getSlot(serverSlot).getItem());

			if (!locked && isInside(mx, my, editBtnX(cx), editBtnY(cy), editBtnW(), 16)) {
				String cleanName = LoadoutStorage.cleanDisplayName(this.menu.getSlot(serverSlot).getItem().getHoverName().getString());
				lastEditedLoadoutTitle = cleanName.trim().toLowerCase(Locale.ROOT);
				playClickSound();
				clickServerButton(serverSlot, 1, ContainerInput.PICKUP);
				return true;
			}
			if (isInside(mx, my, cx, cy, CARD_W, CARD_H)) {
				playClickSound();
				clickServerButton(serverSlot, 0, ContainerInput.PICKUP);
				return true;
			}
		}
		return handleUtilityBarClick(getLoadoutUtilitySlots(), mx, my, button, inputType);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.scrollbar.handleMouseUp();
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		List<Integer> loadoutSlots = collectLoadoutSlots();
		int totalRows = Math.max(1, (loadoutSlots.size() + CARD_COLS - 1) / CARD_COLS);
		int maxScroll = Math.max(0, totalRows - 1);
		if (this.scrollbar.handleMouseDrag(event.y(), boxY() + 3, this.contentHeight - 6, maxScroll)) {
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (isInside(mouseX, mouseY, boxX(), boxY(), boxW(), this.contentHeight)) {
			List<Integer> loadoutSlots = collectLoadoutSlots();
			int totalRows = Math.max(1, (loadoutSlots.size() + CARD_COLS - 1) / CARD_COLS);
			int maxScroll = Math.max(0, totalRows - 1);
			this.scrollbar.scrollBy(verticalAmount > 0 ? -1 : 1, maxScroll);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	private void syncActiveLoadout() {
		int total = getContainerSlotCount();
		if (total < 45) return;

		int activeSlot = -1;
		String activeName = null;
		for (int slot : collectLoadoutSlots()) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (!isLockedLoadout(stack) && isSelectedLoadout(stack)) {
				activeSlot = slot;
				activeName = stack.getHoverName().getString();
				break;
			}
		}
		if (activeSlot < 0) return;

		ItemStack[] live = new ItemStack[LoadoutStorage.SLOT_COUNT];
		boolean anyItem = false;
		for (int i = 0; i < PREVIEW_SLOTS.length; i++) {
			ItemStack s = this.menu.getSlot(PREVIEW_SLOTS[i]).getItem();
			if (!s.isEmpty() && !isGlassPane(s)) {
				live[i] = s;
				anyItem = true;
			} else {
				live[i] = ItemStack.EMPTY;
			}
		}
		if (!anyItem) return;

		LoadoutStorage.syncIfChanged(loadoutKey(activeSlot, activeName), activeName, live);
		for (int i = 0; i < 4; i++) {
			ProfileCache.setEquipment(i, live[4 + i]);
		}
		if (!live[12].isEmpty()) {
			ProfileCache.setActivePet(live[12]);
		}
	}

	private List<Integer> collectLoadoutSlots() {
		List<Integer> slots = new ArrayList<>();
		int total = getContainerSlotCount();
		for (int r = 1; r <= 4; r++) {
			for (int c = 5; c <= 7; c++) {
				int slot = r * GRID_COLS + c;
				if (slot >= total) continue;
				ItemStack stack = this.menu.getSlot(slot).getItem();
				if (!stack.isEmpty() && !isGlassPane(stack) && stack.getItem() != Items.ARROW) {
					slots.add(slot);
				}
			}
		}
		return slots;
	}

	private static boolean isLockedLoadout(ItemStack stack) {
		return stack.getItem() == Items.REDSTONE
				|| stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains("lock");
	}

	private List<Integer> getLoadoutUtilitySlots() {
		List<Integer> slots = new ArrayList<>();
		int total = getContainerSlotCount();
		if (total > PREV_PAGE_SLOT && this.menu.getSlot(PREV_PAGE_SLOT).getItem().getItem() == Items.ARROW) {
			slots.add(PREV_PAGE_SLOT);
		}
		slots.addAll(getSubMenuUtilitySlots());
		if (total > NEXT_PAGE_SLOT && this.menu.getSlot(NEXT_PAGE_SLOT).getItem().getItem() == Items.ARROW) {
			slots.add(NEXT_PAGE_SLOT);
		}
		return slots;
	}

	private String loadoutKey(int serverSlot, String rawName) {
		String rawTitle = this.title.getString().trim();
		int page = 1;
		if (rawTitle.startsWith("(") && rawTitle.contains("/")) {
			try {
				page = Integer.parseInt(rawTitle.substring(1, rawTitle.indexOf('/')).trim());
			} catch (NumberFormatException ignored) {
				page = 1;
			}
		}
		String player = (this.minecraft != null && this.minecraft.player != null)
				? LoadoutStorage.sanitizeKey(this.minecraft.player.getGameProfile().name())
				: "default";
		String nameKey = LoadoutStorage.sanitizeKey(rawName);
		return player + "_p" + page + "_s" + serverSlot + "_" + nameKey;
	}

	private static boolean isSelectedLoadout(ItemStack stack) {
		if (SlotItemHelper.hasLoreContaining(stack, "currently selected")
				|| SlotItemHelper.hasLoreContaining(stack, "currently equipped")
				|| SlotItemHelper.hasLoreContaining(stack, "selected loadout")
				|| SlotItemHelper.hasLoreContaining(stack, "already equipped")) {
			return true;
		}
		if (!stack.has(net.minecraft.core.component.DataComponents.LORE)) {
			return false;
		}
		return !SlotItemHelper.hasLoreContaining(stack, "left-click to equip")
				&& !SlotItemHelper.hasLoreContaining(stack, "click to equip");
	}

	private int boxX() {return wideBoxX(UPPER_W);}
	private int boxY() {return wideBoxY();}
	private int boxW() {return wideBoxW(UPPER_W);}

	private int cardX(int col, boolean hasScrollbar) {
		int areaW = boxW() - (hasScrollbar ? SCROLLBAR_W + 4 : 0);
		int cardsW = CARD_COLS * CARD_W + (CARD_COLS - 1) * CARD_GAP;
		int startX = centeredOrigin(boxX(), areaW, cardsW);
		return startX + col * (CARD_W + CARD_GAP);
	}

	private int cardY() {return boxY() + (this.contentHeight - CARD_H) / 2;}
	private static int editBtnX(int cardX) {return cardX + (CARD_W - 3 * CELL) / 2 + CELL + 2;}
	private static int editBtnY(int cardY) {return cardY + 14 + 4 * CELL + 2;}
	private static int editBtnW() {return 2 * CELL - 2;}
}
