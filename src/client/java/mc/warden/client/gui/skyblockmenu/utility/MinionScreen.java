package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.SkyGUI;
import mc.warden.client.gui.base.draw.GuiDrawer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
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

	public static boolean matchesTitle(String lowerTitle) {
		if (lowerTitle.contains("crafted minions")) {
			return false;
		}
		return lowerTitle.contains(" minion ") || lowerTitle.endsWith(" minion");
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		if (isNextTierPreview()) {
			return renderSubGridAndUtility(graphics, mouseX, mouseY);
		}
		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();

		for (int slot : HEADER_SLOTS) {
			if (slot >= total) continue;
			ItemStack h = renderServerButton(graphics, slot, serverSlotX(slot), serverSlotY(slot), mouseX, mouseY);
			if (!h.isEmpty()) hovered = h;
		}

		for (int i = 0; i < LEFT_UPGRADE_SLOTS.length; i++) {
			int slot = LEFT_UPGRADE_SLOTS[i];
			if (slot >= total) continue;
			ItemStack h = renderUpgradeSlot(graphics, slot, LEFT_UPGRADE_ICONS[i], serverSlotX(slot), serverSlotY(slot), mouseX, mouseY);
			if (!h.isEmpty()) hovered = h;
		}

		ItemStack storageHover = renderServerSlotGrid(graphics, STORAGE_SLOTS, mouseX, mouseY);
		if (!storageHover.isEmpty()) hovered = storageHover;

		ItemStack util = renderUtilityBar(graphics, collectValidSlots(UTILITY_SLOTS), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	private ItemStack renderUpgradeSlot(
			GuiGraphicsExtractor graphics,
			int slot,
			Identifier placeholderIcon,
			int sx,
			int sy,
			int mouseX,
			int mouseY
	) {
		GuiDrawer.drawRecessedBox(graphics, sx, sy, SLOT_SIZE, SLOT_SIZE);
		boolean hovered = isInside(mouseX, mouseY, sx + SLOT_PADDING, sy + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE);
		if (hovered) {
			GuiDrawer.drawSlotHighlightBack(graphics, sx + SLOT_PADDING, sy + SLOT_PADDING);
		}

		ItemStack stack = this.menu.getSlot(slot).getItem();
		if (!stack.isEmpty() && !isGlassPane(stack)) {
			renderContainerSlotItem(graphics, this.menu.getSlot(slot), sx + SLOT_PADDING, sy + SLOT_PADDING, mouseX, mouseY);
		} else {
			GuiDrawer.drawSlotPlaceholder(graphics, placeholderIcon, sx + SLOT_PADDING, sy + SLOT_PADDING);
		}

		if (hovered) {
			GuiDrawer.drawSlotHighlightFront(graphics, sx + SLOT_PADDING, sy + SLOT_PADDING);
			return stack;
		}
		return ItemStack.EMPTY;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		if (isNextTierPreview()) {
			return handleSubGridAndUtilityClick(mx, my, button, shiftDown);
		}
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		int total = getContainerSlotCount();

		for (int slot : HEADER_SLOTS) {
			if (slot < total && isServerButtonHit(slot, mx, my)) {
				playClickSound();
				clickServerButton(slot, button, inputType);
				return true;
			}
		}

		if (handleServerSlotGridClick(LEFT_UPGRADE_SLOTS, mx, my, button, inputType)
				|| handleServerSlotGridClick(STORAGE_SLOTS, mx, my, button, inputType)) {
			return true;
		}
		return handleUtilityBarClick(collectValidSlots(UTILITY_SLOTS), mx, my, button, inputType);
	}
}
