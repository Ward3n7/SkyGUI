package mc.warden.client.gui.skyblockmenu.profile;

import mc.warden.client.data.ProfileCache;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.ServerScreen;
import mc.warden.client.gui.base.widgets.SideTab;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;


public class StatsEquipmentScreen extends ServerScreen {
	private static final int EQUIPMENT_COL = 2;
	private static final int ARMOR_COL = 3;
	private static final int[] EQUIPMENT_SLOTS = {10, 19, 28, 37};
	private static final int[] ARMOR_SLOTS = {11, 20, 29, 38};
	private static final int HELD_ITEM_SLOT = 2;
	private static final int[] OTHERS_PROFILE_SLOTS = {22, 31};
	private static final int OTHER_PROFILE_COL = 4;

	private static final Identifier HELD_ITEM_PLACEHOLDER = SlotItemHelper.HELD_ITEM_PLACEHOLDER;
	private static final Identifier[] ARMOR_PLACEHOLDERS = SlotItemHelper.ARMOR_PLACEHOLDERS;
	private static final Identifier[] EQUIPMENT_PLACEHOLDERS = SlotItemHelper.EQUIPMENT_PLACEHOLDERS;

	private static final int STATS_START_ROW = 1;
	private static final int STATS_START_COL = 5;
	private static final int STATS_ROWS = 3;
	private static final int STATS_COLS = 3;

	private static final int[] UTILITY_SLOTS = {47, 48, 50, 51, 52};

	private final boolean otherPlayerProfile;

