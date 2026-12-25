package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.SkyGUI;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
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
import net.minecraft.world.item.Items;

public class MinionScreen extends MinionSubScreen {
	private static final int[] LEFT_UPGRADE_SLOTS = {10, 19, 28, 37, 46};
	private static final Identifier[] LEFT_UPGRADE_ICONS = {
			SkyGUI.id("container/slot/minion_skin"),
			SkyGUI.id("container/slot/minion_fuel"),
			SkyGUI.id("container/slot/minion_shipping"),
			SkyGUI.id("container/slot/minion_upgrade"),
			SkyGUI.id("container/slot/minion_upgrade")
	};
	private static final int[] HEADER_SLOTS = {3, 4, 5};
	private static final int[] STORAGE_SLOTS = {
			21, 22, 23, 24, 25,
			30, 31, 32, 33, 34,
			39, 40, 41, 42, 43
	};
	private static final int[] UTILITY_SLOTS = {48, 50, 53};

	public MinionScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 6);
	}

	private boolean isNextTierPreview() {
		return getContainerSlotCount() >= 50 && this.menu.getSlot(49).getItem().is(Items.BARRIER);
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		if (isNextTierPreview()) {
			layoutSubGridAndUtility(builder);
			return;
		}
		int total = getContainerSlotCount();

		for (int slot : HEADER_SLOTS) {
			if (slot < total) {
				builder.set(slot, SlotRole.BUTTON, CONTENT_X_OFFSET + (slot % GRID_COLS) * SLOT_SIZE + SLOT_PADDING, CONTENT_Y_OFFSET + (slot / GRID_COLS) * SLOT_SIZE + SLOT_PADDING, false);
			}
		}

		for (int slot : LEFT_UPGRADE_SLOTS) {
			if (slot >= total) continue;
			builder.placeGrid(slot, inputOrButtonForStack(this.menu.getSlot(slot).getItem()), slot % GRID_COLS, slot / GRID_COLS, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
		}

		for (int slot : STORAGE_SLOTS) {
			if (slot >= total) continue;
			builder.placeGrid(slot, inputOrButtonForStack(this.menu.getSlot(slot).getItem()), slot % GRID_COLS, slot / GRID_COLS, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
		}

		placeUtilitySlots(builder, UTILITY_SLOTS);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		if (isNextTierPreview()) {
			return;
		}
		int total = getContainerSlotCount();

		for (int slot : HEADER_SLOTS) {
			if (slot < total) {
				drawRaisedButtonForSlot(graphics, mouseX, mouseY, slot);
			}
		}

		for (int i = 0; i < LEFT_UPGRADE_SLOTS.length; i++) {
			int slot = LEFT_UPGRADE_SLOTS[i];
			if (slot >= total) continue;
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty() || SlotItemHelper.isGlassPane(stack)) {
				SlotLayout.SlotEntry entry = getCurrentLayout().entryOf(slot);
				if (entry != null && entry.role().isVisible()) {
					GuiDrawer.drawSlotPlaceholder(graphics, LEFT_UPGRADE_ICONS[i], this.leftPos + entry.x(), this.topPos + entry.y());
				}
			}
		}
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		if (!isNextTierPreview()) {
			for (int upgradeSlot : LEFT_UPGRADE_SLOTS) {
				if (slot.index == upgradeSlot && SlotItemHelper.isGlassPane(slot.getItem())) {
					return;
				}
			}
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		if (!isNextTierPreview()) {
			int total = getContainerSlotCount();
			for (int slot : HEADER_SLOTS) {
				if (slot < total && isSlotEntryHit(event.x(), event.y(), slot)) {
					playClickSound();
					return false;
				}
			}
		}
		return false;
	}
}
