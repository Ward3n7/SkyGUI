package mc.warden.client.gui.base.screens.templates;

import mc.warden.client.data.ItemCatalog;
import mc.warden.client.gui.SignSearchBridge;
import mc.warden.client.gui.base.widgets.SearchPopup;
import mc.warden.client.gui.base.widgets.SideTab;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Locale;

public abstract class TabbedBrowserScreen extends SearchableScreen {
	protected static final int CHEST_54_SLOTS = 54;
	protected static final int BROWSER_ROWS = 4;
	protected static final int BROWSER_COLS = 6;
	protected static final int BROWSER_START_ROW = 1;
	protected static final int BROWSER_START_COL = 2;

	private final ItemCatalog catalog;
	private final int[] leftTabSlots;
	private final int rightTabSlot;
	private final int[] utilitySlots;

	private boolean browserLayout;
	private boolean serverTabsLoaded;
	private boolean itemsRecorded;

	protected TabbedBrowserScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title,
			int gridRows,
			boolean browserLayout,
			ItemCatalog catalog,
			int[] leftTabSlots,
			int rightTabSlot,
			int[] utilitySlots
	) {
		super(menu, playerInventory, title, gridRows, UTILITY_BAR_EXTRA_HEIGHT);
		this.browserLayout = browserLayout;
		this.catalog = catalog;
		this.leftTabSlots = leftTabSlots;
		this.rightTabSlot = rightTabSlot;
		this.utilitySlots = utilitySlots;

		attachSearchPopup(new SearchPopup(
				catalog::search,
				this::submitSearch,
				catalog::removeRecentSearch,
				this::updateLayoutForSearch
		));
	}

	protected static boolean hasSixRowChest(AbstractContainerMenu menu) {
		return Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS) == CHEST_54_SLOTS;
	}

	protected static int computeFallbackRows(AbstractContainerMenu menu) {
		int containerSlots = Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS);
		return Math.clamp((containerSlots + GRID_COLS - 1) / GRID_COLS, 1, 6);
	}

	protected boolean isBrowserActive(AbstractContainerMenu menu) {
		return this.browserLayout;
	}
	@Override
	protected int searchMinPanelX() {
		return (TAB_WIDTH - TAB_OVERLAP) + 4;
	}
	@Override
	protected int searchPopupY() {
		return this.panelY + TAB_START_Y_OFFSET + TAB_HEIGHT + SearchPopup.GAP;
	}
	@Override
	protected void containerTick() {
		super.containerTick();
		syncFromServerSlots();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		syncFromServerSlots();
		super.extractRenderState(graphics, mouseX, mouseY, delta);
	}
	@Override
	protected void setupTabs() {
		if (this.browserLayout) {
			populateServerTabs(this.leftTabSlots, this.rightTabSlot);
		}
	}

	private void syncFromServerSlots() {
		if (!this.serverTabsLoaded && isBrowserActive(this.menu)) {
			this.browserLayout = true;
			if (populateServerTabs(this.leftTabSlots, this.rightTabSlot)) {
				selectTabMatchingTitle();
				this.serverTabsLoaded = true;
			}
		}
		if (!this.itemsRecorded && recordVisibleItems()) {
			this.itemsRecorded = true;
			this.searchPopup.refreshResults();
		}
	}

	private boolean recordVisibleItems() {
		boolean recordedAny = false;
		if (this.browserLayout) {
			for (int slot : collectRegionSlots(BROWSER_START_ROW, BROWSER_START_COL, BROWSER_ROWS, BROWSER_COLS)) {
				this.catalog.record(this.menu.getSlot(slot).getItem());
				recordedAny = true;
			}
		} else {
			for (List<Integer> row : getSubMenuRows()) {
				for (int slot : row) {
					this.catalog.record(this.menu.getSlot(slot).getItem());
					recordedAny = true;
				}
			}
		}
		return recordedAny;
	}

	@Override
	protected void drawTabTooltip(GuiGraphicsExtractor graphics, SideTab tab, int mouseX, int mouseY) {
		if (this.browserLayout) {
			graphics.setTooltipForNextFrame(this.font, tab.icon(), mouseX, mouseY);
		} else {
			super.drawTabTooltip(graphics, tab, mouseX, mouseY);
		}
	}

	@Override
	protected void initDefaultTab() {
		selectTabMatchingTitle();
	}
	@Override
	protected void onTabSelected(SideTab tab) {
		if (isSearchTab(tab)) {
			this.searchPopup.toggle(this);
			return;
		}
		this.searchPopup.setOpen(this, false);
		clickMatchingServerTabSlot(tab);
	}

	private boolean isSearchTab(SideTab tab) {
		for (SideTab right : getRightTabs()) {
			if (right.id().equals(tab.id())) return true;
		}
		return tab.matches("search");
	}

	private void submitSearch(String query) {
		String trimmed = query == null ? "" : query.trim();
		if (trimmed.isEmpty()) return;
		int searchSlot = findSearchSlot();
		if (searchSlot < 0) return;
		this.catalog.addRecentSearch(trimmed);
		this.searchPopup.setOpen(this, false);
		SignSearchBridge.queueSearch(trimmed);
		clickServerButton(searchSlot, 0, ContainerInput.PICKUP);
	}

	private int findSearchSlot() {
		if (getContainerSlotCount() > this.rightTabSlot) {
			ItemStack slotItem = this.menu.getSlot(this.rightTabSlot).getItem();
			if (!slotItem.isEmpty() && slotItem.getItem() == Items.OAK_SIGN) {
				return this.rightTabSlot;
			}
		}
		int total = getContainerSlotCount();
		for (int i = 0; i < total; i++) {
			ItemStack stack = this.menu.getSlot(i).getItem();
			if (!stack.isEmpty() && stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains("search")) {
				return i;
			}
		}
		return -1;
	}

	@Override
	protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		if (!this.browserLayout) {
			ItemStack hovered = renderSubMenuSlots(graphics, mouseX, mouseY);
			ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
			return !util.isEmpty() ? util : hovered;
		}

		ItemStack hovered = renderPackedSlots(
				graphics,
				collectRegionSlots(BROWSER_START_ROW, BROWSER_START_COL, BROWSER_ROWS, BROWSER_COLS),
				mouseX,
				mouseY
		);
		ItemStack util = renderUtilityBar(graphics, collectValidSlots(this.utilitySlots), mouseX, mouseY);
		return !util.isEmpty() ? util : hovered;
	}

	@Override
	protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
		ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
		if (!this.browserLayout) {
			return handleSubMenuSlotClick(mx, my, button, inputType)
					|| handleUtilityBarClick(getSubMenuUtilitySlots(), mx, my, button, inputType);
		}
		return handlePackedSlotClick(
				collectRegionSlots(BROWSER_START_ROW, BROWSER_START_COL, BROWSER_ROWS, BROWSER_COLS),
				mx,
				my,
				button,
				inputType
		) || handleUtilityBarClick(collectValidSlots(this.utilitySlots), mx, my, button, inputType);
	}
}
