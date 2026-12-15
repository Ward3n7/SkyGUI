package mc.warden.client.gui.skyblockmenu;

import mc.warden.client.gui.base.screens.ServerScreen;
import mc.warden.client.gui.base.widgets.SideTab;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class SkyblockMenuScreen extends ServerScreen {
	public SkyblockMenuScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 4, UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.contains("skyblock menu");
	}

	@Override
	protected void setupTabs() {}
	@Override
	protected void onTabSelected(SideTab tab) {}

	@Override
	protected void syncContainerSlotPositions() {
		List<List<Integer>> rows = getSubMenuRows();
		int totalRows = rows.size();
		for (int r = 0; r < totalRows; r++) {
			int sy = centeredOrigin(this.panelY + CONTENT_Y_OFFSET, this.contentHeight, totalRows * SLOT_SIZE)
					+ r * SLOT_SIZE;
			for (int serverSlot : rows.get(r)) {
				int sx = gridSlotX((serverSlot % GRID_COLS) + 1);
				Slot slot = this.menu.getSlot(serverSlot);
				slot.x = sx - this.leftPos + SLOT_PADDING;
				slot.y = sy - this.topPos + SLOT_PADDING;
			}
		}
		syncUtilityBarSlotPositions(getSubMenuUtilitySlots());
	}

	@Override
	protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
		graphics.text(this.font, this.title, this.panelX + 8, this.panelY + 5, HEADER_TEXT_COLOR, false);
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		ItemStack hovered = ItemStack.EMPTY;
		List<List<Integer>> rows = getSubMenuRows();
		int totalRows = rows.size();
		for (int r = 0; r < totalRows; r++) {
			int sy = centeredOrigin(this.panelY + CONTENT_Y_OFFSET, this.contentHeight, totalRows * SLOT_SIZE)
					+ r * SLOT_SIZE;
			for (int serverSlot : rows.get(r)) {
				int sx = gridSlotX((serverSlot % GRID_COLS) + 1);
				ItemStack stack = renderServerButton(graphics, serverSlot, sx, sy, mouseX, mouseY);
				if (!stack.isEmpty()) {
					hovered = stack;
				}
			}
		}

		ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int button = event.button();
		if (button == 0 || button == 1) {
			double mx = event.x();
			double my = event.y();

			List<List<Integer>> rows = getSubMenuRows();
			int totalRows = rows.size();
			for (int r = 0; r < totalRows; r++) {
				int sy = centeredOrigin(this.panelY + CONTENT_Y_OFFSET, this.contentHeight, totalRows * SLOT_SIZE)
						+ r * SLOT_SIZE;
				for (int serverSlot : rows.get(r)) {
					int sx = gridSlotX((serverSlot % GRID_COLS) + 1);
					if (isInside(mx, my, sx, sy, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
						playClickSound();
						if (!forwardVanillaMouseClick(event, doubleClick, this.menu.getSlot(serverSlot))) {
							ContainerInput inputType = event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
							clickServerButton(serverSlot, button, inputType);
						}
						return true;
					}
				}
			}

			int utilSlot = getUtilityBarSlotAt(getSubMenuUtilitySlots(), mx, my);
			if (utilSlot >= 0 && !this.menu.getSlot(utilSlot).getItem().isEmpty()) {
				playClickSound();
				if (!forwardVanillaMouseClick(event, doubleClick, this.menu.getSlot(utilSlot))) {
					ContainerInput inputType = event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
					clickServerButton(utilSlot, button, inputType);
				}
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}
}
