package mc.warden.client.gui.base.screens;

import mc.warden.client.debug.MenuFixtureDumper;
import mc.warden.client.gui.ScreenRouter;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public abstract class ChestGridScreen extends ContainerScreen {
	protected static final int PANEL_WIDTH = 176;
	protected static final int CONTENT_X_OFFSET = 7;
	protected static final int CONTENT_Y_OFFSET = 14;
	protected static final int CONTENT_WIDTH = 162;
	protected static final int GRID_COLS = 9;
	protected static final int INV_X_OFFSET = 7;
	protected static final int SLOT_SIZE = 18;
	protected static final int SLOT_INNER_SIZE = 16;
	protected static final int SLOT_PADDING = 1;
	protected static final int HOTBAR_GAP = 4;
	protected static final int PLAYER_INV_SLOTS = 36;
	protected static final int INV_SECTION_GAP = 11;
	protected static final int INV_BOTTOM_HEIGHT = 82;
	protected static final int HEADER_TEXT_COLOR = 0xFF404040;

	protected static final int UTILITY_BTN_SIZE = 18;
	protected static final int UTILITY_BTN_GAP = 2;
	protected static final int UTILITY_BAR_TOP_GAP = 6;
	protected static final int UTILITY_BAR_EXTRA_HEIGHT = 18;
	protected static final int UTILITY_ROW_SLOTS = 9;

	protected final int gridRows;
	protected final int contentHeight;
	protected final int invYOffset;
	private final boolean useUtilityBar;

	protected ChestGridScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title, int extraMiddleHeight) {
		this(menu, playerInventory, title, extraMiddleHeight, true);
	}

	protected ChestGridScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title,
			int extraMiddleHeight,
			boolean useUtilityBar
	) {
		super((ChestMenu) menu, playerInventory, title);
		this.useUtilityBar = useUtilityBar;
		int containerSlots = Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS);
		int reservedBottom = useUtilityBar ? UTILITY_ROW_SLOTS : 0;
		int maxRows = useUtilityBar ? 5 : 6;
		this.gridRows = Math.clamp((containerSlots - reservedBottom + GRID_COLS - 1) / GRID_COLS, 1, maxRows);
		this.contentHeight = this.gridRows * SLOT_SIZE;
		this.invYOffset = CONTENT_Y_OFFSET + this.contentHeight + INV_SECTION_GAP + extraMiddleHeight;
		this.imageHeight = this.invYOffset + INV_BOTTOM_HEIGHT;
	}

	protected final int getContainerSlotCount() {
		return Math.max(0, this.menu.slots.size() - PLAYER_INV_SLOTS);
	}
	protected boolean isHiddenSlot(ItemStack stack) {
		return SlotItemHelper.isGlassPane(stack);
	}
	protected boolean includeEmptySlot(int slot) {
		return false;
	}

	protected boolean isInputSlot(int slotIndex) {
		return false;
	}

	protected List<Integer> getUtilitySlots() {
		if (!this.useUtilityBar) {
			return List.of();
		}
		int total = getContainerSlotCount();
		int start = Math.max(0, total - UTILITY_ROW_SLOTS);
		List<Integer> slots = new ArrayList<>();
		for (int i = start; i < total; i++) {
			ItemStack stack = this.menu.getSlot(i).getItem();
			if (!stack.isEmpty() && !SlotItemHelper.isGlassPane(stack) && !stack.is(Items.BARRIER)) {
				slots.add(i);
			}
		}
		return slots;
	}

	@Override
	protected void init() {
		super.init();
		syncSlotPositions();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		try {
			syncSlotPositions();
			super.extractRenderState(graphics, mouseX, mouseY, delta);
		} catch (RuntimeException e) {
			ScreenRouter.fallbackToVanilla(this.minecraft, this.menu, this.title, getClass().getSimpleName(), e);
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		try {
			super.extractBackground(graphics, mouseX, mouseY, delta);

			GuiDrawer.drawPanelBackground(graphics, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
			int contentX = this.leftPos + CONTENT_X_OFFSET;
			int contentY = this.topPos + CONTENT_Y_OFFSET;
			GuiDrawer.drawRecessedBox(graphics, contentX, contentY, CONTENT_WIDTH, this.contentHeight);
			graphics.text(this.font, this.title, this.leftPos + 8, this.topPos + 5, HEADER_TEXT_COLOR, false);
			drawDebugButton(graphics, mouseX, mouseY);
			GuiDrawer.drawPlayerInventoryBackground(graphics, this.leftPos, this.topPos + this.invYOffset);

			int upperEnd = this.useUtilityBar
					? Math.max(0, getContainerSlotCount() - UTILITY_ROW_SLOTS)
					: getContainerSlotCount();
			for (int i = 0; i < upperEnd; i++) {
				Slot slot = this.menu.getSlot(i);
				if (slot.x >= 0) {
					GuiDrawer.drawRecessedBox(
							graphics,
							this.leftPos + slot.x - SLOT_PADDING,
							this.topPos + slot.y - SLOT_PADDING,
							SLOT_SIZE,
							SLOT_SIZE
					);
				}
			}

			List<Integer> utilSlots = getUtilitySlots();
			if (!utilSlots.isEmpty()) {
				int barX = utilityBarX(utilSlots.size());
				int barY = utilityBarY();
				for (int i = 0; i < utilSlots.size(); i++) {
					int bx = barX + i * (UTILITY_BTN_SIZE + UTILITY_BTN_GAP);
					boolean hovered = mouseX >= bx && mouseX < bx + UTILITY_BTN_SIZE
							&& mouseY >= barY && mouseY < barY + UTILITY_BTN_SIZE;
					GuiDrawer.drawRaisedButton(graphics, bx, barY, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE, hovered);
				}
			}
		} catch (RuntimeException e) {
			ScreenRouter.fallbackToVanilla(this.minecraft, this.menu, this.title, getClass().getSimpleName(), e);
		}
	}

	private int debugButtonX() {
		return this.leftPos + this.imageWidth - 14;
	}

	private int debugButtonY() {
		return this.topPos + 3;
	}

	private void drawDebugButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int bx = debugButtonX();
		int by = debugButtonY();
		boolean hovered = mouseX >= bx && mouseX < bx + 10 && mouseY >= by && mouseY < by + 10;
		graphics.fill(bx, by, bx + 10, by + 10, hovered ? 0xFF707078 : 0xFF45454C);
		graphics.outline(bx, by, 10, 10, hovered ? 0xFFFFFFFF : 0xFF2B2B30);
		GuiDrawer.drawCenteredScaledText(graphics, this.font, "D", bx + 5, by + 2, 0.72F, hovered ? 0xFFFFFFFF : 0xFFD0D0D0, false);
		if (hovered) {
			graphics.setTooltipForNextFrame(this.font, Component.literal("Copy Debug Info"), mouseX, mouseY);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		if (slot.x < 0 || slot.y < 0) {
			return;
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		try {
			if (event.button() == 0) {
				int bxDebug = debugButtonX();
				int byDebug = debugButtonY();
				if (event.x() >= bxDebug && event.x() < bxDebug + 10
						&& event.y() >= byDebug && event.y() < byDebug + 10) {
					if (this.minecraft != null) {
						this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
					}
					MenuFixtureDumper.copyToClipboard(this.minecraft, this.menu, this.title);
					return true;
				}
				List<Integer> utilSlots = getUtilitySlots();
				int barX = utilityBarX(utilSlots.size());
				int barY = utilityBarY();
				for (int i = 0; i < utilSlots.size(); i++) {
					int bx = barX + i * (UTILITY_BTN_SIZE + UTILITY_BTN_GAP);
					if (event.x() >= bx && event.x() < bx + UTILITY_BTN_SIZE
							&& event.y() >= barY && event.y() < barY + UTILITY_BTN_SIZE) {
						if (this.minecraft != null) {
							this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
						}
						break;
					}
				}
			}
			return super.mouseClicked(event, doubleClick);
		} catch (RuntimeException e) {
			ScreenRouter.fallbackToVanilla(this.minecraft, this.menu, this.title, getClass().getSimpleName(), e);
			return true;
		}
	}

	@Override
	protected void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput type) {
		if (slot != null && slot.index >= 0 && slot.index < getContainerSlotCount() && !isInputSlot(slot.index)) {
			ItemStack beforeSlot = slot.getItem().copy();
			ItemStack beforeCarried = this.menu.getCarried().copy();
			super.slotClicked(slot, slotId, mouseButton, type);
			slot.set(beforeSlot);
			this.menu.setCarried(beforeCarried);
			return;
		}
		super.slotClicked(slot, slotId, mouseButton, type);
	}

	protected final void syncSlotPositions() {
		int total = getContainerSlotCount();
		int upperEnd = this.useUtilityBar ? Math.max(0, total - UTILITY_ROW_SLOTS) : total;
		for (int i = 0; i < upperEnd; i++) {
			Slot slot = this.menu.getSlot(i);
			ItemStack stack = slot.getItem();
			if (includeEmptySlot(i) || (!stack.isEmpty() && !isHiddenSlot(stack))) {
				slot.x = CONTENT_X_OFFSET + (i % GRID_COLS) * SLOT_SIZE + SLOT_PADDING;
				slot.y = CONTENT_Y_OFFSET + (i / GRID_COLS) * SLOT_SIZE + SLOT_PADDING;
			} else {
				slot.x = -10000;
				slot.y = -10000;
			}
		}

		for (int i = upperEnd; i < total; i++) {
			Slot slot = this.menu.getSlot(i);
			slot.x = -10000;
			slot.y = -10000;
		}

		List<Integer> utilSlots = getUtilitySlots();
		if (!utilSlots.isEmpty()) {
			int barX = utilityBarX(utilSlots.size());
			int barY = utilityBarY();
			int iconOffset = (UTILITY_BTN_SIZE - SLOT_INNER_SIZE) / 2;
			for (int i = 0; i < utilSlots.size(); i++) {
				int idx = utilSlots.get(i);
				if (idx >= 0 && idx < total) {
					Slot slot = this.menu.getSlot(idx);
					slot.x = barX + i * (UTILITY_BTN_SIZE + UTILITY_BTN_GAP) + iconOffset - this.leftPos;
					slot.y = barY + iconOffset - this.topPos;
				}
			}
		}

		int invStart = total;
		for (int i = 0; i < PLAYER_INV_SLOTS && invStart + i < this.menu.slots.size(); i++) {
			Slot slot = this.menu.getSlot(invStart + i);
			int row = i < 27 ? (i / 9) : 3;
			int col = i % 9;
			slot.x = INV_X_OFFSET + col * SLOT_SIZE + SLOT_PADDING;
			slot.y = this.invYOffset + row * SLOT_SIZE + (row == 3 ? HOTBAR_GAP : 0) + SLOT_PADDING;
		}
	}

	private int utilityBarX(int count) {
		int barWidth = count * UTILITY_BTN_SIZE + Math.max(0, count - 1) * UTILITY_BTN_GAP;
		return this.leftPos + (this.imageWidth - barWidth) / 2;
	}

	private int utilityBarY() {
		return this.topPos + CONTENT_Y_OFFSET + this.contentHeight + UTILITY_BAR_TOP_GAP;
	}
}
