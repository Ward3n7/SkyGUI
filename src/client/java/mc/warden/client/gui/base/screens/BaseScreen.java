package mc.warden.client.gui.base.screens;

import mc.warden.client.debug.MenuFixtureDumper;
import mc.warden.client.gui.ScreenRouter;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.widgets.GridButton;
import mc.warden.client.gui.base.widgets.SideTab;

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
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseScreen extends ContainerScreen {
	protected static final int PANEL_WIDTH = 176;
	protected static final int CONTENT_X_OFFSET = 7;
	protected static final int CONTENT_Y_OFFSET = 14;
	protected static final int CONTENT_WIDTH = 162; // GRID_COLS 9 * SLOT_SIZE 18

	protected static final int GRID_COLS = 9;
	protected static final int GRID_TOP_PADDING = 0;

	protected static final int INV_X_OFFSET = 7;
	protected static final int SLOT_SIZE = 18;
	protected static final int SLOT_INNER_SIZE = 16;
	protected static final int SLOT_PADDING = 1;
	protected static final int HOTBAR_GAP = 4;
	protected static final int PLAYER_INV_SLOTS = 36;
	protected static final int INV_SECTION_GAP = 11;
	protected static final int INV_BOTTOM_HEIGHT = 82;
	protected static final int HEADER_TEXT_COLOR = 0xFF404040;

	protected static final int TAB_WIDTH = 27;
	protected static final int TAB_HEIGHT = 22;
	protected static final int TAB_STEP = 23;
	protected static final int TAB_OVERLAP = 5;
	protected static final int TAB_START_Y_OFFSET = 14;

	protected final int gridRows;
	protected final int contentHeight;
	protected final int panelHeight;
	protected final int invYOffset;

	private final List<SideTab> leftTabs = new ArrayList<>();
	private final List<SideTab> rightTabs = new ArrayList<>();
	private final List<GridButton> gridButtons = new ArrayList<>();

	protected int panelX;
	protected int panelY;
	private String activeTabId = "";
	private boolean initializedTabs = false;
	private ItemStack lastHoveredContentStack = ItemStack.EMPTY;
	private GridButton lastHoveredButton = null;
	private ItemStack lastHoveredInvStack = ItemStack.EMPTY;

	protected BaseScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title, int gridRows, int extraMiddleHeight) {
		super((ChestMenu) menu, playerInventory, title);
		this.gridRows = Math.max(1, gridRows);
		this.contentHeight = this.gridRows * SLOT_SIZE + GRID_TOP_PADDING * 2;
		this.invYOffset = CONTENT_Y_OFFSET + this.contentHeight + INV_SECTION_GAP + extraMiddleHeight;
		this.panelHeight = this.invYOffset + INV_BOTTOM_HEIGHT;
		this.imageHeight = this.panelHeight;
	}

	private static int computePanelHeight(int gridRows, int extraMiddleHeight) {
		int rows = Math.max(1, gridRows);
		int contentH = rows * SLOT_SIZE + GRID_TOP_PADDING * 2;
		return CONTENT_Y_OFFSET + contentH + INV_SECTION_GAP + extraMiddleHeight + INV_BOTTOM_HEIGHT;
	}
	protected abstract void setupTabs();
	protected abstract void onTabSelected(SideTab tab);

	protected final void addLeftTab(String id, Item icon, String label) {
		this.leftTabs.add(new SideTab(id, icon, label));
	}

	protected final void addLeftTab(String id, Item icon, String label, List<String> keywords) {
		this.leftTabs.add(new SideTab(id, icon, label, keywords));
	}

	protected final void addRightTab(String id, Item icon, String label) {
		this.rightTabs.add(new SideTab(id, icon, label));
	}

	protected final void addRightTab(String id, Item icon, String label, List<String> keywords) {
		this.rightTabs.add(new SideTab(id, icon, label, keywords));
	}

	protected final List<SideTab> getLeftTabs() {
		return this.leftTabs;
	}

	protected final List<SideTab> getRightTabs() {
		return this.rightTabs;
	}

	protected final void setActiveTabId(String tabId) {
		this.activeTabId = tabId != null ? tabId : "";
	}

	/**
	 Example: 1,1 is top-left. 1,2 is directly below it.
	 */
	protected final void addButton(int gridX, int gridY, Item icon, String label, Runnable onClick) {
		if (gridX < 1 || gridX > GRID_COLS || gridY < 1 || gridY > this.gridRows) {
			throw new IllegalArgumentException(
					"Grid position (" + gridX + ", " + gridY + ") out of bounds (1.."
							+ GRID_COLS + ", 1.." + this.gridRows + ")"
			);
		}
		this.gridButtons.add(new GridButton(gridX, gridY, icon, label, onClick));
	}

	protected final void clearButtons() {
		this.gridButtons.clear();
	}

	protected final void selectTab(String tabId) {
		SideTab tab = findTabById(tabId);
		if (tab == null) {
			return;
		}
		this.activeTabId = tab.id();
		clearButtons();
		onTabSelected(tab);
	}

	protected final SideTab getActiveTab() {
		return findTabById(this.activeTabId);
	}

	private SideTab findTabById(String id) {
		for (SideTab tab : this.leftTabs) {
			if (tab.id().equals(id)) return tab;
		}
		for (SideTab tab : this.rightTabs) {
			if (tab.id().equals(id)) return tab;
		}
		return null;
	}

	@Override
	protected void init() {
		super.init();
		this.panelX = (this.width - PANEL_WIDTH) / 2;
		this.panelY = (this.height - this.panelHeight) / 2;
		this.leftPos = this.panelX;
		this.topPos = this.panelY;
		syncSlotPositions();

		if (!this.initializedTabs) {
			this.leftTabs.clear();
			this.rightTabs.clear();
			setupTabs();
			this.initializedTabs = true;
			initDefaultTab();
		}
	}

	protected void initDefaultTab() {
		if (this.activeTabId.isEmpty()) {
			if (!this.leftTabs.isEmpty()) {
				selectTab(this.leftTabs.getFirst().id());
			} else if (!this.rightTabs.isEmpty()) {
				selectTab(this.rightTabs.getFirst().id());
			}
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		if (this.minecraft != null && this.minecraft.player != null) {
			this.minecraft.player.closeContainer();
		} else {
			super.onClose();
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		try {
			syncSlotPositions();
			super.extractRenderState(graphics, mouseX, mouseY, delta);
		} catch (RuntimeException e) {
			ScreenRouter.fallbackToVanilla(this.minecraft, getActiveMenu(), this.title, getClass().getSimpleName(), e);
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		try {
			super.extractBackground(graphics, mouseX, mouseY, delta);
			drawUpperPanelFrame(graphics);
			drawDebugButton(graphics, mouseX, mouseY);
		} catch (RuntimeException e) {
			ScreenRouter.fallbackToVanilla(this.minecraft, getActiveMenu(), this.title, getClass().getSimpleName(), e);
		}
	}

	@Override
	protected void extractSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		try {
			graphics.pose().pushMatrix();
			graphics.pose().translate(-this.leftPos, -this.topPos);

			this.lastHoveredContentStack = renderContentSlots(graphics, mouseX, mouseY);
			this.lastHoveredButton = this.lastHoveredContentStack.isEmpty() ? drawGridButtons(graphics, mouseX, mouseY) : null;
			this.lastHoveredInvStack = drawInventoryGrid(graphics, mouseX, mouseY);

			graphics.pose().popMatrix();
		} catch (RuntimeException e) {
			ScreenRouter.fallbackToVanilla(this.minecraft, getActiveMenu(), this.title, getClass().getSimpleName(), e);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		if (!getCarriedStack().isEmpty()) {
			return;
		}
		if (!this.lastHoveredContentStack.isEmpty()) {
			graphics.setTooltipForNextFrame(this.font, this.lastHoveredContentStack, mouseX, mouseY);
		} else if (this.lastHoveredButton != null) {
			graphics.setTooltipForNextFrame(this.font, this.lastHoveredButton.label(), mouseX, mouseY);
		} else if (!this.lastHoveredInvStack.isEmpty()) {
			graphics.setTooltipForNextFrame(this.font, this.lastHoveredInvStack, mouseX, mouseY);
		} else if (isInside(mouseX, mouseY, debugButtonX(), debugButtonY(), 10, 10)) {
			graphics.setTooltipForNextFrame(this.font, Component.literal("Copy Debug Info"), mouseX, mouseY);
		} else {
			drawHoveredTabTooltip(graphics, mouseX, mouseY);
		}
	}

	private int debugButtonX() {
		return this.panelX + PANEL_WIDTH - 14;
	}

	private int debugButtonY() {
		return this.panelY + 3;
	}

	private void drawDebugButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int bx = debugButtonX();
		int by = debugButtonY();
		boolean hovered = isInside(mouseX, mouseY, bx, by, 10, 10);
		graphics.fill(bx, by, bx + 10, by + 10, hovered ? 0xFF707078 : 0xFF45454C);
		graphics.outline(bx, by, 10, 10, hovered ? 0xFFFFFFFF : 0xFF2B2B30);
		GuiDrawer.drawCenteredScaledText(graphics, this.font, "D", bx + 5, by + 2, 0.72F, hovered ? 0xFFFFFFFF : 0xFFD0D0D0, false);
	}

	protected final void syncSlotPositions() {
		AbstractContainerMenu menu = getActiveMenu();
		if (menu == null) {
			return;
		}
		int containerSlots = Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS);
		for (int i = 0; i < containerSlots; i++) {
			Slot slot = menu.getSlot(i);
			slot.x = -10000;
			slot.y = -10000;
		}
		syncContainerSlotPositions();
		for (int row = 0; row < 4; row++) {
			int relY = this.invYOffset + row * SLOT_SIZE + (row == 3 ? HOTBAR_GAP : 0) + SLOT_PADDING;
			for (int col = 0; col < 9; col++) {
				int menuSlotId = toMenuSlotId(menu, row, col);
				if (menuSlotId >= 0 && menuSlotId < menu.slots.size()) {
					Slot slot = menu.getSlot(menuSlotId);
					slot.x = INV_X_OFFSET + col * SLOT_SIZE + SLOT_PADDING;
					slot.y = relY;
				}
			}
		}
	}
	protected void syncContainerSlotPositions() {}
	protected void drawUpperPanelFrame(GuiGraphicsExtractor graphics) {
		drawTabs(graphics, false);
		GuiDrawer.drawPanelBackground(graphics, this.panelX, this.panelY, PANEL_WIDTH, this.panelHeight);
		drawTabs(graphics, true);

		int contentX = this.panelX + CONTENT_X_OFFSET;
		int contentY = this.panelY + CONTENT_Y_OFFSET;
		GuiDrawer.drawRecessedBox(graphics, contentX, contentY, CONTENT_WIDTH, this.contentHeight);
		renderContentHeader(graphics, contentX, contentY);
	}

	protected final void renderContainerSlotItem(
			GuiGraphicsExtractor graphics,
			Slot slot,
			int itemX,
			int itemY,
			int mouseX,
			int mouseY
	) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(itemX - slot.x, itemY - slot.y);
		this.extractSlot(graphics, slot, mouseX, mouseY);
		graphics.pose().popMatrix();
	}
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		return ItemStack.EMPTY;
	}

	protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
		SideTab active = getActiveTab();
		if (active != null) {
			graphics.text(this.font, active.label(), this.panelX + 8, this.panelY + 5, 0xFF404040, false);
		}
	}

	private void drawTabs(GuiGraphicsExtractor graphics, boolean selectedPass) {
		for (int i = 0; i < this.leftTabs.size(); i++) {
			SideTab tab = this.leftTabs.get(i);
			boolean selected = tab.id().equals(this.activeTabId);
			if (selected != selectedPass) continue;
			int tx = leftTabX();
			int ty = tabY(i);
			GuiDrawer.drawSideTab(graphics, tx, ty, TAB_WIDTH, TAB_HEIGHT, true, selected, tab.icon());
		}

		for (int i = 0; i < this.rightTabs.size(); i++) {
			SideTab tab = this.rightTabs.get(i);
			boolean selected = tab.id().equals(this.activeTabId);
			if (selected != selectedPass) continue;
			int tx = rightTabX();
			int ty = tabY(i);
			GuiDrawer.drawSideTab(graphics, tx, ty, TAB_WIDTH, TAB_HEIGHT, false, selected, tab.icon());
		}
	}

	private int leftTabX() {
		return this.panelX - TAB_WIDTH + TAB_OVERLAP;
	}
	private int rightTabX() {
		return this.panelX + PANEL_WIDTH - TAB_OVERLAP;
	}
	private int tabY(int index) {
		return this.panelY + TAB_START_Y_OFFSET + index * TAB_STEP;
	}

	private GridButton drawGridButtons(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		GridButton hovered = null;
		for (GridButton button : this.gridButtons) {
			int bx = gridSlotX(button.gridX());
			int by = gridSlotY(button.gridY());
			GuiDrawer.drawRecessedBox(graphics, bx, by, SLOT_SIZE, SLOT_SIZE);
			boolean isHovered = isInside(mouseX, mouseY, bx + 1, by + 1, 16, 16);
			if (isHovered) {
				GuiDrawer.drawSlotHighlightBack(graphics, bx + 1, by + 1);
			}
			graphics.item(button.icon(), bx + 1, by + 1);

			if (isHovered) {
				GuiDrawer.drawSlotHighlightFront(graphics, bx + 1, by + 1);
				hovered = button;
			}
		}
		return hovered;
	}

	private ItemStack drawInventoryGrid(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		AbstractContainerMenu menu = getActiveMenu();
		ItemStack hoveredStack = ItemStack.EMPTY;
		int baseX = this.panelX + INV_X_OFFSET;
		int baseY = this.panelY + this.invYOffset;

		GuiDrawer.drawPlayerInventoryBackground(graphics, this.panelX, baseY);

		for (int row = 0; row < 4; row++) {
			int slotY = baseY + row * SLOT_SIZE + (row == 3 ? HOTBAR_GAP : 0);
			for (int col = 0; col < 9; col++) {
				int slotX = baseX + col * SLOT_SIZE;

				int menuSlotId = toMenuSlotId(menu, row, col);
				ItemStack stack = (menu != null && menuSlotId >= 0 && menuSlotId < menu.slots.size())
						? menu.getSlot(menuSlotId).getItem()
						: ItemStack.EMPTY;
				boolean isHovered = isInside(mouseX, mouseY, slotX + 1, slotY + 1, 16, 16);
				if (isHovered) {
					GuiDrawer.drawSlotHighlightBack(graphics, slotX + 1, slotY + 1);
				}
				if (!stack.isEmpty()) {
					graphics.item(stack, slotX + 1, slotY + 1);
					graphics.itemDecorations(this.font, stack, slotX + 1, slotY + 1);
				}

				if (isHovered) {
					GuiDrawer.drawSlotHighlightFront(graphics, slotX + 1, slotY + 1);
					if (!stack.isEmpty()) {
						hoveredStack = stack;
					}
				}
			}
		}
		return hoveredStack;
	}

	private void drawHoveredTabTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		SideTab hovered = findHoveredTab(mouseX, mouseY);
		if (hovered != null) {
			drawTabTooltip(graphics, hovered, mouseX, mouseY);
		}
	}

	private SideTab findHoveredTab(double mx, double my) {
		for (int i = 0; i < this.leftTabs.size(); i++) {
			if (isInside(mx, my, leftTabX(), tabY(i), TAB_WIDTH - TAB_OVERLAP, TAB_HEIGHT)) {
				return this.leftTabs.get(i);
			}
		}
		for (int i = 0; i < this.rightTabs.size(); i++) {
			if (isInside(mx, my, rightTabX() + TAB_OVERLAP, tabY(i), TAB_WIDTH - TAB_OVERLAP, TAB_HEIGHT)) {
				return this.rightTabs.get(i);
			}
		}
		return null;
	}

	protected void drawTabTooltip(GuiGraphicsExtractor graphics, SideTab tab, int mouseX, int mouseY) {
		graphics.setTooltipForNextFrame(this.font, tab.label(), mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		try {
			double mx = event.x();
			double my = event.y();
			int button = event.button();

			if (button == 0 && isInside(mx, my, debugButtonX(), debugButtonY(), 10, 10)) {
				playClickSound();
				MenuFixtureDumper.copyToClipboard(this.minecraft, getActiveMenu(), this.title);
				return true;
			}

			if (!isInside(mx, my, this.panelX - TAB_WIDTH, this.panelY, PANEL_WIDTH + TAB_WIDTH * 2, this.panelHeight)
					&& super.mouseClicked(event, doubleClick)) {
				return true;
			}

			if (button == 0) {
				// Side tabs
				SideTab clickedTab = findHoveredTab(mx, my);
				if (clickedTab != null) {
					selectTab(clickedTab.id());
					playClickSound();
					return true;
				}

				// Grid buttons
				for (GridButton gridButton : this.gridButtons) {
					int bx = gridSlotX(gridButton.gridX());
					int by = gridSlotY(gridButton.gridY());
					if (isInside(mx, my, bx + 1, by + 1, 16, 16)) {
						playClickSound();
						if (gridButton.onClick() != null) {
							gridButton.onClick().run();
						}
						return true;
					}
				}
			}
			if ((button == 0 || button == 1) && handleContentSlotClick(mx, my, button, event.hasShiftDown())) {
				return true;
			}

			if (button == 0 || button == 1) {
				int menuSlotId = hoveredMenuSlotId(mx, my);
				if (menuSlotId >= 0) {
					ContainerInput inputType = event.hasShiftDown() ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
					clickContainerSlot(menuSlotId, button, inputType);
					return true;
				}

				if (!getCarriedStack().isEmpty()
						&& !isInside(mx, my, this.panelX, this.panelY, PANEL_WIDTH, this.panelHeight)) {
					clickContainerSlot(-999, button, ContainerInput.PICKUP);
					return true;
				}
			}

			return super.mouseClicked(event, doubleClick);
		} catch (RuntimeException e) {
			ScreenRouter.fallbackToVanilla(this.minecraft, getActiveMenu(), this.title, getClass().getSimpleName(), e);
			return true;
		}
	}

	@Override
	protected void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput type) {
		AbstractContainerMenu menu = getActiveMenu();
		int containerSlots = menu != null ? Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS) : 0;
		if (slot != null && slot.index >= 0 && slot.index < containerSlots) {
			ItemStack beforeSlot = slot.getItem().copy();
			ItemStack beforeCarried = menu.getCarried().copy();
			super.slotClicked(slot, slotId, mouseButton, type);
			slot.set(beforeSlot);
			menu.setCarried(beforeCarried);
			return;
		}
		super.slotClicked(slot, slotId, mouseButton, type);
	}

	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {return false;}
	protected final boolean forwardVanillaMouseClick(MouseButtonEvent event, boolean doubleClick, Slot target) {
		if (target == null) {
			return false;
		}
		this.hoveredSlot = target;
		ItemStack beforeSlot = target.getItem().copy();
		ItemStack beforeCarried = this.menu.getCarried().copy();
		boolean result = super.mouseClicked(event, doubleClick);
		target.set(beforeSlot);
		this.menu.setCarried(beforeCarried);
		return result;
	}

	protected final int gridSlotX(int gridX) {
		return this.panelX + CONTENT_X_OFFSET + (gridX - 1) * SLOT_SIZE;
	}

	protected final int gridSlotY(int gridY) {
		return this.panelY + CONTENT_Y_OFFSET + GRID_TOP_PADDING + (gridY - 1) * SLOT_SIZE;
	}

	protected AbstractContainerMenu getActiveMenu() {
		return this.minecraft != null && this.minecraft.player != null
				? this.minecraft.player.inventoryMenu
				: null;
	}

	protected final ItemStack getCarriedStack() {
		AbstractContainerMenu menu = getActiveMenu();
		return menu != null ? menu.getCarried() : ItemStack.EMPTY;
	}

	private int toMenuSlotId(AbstractContainerMenu menu, int row, int col) {
		if (menu instanceof InventoryMenu || menu == null) {
			return row == 3
					? InventoryMenu.USE_ROW_SLOT_START + col
					: InventoryMenu.INV_SLOT_START + row * 9 + col;
		}
		int containerSlots = menu.slots.size() - 36;
		if (containerSlots < 0) {
			return -1;
		}
		return row == 3
				? containerSlots + 27 + col
				: containerSlots + row * 9 + col;
	}

	private int hoveredMenuSlotId(double mx, double my) {
		AbstractContainerMenu menu = getActiveMenu();
		int baseX = this.panelX + INV_X_OFFSET;
		int baseY = this.panelY + this.invYOffset;
		for (int row = 0; row < 4; row++) {
			int slotY = baseY + row * SLOT_SIZE + (row == 3 ? HOTBAR_GAP : 0);
			for (int col = 0; col < 9; col++) {
				int slotX = baseX + col * SLOT_SIZE;
				if (isInside(mx, my, slotX + 1, slotY + 1, 16, 16)) {
					return toMenuSlotId(menu, row, col);
				}
			}
		}
		return -1;
	}

	protected final void clickContainerSlot(int menuSlotId, int button, ContainerInput inputType) {
		AbstractContainerMenu menu = getActiveMenu();
		if (this.minecraft == null || this.minecraft.gameMode == null || this.minecraft.player == null || menu == null) {
			return;
		}
		this.minecraft.gameMode.handleContainerInput(
				menu.containerId,
				menuSlotId,
				button,
				inputType,
				this.minecraft.player
		);
	}

	protected final void playClickSound() {
		if (this.minecraft != null) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
		}
	}

	protected static boolean isInside(double mx, double my, int x, int y, int w, int h) {return mx >= x && mx < x + w && my >= y && my < y + h;}
	protected static int centeredOrigin(int outerStart, int outerSize, int innerSize) {return outerStart + (outerSize - innerSize) / 2;}
}
