package mc.warden.client.gui.core;

import mc.warden.client.config.SkyGuiConfig;
import mc.warden.client.gui.ScreenRegistry;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.widgets.SearchPopup;
import mc.warden.client.gui.base.widgets.SlimScrollbar;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.input.KeyEvent;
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

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public abstract class SkyGuiScreen extends ContainerScreen {
	public record ScrollbarRegion(
			SlimScrollbar scrollbar,
			int trackX,
			int trackY,
			int trackWidth,
			int trackHeight,
			int viewportX,
			int viewportY,
			int viewportWidth,
			int viewportHeight,
			int maxScroll,
			int visibleCount,
			int totalCount,
			int wheelStep
	) {}

	public static final int PANEL_WIDTH = 176;
	public static final int CONTENT_X_OFFSET = 7;
	public static final int CONTENT_Y_OFFSET = 14;
	public static final int CONTENT_WIDTH = 162;

	public static final int GRID_COLS = 9;
	public static final int SLOT_SIZE = 18;
	public static final int SLOT_INNER_SIZE = 16;
	public static final int SLOT_PADDING = 1;
	public static final int HOTBAR_GAP = 4;
	public static final int PLAYER_INV_SLOTS = 36;
	public static final int INV_SECTION_GAP = 11;
	public static final int INV_BOTTOM_HEIGHT = 82;
	public static final int HEADER_TEXT_COLOR = 0xFF404040;

	public static final int UTILITY_BTN_SIZE = 18;
	public static final int UTILITY_BTN_GAP = 2;
	public static final int UTILITY_BAR_TOP_GAP = 6;
	public static final int UTILITY_BAR_EXTRA_HEIGHT = 18;

	protected final int gridRows;
	protected final int contentHeight;
	protected final int invYOffset;
	protected final int extraMiddleHeight;
	protected final int upperPanelWidth;

	private final SearchPopupController searchController = new SearchPopupController();
	private SlotLayout currentLayout;

	protected SkyGuiScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title,
			int gridRows,
			int extraMiddleHeight
	) {
		this(menu, playerInventory, title, gridRows, extraMiddleHeight, PANEL_WIDTH);
	}

	protected SkyGuiScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title,
			int gridRows,
			int extraMiddleHeight,
			int upperPanelWidth
	) {
		super((ChestMenu) menu, playerInventory, title);
		this.gridRows = Math.max(1, gridRows);
		this.extraMiddleHeight = Math.max(0, extraMiddleHeight);
		this.upperPanelWidth = Math.max(PANEL_WIDTH, upperPanelWidth);
		this.contentHeight = this.gridRows * SLOT_SIZE;
		this.invYOffset = CONTENT_Y_OFFSET + this.contentHeight + INV_SECTION_GAP + this.extraMiddleHeight;
		this.imageHeight = this.invYOffset + INV_BOTTOM_HEIGHT;
		this.currentLayout = SlotLayout.builder(getContainerSlotCount()).build();
	}

	protected abstract void buildLayout(SlotLayout.Builder builder);

	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}

	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		return false;
	}

	protected ScrollbarRegion activeScrollbarRegion() {
		return null;
	}

	protected void onScrollbarDragged(ScrollbarRegion region, int previousOffset) {}

	protected void onScrollbarScrolled(ScrollbarRegion region, boolean scrollUp) {
		region.scrollbar().scrollBy(scrollUp ? -region.wheelStep() : region.wheelStep(), region.maxScroll());
	}

	protected final void renderScrollbar(GuiGraphicsExtractor graphics, ScrollbarRegion region) {
		if (region == null) {
			return;
		}
		region.scrollbar().render(
				graphics,
				region.trackX(),
				region.trackY(),
				region.trackWidth(),
				region.trackHeight(),
				region.maxScroll(),
				region.visibleCount(),
				region.totalCount()
		);
	}

	protected void syncPanelOrigin() {
		if (!this.searchController.isAttached()) {
			return;
		}
		this.leftPos = this.searchController.computeAdjustedPanelLeft(this.width, searchPopupMinPanelX());
		this.searchController.updateBounds(this.leftPos, this.topPos, searchPopupYOffset(), this.width, this.height);
	}

	protected final void attachSearchPopup(SearchPopup popup) {
		this.searchController.attach(popup);
	}

	protected final SearchPopup getAttachedSearchPopup() {
		return this.searchController.popup();
	}

	protected final void syncSearchPopupLayout() {
		syncPanelOrigin();
		rebuildAndSyncSlots();
	}

	protected int searchPopupMinPanelX() {
		return 4;
	}

	protected int searchPopupYOffset() {
		return CONTENT_Y_OFFSET;
	}

	protected final boolean isSearchSignSlot(int slotIndex) {
		return SearchPopupController.isSearchSignSlot(this.menu, slotIndex, getContainerSlotCount());
	}

	protected final boolean handleSearchSignClick(MouseButtonEvent event) {
		return this.searchController.handleSearchSignClick(
				this, this.currentLayout, this.menu, getContainerSlotCount(), event, this::playClickSound
		);
	}

	protected final boolean submitSignSearch(String query, Consumer<String> onRecordRecent, int... preferredSignSlots) {
		return this.searchController.submitSignSearch(
				this,
				this.menu,
				getContainerSlotCount(),
				query,
				onRecordRecent,
				slot -> clickHiddenButtonSlot(slot, 0, ContainerInput.PICKUP),
				preferredSignSlots
		);
	}

	protected final int findSearchSignSlot(int... preferredSlots) {
		return SearchPopupController.findSearchSignSlot(this.menu, getContainerSlotCount(), preferredSlots);
	}

	protected final boolean isValidActionSlot(int slotIndex) {
		return ContainerLayoutHelper.isValidActionSlot(this.menu, slotIndex, getContainerSlotCount());
	}

	protected final List<Integer> collectUtilityRange(int startInclusive, int endExclusive) {
		return ContainerLayoutHelper.collectRange(this.menu, startInclusive, endExclusive, getContainerSlotCount());
	}

	protected final List<Integer> collectValidUtilitySlots(int... candidateSlots) {
		return ContainerLayoutHelper.collectValidSlots(this.menu, getContainerSlotCount(), candidateSlots);
	}

	protected final List<Integer> collectBottomUtilitySlots() {
		return ContainerLayoutHelper.collectBottomRow(this.menu, getContainerSlotCount());
	}

	protected final void placeUtilitySlots(SlotLayout.Builder builder, List<Integer> utilSlots) {
		ContainerLayoutHelper.placeUtilitySlots(this.menu, builder, utilSlots, getContainerSlotCount(), utilityBarY());
	}

	protected final void placeUtilitySlots(SlotLayout.Builder builder, int... candidateSlots) {
		placeUtilitySlots(builder, collectValidUtilitySlots(candidateSlots));
	}

	protected final void placeBottomUtilityBar(SlotLayout.Builder builder) {
		placeUtilitySlots(builder, collectBottomUtilitySlots());
	}

	public static boolean isPreviousPageButton(int slotIndex, int totalSlots, boolean isArrow, String lowerName) {
		return ContainerLayoutHelper.isPreviousPageButton(slotIndex, totalSlots, isArrow, lowerName);
	}

	public static boolean isNextPageButton(int slotIndex, int totalSlots, boolean isArrow, String lowerName) {
		return ContainerLayoutHelper.isNextPageButton(slotIndex, totalSlots, isArrow, lowerName);
	}

	protected final void layoutTrimmedRows(SlotLayout.Builder builder, int upperEnd, Predicate<ItemStack> visiblePredicate) {
		ContainerLayoutHelper.layoutTrimmedRows(this.menu, builder, upperEnd, this.contentHeight, visiblePredicate);
	}

	protected final SlotRole inputOrButtonForStack(ItemStack stack) {
		return (!stack.isEmpty() && SlotItemHelper.isGlassPane(stack) && this.menu.getCarried().isEmpty())
				? SlotRole.BUTTON
				: SlotRole.INPUT;
	}

	protected final void drawRaisedButtonForSlot(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int slot) {
		SlotLayout.SlotEntry entry = this.currentLayout.entryOf(slot);
		if (entry == null || !entry.role().isVisible()) {
			return;
		}
		int bx = this.leftPos + entry.x() - SLOT_PADDING;
		int by = this.topPos + entry.y() - SLOT_PADDING;
		GuiDrawer.drawRaisedButton(graphics, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE, isInside(mouseX, mouseY, bx, by, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE));
	}

	protected final void drawRaisedButtonForRange(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int startInclusive, int endExclusive) {
		int clampedEnd = Math.min(endExclusive, getContainerSlotCount());
		for (int i = Math.max(0, startInclusive); i < clampedEnd; i++) {
			SlotLayout.SlotEntry entry = this.currentLayout.entryOf(i);
			if (entry != null && entry.role() == SlotRole.BUTTON) {
				drawRaisedButtonForSlot(graphics, mouseX, mouseY, i);
			}
		}
	}

	protected final boolean isSlotEntryHit(double mx, double my, int slot) {
		SlotLayout.SlotEntry entry = this.currentLayout.entryOf(slot);
		if (entry == null || !entry.role().isVisible()) {
			return false;
		}
		return isInside(mx, my, this.leftPos + entry.x() - SLOT_PADDING, this.topPos + entry.y() - SLOT_PADDING, SLOT_SIZE, SLOT_SIZE);
	}

	protected final boolean playClickIfSlotRangeHit(double mx, double my, int startInclusive, int endExclusive) {
		int clampedEnd = Math.min(endExclusive, getContainerSlotCount());
		for (int i = Math.max(0, startInclusive); i < clampedEnd; i++) {
			SlotLayout.SlotEntry entry = this.currentLayout.entryOf(i);
			if (entry != null && entry.role() == SlotRole.BUTTON && isSlotEntryHit(mx, my, i)) {
				playClickSound();
				return true;
			}
		}
		return false;
	}

	protected final boolean playClickIfSlotsHit(double mx, double my, int... slots) {
		int total = getContainerSlotCount();
		for (int slot : slots) {
			if (slot >= 0 && slot < total && isSlotEntryHit(mx, my, slot)) {
				playClickSound();
				return true;
			}
		}
		return false;
	}

	protected void drawUpperFrame(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		int ux = upperPanelX();
		GuiDrawer.drawPanelBackground(graphics, ux, this.topPos, this.upperPanelWidth, upperPanelHeight());
		if (drawContentTray()) {
			GuiDrawer.drawRecessedBox(graphics, ux + CONTENT_X_OFFSET, this.topPos + CONTENT_Y_OFFSET, upperContentWidth(), boxHeight());
		}
		int titleRightLimit = SkyGuiConfig.isDebugMode()
				? SkyGuiDebugOverlay.buttonX(ux, this.upperPanelWidth) - 4
				: ux + this.upperPanelWidth - 8;
		int maxTitleW = Math.max(0, titleRightLimit - (ux + 8));
		String titleText = this.font.plainSubstrByWidth(this.title.getString(), maxTitleW);
		graphics.text(this.font, titleText, ux + 8, this.topPos + 5, HEADER_TEXT_COLOR, false);
	}

	protected boolean drawContentTray() {
		return false;
	}

	protected int boxHeight() {
		return this.contentHeight;
	}

	protected final int getContainerSlotCount() {
		return Math.max(0, this.menu.slots.size() - PLAYER_INV_SLOTS);
	}

	protected final SlotLayout getCurrentLayout() {
		return this.currentLayout;
	}

	protected final int upperPanelX() {
		return this.leftPos - (this.upperPanelWidth - PANEL_WIDTH) / 2;
	}

	protected final int upperPanelHeight() {
		return this.invYOffset + 2;
	}

	protected final int upperContentWidth() {
		return this.upperPanelWidth - CONTENT_X_OFFSET * 2;
	}

	protected final int utilityBarX(int count) {
		return ContainerLayoutHelper.utilityBarX(count);
	}

	protected final int utilityBarY() {
		return CONTENT_Y_OFFSET + boxHeight() + UTILITY_BAR_TOP_GAP;
	}

	private void drawUtilityBarDivider(GuiGraphicsExtractor graphics) {
		GuiDrawer.drawHorizontalDivider(
				graphics,
				upperPanelX() + 4,
				this.topPos + CONTENT_Y_OFFSET + boxHeight() + 2,
				this.upperPanelWidth - 8
		);
	}

	protected final void playClickSound() {
		if (this.minecraft != null) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
		}
	}

	protected final void clickSlotSafely(int slotIndex, int button, ContainerInput inputType) {
		if (slotIndex < 0 || slotIndex >= this.menu.slots.size()) {
			return;
		}
		Slot slot = this.menu.getSlot(slotIndex);
		this.slotClicked(slot, slot.index, button, inputType);
	}

	protected final void clickHiddenButtonSlot(int slotIndex, int button, ContainerInput inputType) {
		if (slotIndex < 0 || slotIndex >= this.menu.slots.size()) {
			return;
		}
		Slot slot = this.menu.getSlot(slotIndex);
		clickWithoutCursorGrab(slot, slot.index, button, inputType);
	}

	private void clickWithoutCursorGrab(Slot slot, int slotId, int button, ContainerInput type) {
		ItemStack beforeSlot = slot.getItem().copy();
		ItemStack beforeCarried = this.menu.getCarried().copy();
		super.slotClicked(slot, slotId, button, type);
		slot.set(beforeSlot);
		this.menu.setCarried(beforeCarried);
	}

	protected static boolean isInside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	public static int adjustSlotRenderX(GuiGraphicsExtractor graphics, int fallbackX) {
		return SlotRenderContext.adjustX(graphics, fallbackX);
	}

	public static int adjustSlotRenderY(GuiGraphicsExtractor graphics, int fallbackY) {
		return SlotRenderContext.adjustY(graphics, fallbackY);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		super.init();
		syncPanelOrigin();
		EditBox searchBox = this.searchController.initWidget(
				this.font, this.leftPos, this.topPos, searchPopupYOffset(), this.width, this.height
		);
		if (searchBox != null) {
			this.addRenderableWidget(searchBox);
			syncPanelOrigin();
		}
		rebuildAndSyncSlots();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		try {
			syncPanelOrigin();
			rebuildAndSyncSlots();
			super.extractRenderState(graphics, mouseX, mouseY, delta);
			this.searchController.render(graphics, this.font, mouseX, mouseY);
		} catch (RuntimeException e) {
			ScreenRegistry.fallbackToVanilla(this.minecraft, this.menu, this.title, getClass().getSimpleName(), e);
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		try {
			super.extractBackground(graphics, mouseX, mouseY, delta);
			drawUpperFrame(graphics, mouseX, mouseY);
			SkyGuiDebugOverlay.draw(graphics, this.font, upperPanelX(), this.upperPanelWidth, this.topPos, mouseX, mouseY);
			GuiDrawer.drawPlayerInventoryBackground(graphics, this.leftPos, this.topPos + this.invYOffset);

			for (SlotLayout.SlotEntry entry : this.currentLayout.entries()) {
				if (entry.role().isVisible() && entry.drawFrame()) {
					GuiDrawer.drawRecessedBox(
							graphics,
							this.leftPos + entry.x() - SLOT_PADDING,
							this.topPos + entry.y() - SLOT_PADDING,
							SLOT_SIZE,
							SLOT_SIZE
					);
				}
			}

			if (!this.currentLayout.utilitySlots().isEmpty()) {
				drawUtilityBarDivider(graphics);
				for (int slot : this.currentLayout.utilitySlots()) {
					drawRaisedButtonForSlot(graphics, mouseX, mouseY, slot);
				}
			}

			drawContentExtras(graphics, mouseX, mouseY);
		} catch (RuntimeException e) {
			ScreenRegistry.fallbackToVanilla(this.minecraft, this.menu, this.title, getClass().getSimpleName(), e);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}

	@Override
	protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
		if (slot.index >= 0 && slot.index < getContainerSlotCount()) {
			SlotLayout.SlotEntry entry = this.currentLayout.entryOf(slot.index);
			if (entry == null || !entry.role().isVisible()) {
				return;
			}
			slot.x = entry.x();
			slot.y = entry.y();
			SlotRenderContext.begin(entry, graphics);
			try {
				super.extractSlot(graphics, slot, mouseX, mouseY);
			} finally {
				SlotRenderContext.end();
			}
			return;
		}
		if (slot.x < 0 || slot.y < 0) {
			return;
		}
		super.extractSlot(graphics, slot, mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		try {
			if (SkyGuiDebugOverlay.handleClick(
					this.minecraft, this.menu, this.title, event.x(), event.y(), event.button(),
					upperPanelX(), this.upperPanelWidth, this.topPos, this::playClickSound)) {
				return true;
			}
			if (this.searchController.mouseClicked(this, event, doubleClick, this::playClickSound)) {
				return true;
			}
			ScrollbarRegion sb = activeScrollbarRegion();
			if (sb != null && event.button() == 0) {
				int prevOffset = sb.scrollbar().offset();
				if (sb.scrollbar().handleMouseDown(event.x(), event.y(), sb.trackX(), sb.trackY(), sb.trackWidth(), sb.trackHeight(), sb.maxScroll())) {
					onScrollbarDragged(sb, prevOffset);
					return true;
				}
			}
			if (handleCustomClick(event, doubleClick)) {
				return true;
			}
			if (event.button() == 0) {
				for (int slot : this.currentLayout.utilitySlots()) {
					if (isSlotEntryHit(event.x(), event.y(), slot)) {
						playClickSound();
						break;
					}
				}
			}
			return super.mouseClicked(event, doubleClick);
		} catch (RuntimeException e) {
			ScreenRegistry.fallbackToVanilla(this.minecraft, this.menu, this.title, getClass().getSimpleName(), e);
			return true;
		}
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.searchController.mouseReleased();
		ScrollbarRegion sb = activeScrollbarRegion();
		if (sb != null) {
			sb.scrollbar().handleMouseUp();
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (this.searchController.mouseDragged(event.y())) {
			return true;
		}
		ScrollbarRegion sb = activeScrollbarRegion();
		if (sb != null) {
			int prevOffset = sb.scrollbar().offset();
			if (sb.scrollbar().handleMouseDrag(event.y(), sb.trackY(), sb.trackHeight(), sb.maxScroll())) {
				onScrollbarDragged(sb, prevOffset);
				return true;
			}
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (this.searchController.mouseScrolled(mouseX, mouseY, verticalAmount)) {
			return true;
		}
		ScrollbarRegion sb = activeScrollbarRegion();
		if (sb != null
				&& sb.maxScroll() > 0
				&& verticalAmount != 0
				&& isInside(mouseX, mouseY, sb.viewportX(), sb.viewportY(), sb.viewportWidth(), sb.viewportHeight())) {
			onScrollbarScrolled(sb, verticalAmount > 0);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.searchController.keyPressed(this, event)) {
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	protected void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput type) {
		if (slot != null && slot.index >= 0 && slot.index < getContainerSlotCount()) {
			SlotRole role = this.currentLayout.roleOf(slot.index);
			if (role == SlotRole.HIDDEN || role == SlotRole.DISPLAY) {
				return;
			}
			if (role.blocksCursorGrab()) {
				clickWithoutCursorGrab(slot, slotId, mouseButton, type);
				return;
			}
		}
		super.slotClicked(slot, slotId, mouseButton, type);
	}

	protected final void rebuildAndSyncSlots() {
		int total = getContainerSlotCount();
		SlotLayout.Builder builder = SlotLayout.builder(total);
		buildLayout(builder);
		this.currentLayout = builder.build();
		ContainerLayoutHelper.syncMenuSlots(this.menu, this.currentLayout, total, this.invYOffset);
	}
}