	public StatsEquipmentScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
		this.otherPlayerProfile = title.getString().toLowerCase(Locale.ROOT).contains("'s profile");
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.contains("stats & equipment")
				|| lowerTitle.contains("your skyblock profile") || lowerTitle.contains("'s profile");
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		syncProfileCache();
	}

	private void syncProfileCache() {
		if (this.otherPlayerProfile) {
			return;
		}
		int total = getContainerSlotCount();
		for (int i = 0; i < EQUIPMENT_SLOTS.length; i++) {
			int slot = EQUIPMENT_SLOTS[i];
			if (slot < total) {
				ItemStack stack = this.menu.getSlot(slot).getItem();
				ProfileCache.setEquipment(i, isGlassPane(stack) ? ItemStack.EMPTY : stack);
			}
		}
		if (47 < total) {
			ItemStack pet = this.menu.getSlot(47).getItem();
			if (!pet.isEmpty() && !isGlassPane(pet)) {
				ProfileCache.setActivePet(pet);
			}
		}
	}

	@Override
	protected void setupTabs() {}
	@Override
	protected void onTabSelected(SideTab tab) {}

	@Override
	protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
		graphics.text(this.font, this.title, this.panelX + 8, this.panelY + 5, HEADER_TEXT_COLOR, false);
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;

		if (getContainerSlotCount() > HELD_ITEM_SLOT) {
			ItemStack stack = renderServerSlot(
					graphics,
					HELD_ITEM_SLOT,
					gridSlotX(ARMOR_COL),
					gridSlotY(1),
					mouseX,
					mouseY,
					HELD_ITEM_PLACEHOLDER
			);
			if (!stack.isEmpty()) hovered = stack;
		}

		for (int r = 0; r < EQUIPMENT_SLOTS.length; r++) {
			ItemStack stack = renderServerSlot(
					graphics,
					EQUIPMENT_SLOTS[r],
					gridSlotX(EQUIPMENT_COL),
					gridSlotY(r + 2),
					mouseX,
					mouseY,
					EQUIPMENT_PLACEHOLDERS[r]
			);
			if (!stack.isEmpty()) hovered = stack;
		}

		for (int r = 0; r < ARMOR_SLOTS.length; r++) {
			ItemStack stack = renderServerSlot(
					graphics,
					ARMOR_SLOTS[r],
					gridSlotX(ARMOR_COL),
					gridSlotY(r + 2),
					mouseX,
					mouseY,
					ARMOR_PLACEHOLDERS[r]
			);
			if (!stack.isEmpty()) hovered = stack;
		}

		for (int r = 0; r < STATS_ROWS; r++) {
			for (int c = 0; c < STATS_COLS; c++) {
				int serverSlot = (STATS_START_ROW + r) * GRID_COLS + (STATS_START_COL + c);
				if (serverSlot >= getContainerSlotCount()) continue;
				ItemStack s = this.menu.getSlot(serverSlot).getItem();
				if (s.isEmpty() || isGlassPane(s)) continue;
				ItemStack stack = renderServerButton(
						graphics,
						serverSlot,
						gridSlotX(6 + c),
						gridSlotY(r + 2),
						mouseX,
						mouseY
				);
				if (!stack.isEmpty()) hovered = stack;
			}
		}

		if (this.otherPlayerProfile) {
			int total = getContainerSlotCount();
			int centerX = otherProfileButtonX();
			for (int r = 0; r < OTHERS_PROFILE_SLOTS.length; r++) {
				int slot = OTHERS_PROFILE_SLOTS[r];
				if (slot >= total) continue;
				ItemStack s = this.menu.getSlot(slot).getItem();
				if (s.isEmpty() || isGlassPane(s)) continue;
				ItemStack stack = renderServerButton(
						graphics,
						slot,
						centerX,
						gridSlotY(r + 3),
						mouseX,
						mouseY
				);
				if (!stack.isEmpty()) hovered = stack;
			}
		}

		ItemStack util = renderUtilityBar(graphics, collectValidSlots(UTILITY_SLOTS), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;

		if (getContainerSlotCount() > HELD_ITEM_SLOT
				&& clickSlotIfInside(HELD_ITEM_SLOT, gridSlotX(ARMOR_COL), gridSlotY(1), mx, my, button, inputType, false)) {
			return true;
		}

		for (int r = 0; r < EQUIPMENT_SLOTS.length; r++) {
			if (clickSlotIfInside(EQUIPMENT_SLOTS[r], gridSlotX(EQUIPMENT_COL), gridSlotY(r + 2), mx, my, button, inputType, false)) {
				return true;
			}
		}

		for (int r = 0; r < ARMOR_SLOTS.length; r++) {
			if (clickSlotIfInside(ARMOR_SLOTS[r], gridSlotX(ARMOR_COL), gridSlotY(r + 2), mx, my, button, inputType, false)) {
				return true;
			}
		}

		for (int r = 0; r < STATS_ROWS; r++) {
			for (int c = 0; c < STATS_COLS; c++) {
				int serverSlot = (STATS_START_ROW + r) * GRID_COLS + (STATS_START_COL + c);
				if (serverSlot >= getContainerSlotCount()) continue;
				ItemStack s = this.menu.getSlot(serverSlot).getItem();
				if (s.isEmpty() || isGlassPane(s)) continue;
				if (clickSlotIfInside(serverSlot, gridSlotX(6 + c), gridSlotY(r + 2), mx, my, button, inputType, true)) {
					return true;
				}
			}
		}

		if (this.otherPlayerProfile) {
			int total = getContainerSlotCount();
			int centerX = otherProfileButtonX();
			for (int r = 0; r < OTHERS_PROFILE_SLOTS.length; r++) {
				int slot = OTHERS_PROFILE_SLOTS[r];
				if (slot < total && clickSlotIfInside(slot, centerX, gridSlotY(r + 3), mx, my, button, inputType, true)) {
					return true;
				}
			}
		}

		return handleUtilityBarClick(collectValidSlots(UTILITY_SLOTS), mx, my, button, inputType);
	}

	private int otherProfileButtonX() {
		return (gridSlotX(ARMOR_COL) + SLOT_SIZE + gridSlotX(6) - UTILITY_BTN_SIZE) / 2;
	}

	private boolean clickSlotIfInside(
			int serverSlot,
			int sx,
			int sy,
			double mx,
			double my,
			int button,
			ContainerInput inputType,
			boolean asButton
	) {
		if (!isInside(mx, my, sx, sy, SLOT_SIZE, SLOT_SIZE)) {
			return false;
		}
		if (asButton) {
			playClickSound();
			clickServerButton(serverSlot, button, inputType);
		} else {
			if (getCarriedStack().isEmpty()) {
				clickServerButton(serverSlot, button, inputType);
			} else {
				clickContainerSlot(serverSlot, button, inputType);
			}
		}
		return true;
	}
}
