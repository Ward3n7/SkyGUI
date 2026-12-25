package mc.warden.client.gui.profile;

import mc.warden.client.data.ProfileCache;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;
import java.util.Set;

public class StatsEquipmentScreen extends SkyGuiScreen {
	private static final int[] EQUIPMENT_SLOTS = {10, 19, 28, 37};
	private static final int[] ARMOR_SLOTS = {11, 20, 29, 38};
	private static final int HELD_ITEM_SLOT = 2;
	private static final int PET_SLOT = 47;
	private static final Set<Integer> GEAR_SLOT_SET = Set.of(2, 10, 19, 28, 37, 11, 20, 29, 38, PET_SLOT);
	private static final ItemStack PET_PLACEHOLDER_ICON = new ItemStack(Items.BONE);
	private static final int[] OTHERS_PROFILE_SLOTS = {22, 31};

	private static final int STATS_START_ROW = 1;
	private static final int STATS_START_COL = 5;
	private static final int STATS_ROWS = 3;
	private static final int STATS_COLS = 3;

	private static final int BOX_PAD_Y = 2;
	private static final int GRID_ORIGIN_Y = CONTENT_Y_OFFSET + BOX_PAD_Y;

	private static final int[] UTILITY_SLOTS = {45, 46, 48, 49, 50, 51, 52, 53};

	private final boolean otherPlayerProfile;

