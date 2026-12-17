package mc.warden.client.gui.skyblockmenu.profile;

import mc.warden.client.data.ProfileCache;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.ServerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;


public class ArmorSetsScreen extends ServerScreen {
	private static final int GEAR_SLOT_COUNT = 36;
	private static final int TOGGLE_ROW_END = 45;
	private static final int SWITCH_W = 16;
	private static final int SWITCH_H = 10;

	public ArmorSetsScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.contains("armor sets") || lowerTitle.contains("equipment sets");
	}

	@Override
	protected void syncContainerSlotPositions() {
		syncGridSlotPositions();
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (isArmorTitle()) return;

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
						ProfileCache.setEquipment(row, (gear.isEmpty() || isGlassPane(gear)) ? ItemStack.EMPTY : gear);
					}
				}
				break;
			}
		}
	}

	private boolean isArmorTitle() {
		return this.title.getString().toLowerCase(Locale.ROOT).contains("armor");
	}

	private Identifier[] placeholders() {
		return isArmorTitle() ? SlotItemHelper.ARMOR_PLACEHOLDERS : SlotItemHelper.EQUIPMENT_PLACEHOLDERS;
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		int total = getContainerSlotCount();
		Identifier[] icons = placeholders();

		for (int slot = 0; slot < Math.min(GEAR_SLOT_COUNT, total); slot++) {
			int row = slot / GRID_COLS;
			Identifier placeholder = row < icons.length ? icons[row] : null;
			ItemStack h = renderServerSlot(
					graphics, slot,
					serverSlotX(slot), serverSlotY(slot),
					mouseX, mouseY,
					placeholder
			);
			if (!h.isEmpty()) hovered = h;
		}

		for (int slot = GEAR_SLOT_COUNT; slot < Math.min(TOGGLE_ROW_END, total); slot++) {
			ItemStack h = renderToggleSwitch(graphics, slot, serverSlotX(slot), serverSlotY(slot), mouseX, mouseY);
			if (!h.isEmpty()) hovered = h;
		}

		ItemStack barHovered = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
		return !barHovered.isEmpty() ? barHovered : hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		List<Integer> utilitySlots = getSubMenuUtilitySlots();
		if (handleUtilityBarClick(utilitySlots, mx, my, button, inputType)) return true;

		int total = getContainerSlotCount();
		for (int slot = 0; slot < Math.min(GEAR_SLOT_COUNT, total); slot++) {
			if (isServerSlotHit(slot, mx, my)) {
				clickContainerSlot(slot, button, inputType);
				return true;
			}
		}
		for (int slot = GEAR_SLOT_COUNT; slot < Math.min(TOGGLE_ROW_END, total); slot++) {
			if (isToggleSwitchHit(slot, mx, my)) {
				playClickSound();
				clickServerButton(slot, button, inputType);
				return true;
			}
		}
		return false;
	}

	private ItemStack renderToggleSwitch(GuiGraphicsExtractor graphics, int slot, int slotX, int slotY, int mouseX, int mouseY) {
		ItemStack stack = this.menu.getSlot(slot).getItem();
		if (stack.isEmpty() || isGlassPane(stack)) return ItemStack.EMPTY;

		String path = SlotItemHelper.itemPath(stack);
		boolean on = path.equals("lime_dye");
		boolean locked = path.equals("red_dye");

		int sx = switchX(slotX);
		int sy = switchY(slotY);
		boolean hovered = isInside(mouseX, mouseY, sx, sy, SWITCH_W, SWITCH_H);
		GuiDrawer.drawToggleSwitch(graphics, sx, sy, SWITCH_W, SWITCH_H, on, locked, hovered);
		return hovered ? stack : ItemStack.EMPTY;
	}

	private boolean isToggleSwitchHit(int slot, double mx, double my) {
		return isInside(mx, my, switchX(serverSlotX(slot)), switchY(serverSlotY(slot)), SWITCH_W, SWITCH_H);
	}

	private static int switchX(int slotX) {
		return slotX + (SLOT_SIZE - SWITCH_W) / 2;
	}
	private static int switchY(int slotY) {
		return slotY + (SLOT_SIZE - SWITCH_H) / 2;
	}
}
