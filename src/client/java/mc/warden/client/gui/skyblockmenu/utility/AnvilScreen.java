package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;

public class AnvilScreen extends SkyGuiScreen {
	private static final int LEFT_INPUT_SLOT = 29;
	private static final int RIGHT_INPUT_SLOT = 33;
	private static final int RESULT_SLOT = 13;
	private static final int COMBINE_SLOT = 22;
	private static final int[] LEFT_DRILL_SLOTS = {9, 18, 27};

	private static final int LEFT_X = 26;
	private static final int RIGHT_X = 75;
	private static final int RESULT_X = 133;
	private static final int SLOT_Y = 46;

	private static final int ARROW_BTN_X = 103;
	private static final int ARROW_BTN_Y = 45;

	private static final int EXT_GAP = 2;
	private static final int EXT_W = 28;
	private static final int EXT_H = 66;
	private static final int EXT_Y_OFFSET = 10;

	private final boolean drillAnvil;

	public AnvilScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, 3, isDrillAnvil(title) ? UTILITY_BAR_EXTRA_HEIGHT : 0);
		this.drillAnvil = isDrillAnvil(title);
	}

	private static boolean isDrillAnvil(Component title) {
		return title != null && title.getString().toLowerCase(Locale.ROOT).equals("drill anvil");
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();

		if (LEFT_INPUT_SLOT < total) {
			builder.set(LEFT_INPUT_SLOT, SlotRole.BUTTON, LEFT_X + SLOT_PADDING, SLOT_Y + SLOT_PADDING, false);
		}
		if (RIGHT_INPUT_SLOT < total) {
			builder.set(RIGHT_INPUT_SLOT, SlotRole.BUTTON, RIGHT_X + SLOT_PADDING, SLOT_Y + SLOT_PADDING, false);
		}
		if (COMBINE_SLOT < total) {
			builder.set(COMBINE_SLOT, SlotRole.BUTTON, ARROW_BTN_X + SLOT_PADDING, ARROW_BTN_Y + SLOT_PADDING, false);
		}
		if (RESULT_SLOT < total) {
			builder.set(RESULT_SLOT, SlotRole.BUTTON, RESULT_X + SLOT_PADDING, SLOT_Y + SLOT_PADDING, false);
		}

		if (this.drillAnvil) {
			int extRelX = -EXT_GAP - EXT_W;
			for (int i = 0; i < LEFT_DRILL_SLOTS.length; i++) {
				int slot = LEFT_DRILL_SLOTS[i];
				if (slot < total && !SlotItemHelper.isGlassPane(this.menu.getSlot(slot).getItem())) {
					builder.set(slot, SlotRole.BUTTON, extRelX + 5 + SLOT_PADDING, EXT_Y_OFFSET + 6 + i * SLOT_SIZE + SLOT_PADDING, false);
				}
			}

			placeBottomUtilityBar(builder);
		}
	}

	@Override
	protected void drawUpperFrame(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		GuiDrawer.drawPanelBackground(graphics, this.leftPos, this.topPos, PANEL_WIDTH, upperPanelHeight());
		GuiDrawer.drawAnvilTop(graphics, this.leftPos, this.topPos);
		graphics.text(this.font, this.title.getString(), this.leftPos + 60, this.topPos + 6, HEADER_TEXT_COLOR, false);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int total = getContainerSlotCount();
		if (COMBINE_SLOT < total) {
			int bx = this.leftPos + ARROW_BTN_X;
			int by = this.topPos + ARROW_BTN_Y;
			GuiDrawer.drawRaisedButton(graphics, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE, isInside(mouseX, mouseY, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE));
		}

		if (this.drillAnvil) {
			int ex = this.leftPos - EXT_GAP - EXT_W;
			int ey = this.topPos + EXT_Y_OFFSET;
			GuiDrawer.drawPanelBackground(graphics, ex, ey, EXT_W, EXT_H);
			for (int i = 0; i < LEFT_DRILL_SLOTS.length; i++) {
				if (LEFT_DRILL_SLOTS[i] < total) {
					GuiDrawer.drawRecessedBox(graphics, ex + 5, ey + 6 + i * SLOT_SIZE, SLOT_SIZE, SLOT_SIZE);
				}
			}
		}
	}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		if (slot.index == LEFT_INPUT_SLOT || slot.index == RIGHT_INPUT_SLOT || slot.index == RESULT_SLOT) {
			ItemStack stack = slot.getItem();
			if (stack.isEmpty() || SlotItemHelper.isGlassPane(stack) || (slot.index == RESULT_SLOT && stack.is(Items.BARRIER))) {
				return;
			}
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		int total = getContainerSlotCount();
		if (COMBINE_SLOT < total && isInside(event.x(), event.y(), this.leftPos + ARROW_BTN_X, this.topPos + ARROW_BTN_Y, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
			playClickSound();
			return false;
		}
		if (this.drillAnvil) {
			int ex = this.leftPos - EXT_GAP - EXT_W;
			int ey = this.topPos + EXT_Y_OFFSET;
			ContainerInput inputType = event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
			for (int i = 0; i < LEFT_DRILL_SLOTS.length; i++) {
				int slot = LEFT_DRILL_SLOTS[i];
				if (slot >= total) continue;
				if (isInside(event.x(), event.y(), ex + 5, ey + 6 + i * SLOT_SIZE, SLOT_SIZE, SLOT_SIZE)) {
					playClickSound();
					clickSlotSafely(slot, event.button(), inputType);
					return true;
				}
			}
		}
		return false;
	}
}
