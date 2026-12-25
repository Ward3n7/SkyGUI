package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RecipeViewScreen extends SkyGuiScreen {
	private static final int[] CRAFT_GRID_SLOTS = {
			10, 11, 12,
			19, 20, 21,
			28, 29, 30
	};
	private static final int CRAFTING_TABLE_SLOT = 23;
	private static final int RESULT_SLOT = 25;
	private static final int SUPERCRAFT_SLOT = 32;
	private static final int[] UTILITY_SLOTS = {45, 48, CRAFTING_TABLE_SLOT, SUPERCRAFT_SLOT, 50, 53};

	private static final int GRID_ORIGIN_X = 30;
	private static final int GRID_ORIGIN_Y = 17;
	private static final int RESULT_X = 124;
	private static final int RESULT_Y = 35;

	public RecipeViewScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 3, UTILITY_BAR_EXTRA_HEIGHT);
	}

	public static boolean isRecipeMenu(AbstractContainerMenu menu) {
		if (menu == null) {
			return false;
		}
		int containerSlots = menu.slots.size() - PLAYER_INV_SLOTS;
		if (containerSlots != 54) {
			return false;
		}
		ItemStack topLeft = menu.getSlot(0).getItem();
		ItemStack topRight = menu.getSlot(GRID_COLS - 1).getItem();
		ItemStack table = menu.getSlot(CRAFTING_TABLE_SLOT).getItem();
		ItemStack result = menu.getSlot(RESULT_SLOT).getItem();
		ItemStack close = menu.getSlot(49).getItem();
		ItemStack back = menu.getSlot(48).getItem();

		return SlotItemHelper.isFillerPane(topLeft)
				&& SlotItemHelper.isFillerPane(topRight)
				&& table.is(Items.CRAFTING_TABLE)
				&& !result.isEmpty()
				&& !SlotItemHelper.isGlassPane(result)
				&& (close.is(Items.BARRIER) || back.is(Items.ARROW));
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();

		for (int i = 0; i < CRAFT_GRID_SLOTS.length; i++) {
			int slot = CRAFT_GRID_SLOTS[i];
			if (slot < total) {
				builder.set(slot, SlotRole.BUTTON, GRID_ORIGIN_X + (i % 3) * SLOT_SIZE, GRID_ORIGIN_Y + (i / 3) * SLOT_SIZE, false);
			}
		}

		if (RESULT_SLOT < total) {
			builder.set(RESULT_SLOT, SlotRole.BUTTON, RESULT_X, RESULT_Y, false);
		}

		placeUtilitySlots(builder, UTILITY_SLOTS);
	}

	@Override
	protected void drawUpperFrame(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		GuiDrawer.drawPanelBackground(graphics, this.leftPos, this.topPos, PANEL_WIDTH, upperPanelHeight());
		GuiDrawer.drawCraftingTableTop(graphics, this.leftPos, this.topPos);
		String titleText = this.font.plainSubstrByWidth(this.title.getString(), PANEL_WIDTH - 36);
		graphics.text(this.font, titleText, this.leftPos + 28, this.topPos + 6, HEADER_TEXT_COLOR, false);
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		ItemStack stack = slot.getItem();
		if (slot.index < getContainerSlotCount() && (stack.isEmpty() || SlotItemHelper.isGlassPane(stack))) {
			return;
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}
}
