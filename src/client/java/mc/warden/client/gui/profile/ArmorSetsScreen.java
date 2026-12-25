package mc.warden.client.gui.profile;

import mc.warden.client.data.ProfileCache;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public class ArmorSetsScreen extends SkyGuiScreen {
	private static final int GEAR_SLOT_COUNT = 36;
	private static final int TOGGLE_ROW_END = 45;
	private static final int SWITCH_W = 16;
	private static final int SWITCH_H = 10;

	public ArmorSetsScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (isArmorTitle()) {
			return;
		}
		int total = getContainerSlotCount();
		for (int col = 0; col < GRID_COLS; col++) {
			int toggleSlot = GEAR_SLOT_COUNT + col;
			if (toggleSlot >= total) break;
			ItemStack toggle = this.menu.getSlot(toggleSlot).getItem();
			if (!toggle.isEmpty() && SlotItemHelper.itemPath(toggle).equals("lime_dye")) {
				for (int row = 0; row < 4; row++) {
					int gearSlot = row * GRID_COLS + col;
					if (gearSlot < total) {
						ItemStack gear = this.menu.getSlot(gearSlot).getItem();
						ProfileCache.setEquipment(row, (gear.isEmpty() || SlotItemHelper.isGlassPane(gear)) ? ItemStack.EMPTY : gear);
					}
				}
				break;
			}
		}
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int gearLimit = Math.min(GEAR_SLOT_COUNT, total);

		for (int slot = 0; slot < gearLimit; slot++) {
			builder.placeGrid(
					slot,
					inputOrButtonForStack(this.menu.getSlot(slot).getItem()),
					slot % GRID_COLS,
					slot / GRID_COLS,
					CONTENT_X_OFFSET,
					CONTENT_Y_OFFSET,
					SLOT_SIZE
			);
		}

		int toggleLimit = Math.min(TOGGLE_ROW_END, total);
		for (int slot = GEAR_SLOT_COUNT; slot < toggleLimit; slot++) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (!stack.isEmpty() && !SlotItemHelper.isGlassPane(stack)) {
				int col = slot % GRID_COLS;
				builder.set(
						slot,
						SlotRole.BUTTON,
						CONTENT_X_OFFSET + col * SLOT_SIZE + SLOT_PADDING,
						CONTENT_Y_OFFSET + 4 * SLOT_SIZE + SLOT_PADDING,
						false
				);
			}
		}

		placeBottomUtilityBar(builder);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int total = getContainerSlotCount();
		Identifier[] placeholders = isArmorTitle()
				? SlotItemHelper.ARMOR_PLACEHOLDERS
				: SlotItemHelper.EQUIPMENT_PLACEHOLDERS;

		int gearLimit = Math.min(GEAR_SLOT_COUNT, total);
		for (int slot = 0; slot < gearLimit; slot++) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty() || SlotItemHelper.isGlassPane(stack)) {
				int row = slot / GRID_COLS;
				Identifier icon = row < placeholders.length ? placeholders[row] : null;
				if (icon != null) {
					SlotLayout.SlotEntry entry = getCurrentLayout().entryOf(slot);
					if (entry != null && entry.role().isVisible()) {
						GuiDrawer.drawSlotPlaceholder(graphics, icon, this.leftPos + entry.x(), this.topPos + entry.y());
					}
				}
			}
		}

		int toggleLimit = Math.min(TOGGLE_ROW_END, total);
		for (int slot = GEAR_SLOT_COUNT; slot < toggleLimit; slot++) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty() || SlotItemHelper.isGlassPane(stack)) continue;
			SlotLayout.SlotEntry entry = getCurrentLayout().entryOf(slot);
			if (entry == null || !entry.role().isVisible()) continue;

			String path = SlotItemHelper.itemPath(stack);
			boolean on = path.equals("lime_dye");
			boolean locked = path.equals("red_dye");

			int sx = this.leftPos + entry.x() - SLOT_PADDING + (SLOT_SIZE - SWITCH_W) / 2;
			int sy = this.topPos + entry.y() - SLOT_PADDING + (SLOT_SIZE - SWITCH_H) / 2;
			boolean hovered = isInside(mouseX, mouseY, sx, sy, SWITCH_W, SWITCH_H);
			GuiDrawer.drawToggleSwitch(graphics, sx, sy, SWITCH_W, SWITCH_H, on, locked, hovered);
		}
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		if (slot.index >= 0 && slot.index < GEAR_SLOT_COUNT && SlotItemHelper.isGlassPane(slot.getItem())) {
			return;
		}
		if (slot.index >= GEAR_SLOT_COUNT && slot.index < TOGGLE_ROW_END) {
			return;
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		playClickIfSlotRangeHit(event.x(), event.y(), GEAR_SLOT_COUNT, TOGGLE_ROW_END);
		return false;
	}

	private boolean isArmorTitle() {
		return this.title.getString().toLowerCase(Locale.ROOT).contains("armor");
	}
}
