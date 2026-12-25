package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.data.MenuTextParsers;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

public class BrewingStandScreen extends SkyGuiScreen {
	private static final int[] VANILLA_SLOT_IDS = {3, 0, 1, 2};
	private static final int[] HYPIXEL_SLOT_IDS = {13, 38, 40, 42};
	private static final int[] HYPIXEL_PIPE_SLOTS = {20, 21, 22, 23, 24, 29, 31, 33};
	private static final int[] HYPIXEL_TIMER_SLOTS = {22, 20, 21, 23, 24, 29, 31, 33, 30, 32, 4};
	private static final int HYPIXEL_STATUS_SLOT = 22;
	private static final int[] BUBBLE_LENGTHS = {29, 24, 20, 16, 11, 6, 0};

	private static final int[] SLOT_X = {78, 55, 78, 101};
	private static final int[] SLOT_Y = {16, 50, 57, 50};

	public BrewingStandScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 3, 10);
	}

	private boolean isVanillaMenu() {
		return getContainerSlotCount() <= 5;
	}

	private int[] slotIds() {
		return isVanillaMenu() ? VANILLA_SLOT_IDS : HYPIXEL_SLOT_IDS;
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int[] ids = slotIds();
		SlotRole role = isVanillaMenu() ? SlotRole.INPUT : SlotRole.BUTTON;
		for (int i = 0; i < ids.length; i++) {
			if (ids[i] < total) {
				builder.set(ids[i], role, SLOT_X[i] + SLOT_PADDING, SLOT_Y[i] + SLOT_PADDING, false);
			}
		}
	}

	@Override
	protected void drawUpperFrame(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		GuiDrawer.drawPanelBackground(graphics, this.leftPos, this.topPos, PANEL_WIDTH, upperPanelHeight());
		GuiDrawer.drawBrewingTop(graphics, this.leftPos, this.topPos);
		renderBrewingProgress(graphics);
		String text = "Brewing Stand";
		int x = this.leftPos + (PANEL_WIDTH - this.font.width(text)) / 2;
		graphics.text(this.font, text, x, this.topPos + 6, HEADER_TEXT_COLOR, false);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int total = getContainerSlotCount();
		if (!isVanillaMenu() && HYPIXEL_STATUS_SLOT < total
				&& isInside(mouseX, mouseY, this.leftPos + 97, this.topPos + 16, 9, 28)) {
			ItemStack status = this.menu.getSlot(HYPIXEL_STATUS_SLOT).getItem();
			if (!status.isEmpty()) {
				graphics.setTooltipForNextFrame(this.font, status, mouseX, mouseY);
			}
		}
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		ItemStack stack = slot.getItem();
		if (slot.index < getContainerSlotCount()
				&& (stack.isEmpty() || SlotItemHelper.isGlassPane(stack) || stack.is(Items.BARRIER))) {
			return;
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	private void renderBrewingProgress(GuiGraphicsExtractor graphics) {
		int arrowHeight = 0;
		int bubbleHeight = 0;
		String timerText;

		AbstractContainerMenu activeMenu = this.menu;
		if (activeMenu instanceof BrewingStandMenu bsm) {
			int ticks = bsm.getBrewingTicks();
			if (ticks > 0) {
				arrowHeight = (int) (28.0F * (1.0F - ticks / 400.0F));
				bubbleHeight = BUBBLE_LENGTHS[(ticks / 2) % BUBBLE_LENGTHS.length];
				timerText = ((ticks + 19) / 20) + "s";
			} else {
				timerText = null;
			}
		} else {
			int total = getContainerSlotCount();
			int activePipes = 0;
			for (int slot : HYPIXEL_PIPE_SLOTS) {
				if (slot < total && isActiveBrewPane(this.menu.getSlot(slot).getItem())) {
					activePipes++;
				}
			}
			if (activePipes > 0) {
				arrowHeight = Math.max(1, (activePipes * 28) / HYPIXEL_PIPE_SLOTS.length);
				bubbleHeight = BUBBLE_LENGTHS[(int) ((System.currentTimeMillis() / 100L) % BUBBLE_LENGTHS.length)];
			}
			timerText = extractServerTimer(total);
		}

		GuiDrawer.drawBrewingProgress(graphics, this.leftPos, this.topPos, arrowHeight, bubbleHeight);
		if (timerText != null && !timerText.isEmpty()) {
			graphics.text(this.font, timerText, this.leftPos + 110, this.topPos + 26, HEADER_TEXT_COLOR, false);
		}
	}

	private String extractServerTimer(int totalSlots) {
		for (int slot : HYPIXEL_TIMER_SLOTS) {
			if (slot >= totalSlots) continue;
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty()) continue;

			String match = MenuTextParsers.findTimerToken(stack.getHoverName().getString());
			if (match != null) return match;

			ItemLore lore = stack.get(DataComponents.LORE);
			if (lore != null) {
				for (Component line : lore.lines()) {
					match = MenuTextParsers.findTimerToken(line.getString());
					if (match != null) return match;
				}
			}
		}
		return null;
	}

	private static boolean isActiveBrewPane(ItemStack stack) {
		if (stack.isEmpty() || !SlotItemHelper.isGlassPane(stack)) return false;
		String path = SlotItemHelper.itemPath(stack);
		return !path.equals("light_blue_stained_glass_pane")
				&& !path.equals("gray_stained_glass_pane")
				&& !path.equals("black_stained_glass_pane")
				&& !path.equals("red_stained_glass_pane");
	}
}