	public StatsEquipmentScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 6, UTILITY_BAR_EXTRA_HEIGHT + BOX_PAD_Y * 2);
		this.otherPlayerProfile = title.getString().toLowerCase(Locale.ROOT).contains("'s profile");
	}

	@Override
	protected int boxHeight() {
		return this.contentHeight + BOX_PAD_Y * 2;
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
				ProfileCache.setEquipment(i, SlotItemHelper.isGlassPane(stack) ? ItemStack.EMPTY : stack);
			}
		}
		if (total > PET_SLOT) {
			ItemStack pet = this.menu.getSlot(PET_SLOT).getItem();
			if (!pet.isEmpty() && !SlotItemHelper.isGlassPane(pet)) {
				ProfileCache.setActivePet(pet);
			}
		}
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		if (total > HELD_ITEM_SLOT) {
			builder.placeGrid(HELD_ITEM_SLOT, gearRole(this.menu.getSlot(HELD_ITEM_SLOT).getItem()), 2, 0, CONTENT_X_OFFSET, GRID_ORIGIN_Y, SLOT_SIZE);
		}
		for (int r = 0; r < EQUIPMENT_SLOTS.length; r++) {
			int slot = EQUIPMENT_SLOTS[r];
			if (slot < total) {
				builder.placeGrid(slot, gearRole(this.menu.getSlot(slot).getItem()), 1, r + 1, CONTENT_X_OFFSET, GRID_ORIGIN_Y, SLOT_SIZE);
			}
		}
		for (int r = 0; r < ARMOR_SLOTS.length; r++) {
			int slot = ARMOR_SLOTS[r];
			if (slot < total) {
				builder.placeGrid(slot, gearRole(this.menu.getSlot(slot).getItem()), 2, r + 1, CONTENT_X_OFFSET, GRID_ORIGIN_Y, SLOT_SIZE);
			}
		}
		if (total > PET_SLOT) {
			builder.placeGrid(PET_SLOT, SlotRole.BUTTON, 2, 5, CONTENT_X_OFFSET, GRID_ORIGIN_Y, SLOT_SIZE);
		}

		for (int r = 0; r < STATS_ROWS; r++) {
			for (int c = 0; c < STATS_COLS; c++) {
				int serverSlot = (STATS_START_ROW + r) * GRID_COLS + (STATS_START_COL + c);
				if (serverSlot >= total) continue;
				ItemStack stack = this.menu.getSlot(serverSlot).getItem();
				if (!stack.isEmpty() && !SlotItemHelper.isGlassPane(stack)) {
					builder.placeGrid(serverSlot, SlotRole.BUTTON, STATS_START_COL + c, r + 1, CONTENT_X_OFFSET, GRID_ORIGIN_Y, SLOT_SIZE);
				}
			}
		}

		if (this.otherPlayerProfile) {
			int centerRelX = otherProfileButtonRelX();
			for (int r = 0; r < OTHERS_PROFILE_SLOTS.length; r++) {
				int slot = OTHERS_PROFILE_SLOTS[r];
				if (slot >= total) continue;
				ItemStack stack = this.menu.getSlot(slot).getItem();
				if (!stack.isEmpty() && !SlotItemHelper.isGlassPane(stack)) {
					builder.set(slot, SlotRole.BUTTON, centerRelX + SLOT_PADDING, GRID_ORIGIN_Y + (r + 2) * SLOT_SIZE + SLOT_PADDING, true);
				}
			}
		}

		placeUtilitySlots(builder, UTILITY_SLOTS);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int total = getContainerSlotCount();
		if (total > HELD_ITEM_SLOT) {
			drawPlaceholderIfEmptyOrGlass(graphics, HELD_ITEM_SLOT, SlotItemHelper.HELD_ITEM_PLACEHOLDER);
		}
		for (int r = 0; r < EQUIPMENT_SLOTS.length; r++) {
			if (EQUIPMENT_SLOTS[r] < total) {
				drawPlaceholderIfEmptyOrGlass(graphics, EQUIPMENT_SLOTS[r], SlotItemHelper.EQUIPMENT_PLACEHOLDERS[r]);
			}
		}
		for (int r = 0; r < ARMOR_SLOTS.length; r++) {
			if (ARMOR_SLOTS[r] < total) {
				drawPlaceholderIfEmptyOrGlass(graphics, ARMOR_SLOTS[r], SlotItemHelper.ARMOR_PLACEHOLDERS[r]);
			}
		}
		if (total > PET_SLOT) {
			ItemStack pet = this.menu.getSlot(PET_SLOT).getItem();
			if (pet.isEmpty() || SlotItemHelper.isGlassPane(pet)) {
				SlotLayout.SlotEntry entry = getCurrentLayout().entryOf(PET_SLOT);
				if (entry != null && entry.role().isVisible()) {
					GuiDrawer.drawSlotPlaceholderItem(graphics, PET_PLACEHOLDER_ICON, this.leftPos + entry.x(), this.topPos + entry.y());
				}
			}
		}
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		if (GEAR_SLOT_SET.contains(slot.index) && SlotItemHelper.isGlassPane(slot.getItem())) {
			return;
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	private SlotRole gearRole(ItemStack stack) {
		if (this.otherPlayerProfile) {
			return SlotRole.BUTTON;
		}
		if (!this.menu.getCarried().isEmpty()) {
			return SlotRole.INPUT;
		}
		return (!stack.isEmpty() && !SlotItemHelper.isGlassPane(stack)) ? SlotRole.INPUT : SlotRole.BUTTON;
	}

	private void drawPlaceholderIfEmptyOrGlass(GuiGraphicsExtractor graphics, int slotIndex, Identifier placeholder) {
		ItemStack stack = this.menu.getSlot(slotIndex).getItem();
		if (!stack.isEmpty() && !SlotItemHelper.isGlassPane(stack)) {
			return;
		}
		SlotLayout.SlotEntry entry = getCurrentLayout().entryOf(slotIndex);
		if (entry != null && entry.role().isVisible() && placeholder != null) {
			GuiDrawer.drawSlotPlaceholder(graphics, placeholder, this.leftPos + entry.x(), this.topPos + entry.y());
		}
	}

	private static int otherProfileButtonRelX() {
		int armorRight = CONTENT_X_OFFSET + 3 * SLOT_SIZE;
		int statsLeft = CONTENT_X_OFFSET + STATS_START_COL * SLOT_SIZE;
		return (armorRight + statsLeft - UTILITY_BTN_SIZE) / 2;
	}
}
