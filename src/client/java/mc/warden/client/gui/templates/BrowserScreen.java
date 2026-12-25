package mc.warden.client.gui.templates;

import mc.warden.client.data.ItemCatalog;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.widgets.SearchPopup;
import mc.warden.client.gui.base.widgets.SideTab;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiPredicate;

public class BrowserScreen extends SkyGuiScreen {
	private static final int CHEST_54_SLOTS = 54;
	private static final int BROWSER_ROWS = 4;
	private static final int BROWSER_COLS = 6;
	private static final int BROWSER_START_ROW = 1;
	private static final int BROWSER_START_COL = 2;

	private static final int TAB_WIDTH = 27;
	private static final int TAB_HEIGHT = 22;
	private static final int TAB_STEP = 23;
	private static final int TAB_OVERLAP = 5;
	private static final int TAB_START_Y_OFFSET = 14;
	private static final String TAB_ID_PREFIX = "slot_";

	public record Spec(
			ItemCatalog catalog,
			int[] leftTabSlots,
			int rightTabSlot,
			int[] utilitySlots,
			int sixRowGridRows,
			BiPredicate<AbstractContainerMenu, Component> browserActive
	) {
		public static Spec bazaar(ItemCatalog catalog) {
			return new Spec(
					catalog,
					new int[]{0, 9, 18, 27, 36},
					45,
					new int[]{46, 47, 48, 50, 51, 52, 53},
					5,
					(menu, title) -> hasSixRowChest(menu) && isBazaarCategoryBrowserMenu(menu)
			);
		}

		public static boolean isBazaarCategoryBrowserMenu(AbstractContainerMenu menu) {
			if (menu == null || menu.slots.size() < 46) {
				return false;
			}
			ItemStack firstTab = menu.getSlot(0).getItem();
			ItemStack secondTab = menu.getSlot(9).getItem();
			ItemStack divider = menu.getSlot(10).getItem();
			return !firstTab.isEmpty()
					&& !SlotItemHelper.isGlassPane(firstTab)
					&& !secondTab.isEmpty()
					&& !SlotItemHelper.isGlassPane(secondTab)
					&& SlotItemHelper.isGlassPane(divider);
		}

		public static Spec auction(ItemCatalog catalog) {
			return new Spec(
					catalog,
					new int[]{0, 9, 18, 27, 36, 45},
					48,
					new int[]{46, 49, 50, 51, 52, 53},
					3,
					(menu, title) -> {
						if (!hasSixRowChest(menu)) {
							return false;
						}
						String lower = title != null ? title.getString().toLowerCase(Locale.ROOT) : "";
						return lower.contains("auctions browser") || lower.contains("auctions:");
					}
			);
		}
	}

	private final Spec spec;
	private final List<SideTab> leftTabs = new ArrayList<>();
	private final List<SideTab> rightTabs = new ArrayList<>();

	private String activeTabId = "";
	private boolean browserLayout;
	private boolean serverTabsLoaded;
	private boolean itemsRecorded;
	private final Runnable catalogUpdateListener = () -> {
		SearchPopup popup = getAttachedSearchPopup();
		if (popup != null) {
			popup.refreshResults();
		}
	};

	public BrowserScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title, Spec spec) {
		super(
				menu,
				playerInventory,
				title,
				hasSixRowChest(menu) ? spec.sixRowGridRows() : computeFallbackRows(menu),
				UTILITY_BAR_EXTRA_HEIGHT
		);
		this.spec = spec;
		this.browserLayout = spec.browserActive().test(menu, title);
		attachSearchPopup(new SearchPopup(
				spec.catalog()::search,
				query -> submitSignSearch(query, spec.catalog()::addRecentSearch, spec.rightTabSlot()),
				spec.catalog()::removeRecentSearch,
				this::syncSearchPopupLayout
		));
	}

	private static boolean hasSixRowChest(AbstractContainerMenu menu) {
		return Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS) == CHEST_54_SLOTS;
	}

	private static int computeFallbackRows(AbstractContainerMenu menu) {
		int containerSlots = Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS);
		int upper = Math.max(1, containerSlots - GRID_COLS);
		return Math.clamp((upper + GRID_COLS - 1) / GRID_COLS, 1, 5);
	}

	@Override
	protected int searchPopupMinPanelX() {
		return (TAB_WIDTH - TAB_OVERLAP) + 4;
	}

	@Override
	protected int searchPopupYOffset() {
		return TAB_START_Y_OFFSET + TAB_HEIGHT + SearchPopup.GAP;
	}

	@Override
	protected void init() {
		if (this.browserLayout) {
			populateServerTabs();
			selectTabMatchingTitle();
		}
		this.spec.catalog().addUpdateListener(this.catalogUpdateListener);
		super.init();
	}

	@Override
	public void removed() {
		this.spec.catalog().removeUpdateListener(this.catalogUpdateListener);
		super.removed();
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		syncFromServerSlots();
	}

	private void syncFromServerSlots() {
		if (!this.serverTabsLoaded && this.spec.browserActive().test(this.menu, this.title)) {
			this.browserLayout = true;
			if (populateServerTabs()) {
				selectTabMatchingTitle();
				this.serverTabsLoaded = true;
			}
		}
		if (!this.itemsRecorded && recordVisibleItems() && getAttachedSearchPopup() != null) {
			this.itemsRecorded = true;
			getAttachedSearchPopup().refreshResults();
		}
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		if (this.browserLayout) {
			List<Integer> packed = collectRegionSlots(BROWSER_START_ROW, BROWSER_START_COL, BROWSER_ROWS, BROWSER_COLS);
			for (int i = 0; i < packed.size(); i++) {
				int row = i / GRID_COLS;
				int col = i % GRID_COLS;
				if (row >= this.gridRows) break;
				builder.placeGrid(packed.get(i), SlotRole.BUTTON, col, row, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
			}
			placeUtilitySlots(builder, this.spec.utilitySlots());
			return;
		}

		int upperEnd = Math.max(0, getContainerSlotCount() - GRID_COLS);
		layoutTrimmedRows(builder, upperEnd, stack -> !stack.isEmpty() && !SlotItemHelper.isFillerPane(stack));
		placeBottomUtilityBar(builder);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		syncFromServerSlots();
		super.extractRenderState(graphics, mouseX, mouseY, delta);
	}

	@Override
	protected void drawUpperFrame(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		drawTabs(graphics, false);
		super.drawUpperFrame(graphics, mouseX, mouseY);
		drawTabs(graphics, true);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		SideTab hoveredTab = findHoveredTab(mouseX, mouseY);
		if (hoveredTab != null) {
			if (this.browserLayout) {
				graphics.setTooltipForNextFrame(this.font, hoveredTab.icon(), mouseX, mouseY);
			} else {
				graphics.setTooltipForNextFrame(this.font, hoveredTab.label(), mouseX, mouseY);
			}
		}
	}

	private void drawTabs(GuiGraphicsExtractor graphics, boolean selectedPass) {
		for (int i = 0; i < this.leftTabs.size(); i++) {
			SideTab tab = this.leftTabs.get(i);
			boolean selected = tab.id().equals(this.activeTabId);
			if (selected != selectedPass) continue;
			GuiDrawer.drawSideTab(graphics, leftTabX(), tabY(i), TAB_WIDTH, TAB_HEIGHT, true, selected, tab.icon());
		}

		for (int i = 0; i < this.rightTabs.size(); i++) {
			SideTab tab = this.rightTabs.get(i);
			boolean selected = tab.id().equals(this.activeTabId);
			if (selected != selectedPass) continue;
			GuiDrawer.drawSideTab(graphics, rightTabX(), tabY(i), TAB_WIDTH, TAB_HEIGHT, false, selected, tab.icon());
		}
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0) {
			SideTab clicked = findHoveredTab(event.x(), event.y());
			if (clicked != null) {
				this.activeTabId = clicked.id();
				playClickSound();
				onTabSelected(clicked);
				return true;
			}
		}
		return false;
	}

	private void onTabSelected(SideTab tab) {
		SearchPopup popup = getAttachedSearchPopup();
		if (isSearchTab(tab)) {
			if (popup != null) {
				popup.toggle(this);
			}
			return;
		}
		if (popup != null) {
			popup.setOpen(this, false);
		}
		int targetSlot = parseTabSlot(tab.id());
		if (targetSlot >= 0 && targetSlot < getContainerSlotCount()) {
			clickHiddenButtonSlot(targetSlot, 0, ContainerInput.PICKUP);
			return;
		}
		int total = getContainerSlotCount();
		for (int i = 0; i < total; i++) {
			ItemStack stack = this.menu.getSlot(i).getItem();
			if (!stack.isEmpty() && tab.matches(stack.getHoverName().getString())) {
				clickHiddenButtonSlot(i, 0, ContainerInput.PICKUP);
				return;
			}
		}
	}

	private boolean isSearchTab(SideTab tab) {
		for (SideTab right : this.rightTabs) {
			if (right.id().equals(tab.id())) return true;
		}
		return tab.matches("search");
	}

	private boolean populateServerTabs() {
		List<SideTab> liveLeft = new ArrayList<>(this.spec.leftTabSlots().length);
		for (int slot : this.spec.leftTabSlots()) {
			SideTab tab = createTabFromSlot(slot);
			if (tab != null) liveLeft.add(tab);
		}
		int rightSlot = this.spec.rightTabSlot();
		SideTab rightTab = rightSlot >= 0 ? createTabFromSlot(rightSlot) : null;
		if (liveLeft.isEmpty() && rightTab == null) {
			return false;
		}
		this.leftTabs.clear();
		this.leftTabs.addAll(liveLeft);
		this.rightTabs.clear();
		if (rightTab != null) {
			this.rightTabs.add(rightTab);
		}
		return liveLeft.size() == this.spec.leftTabSlots().length && (rightSlot < 0 || rightTab != null);
	}

	private SideTab createTabFromSlot(int slot) {
		if (slot < 0 || slot >= getContainerSlotCount()) {
			return null;
		}
		ItemStack stack = this.menu.getSlot(slot).getItem();
		if (stack.isEmpty() || SlotItemHelper.isGlassPane(stack)) {
			return null;
		}
		Component name = stack.getHoverName();
		return new SideTab(
				TAB_ID_PREFIX + slot,
				stack.copy(),
				name,
				List.of(name.getString().toLowerCase(Locale.ROOT))
		);
	}

	private void selectTabMatchingTitle() {
		String titleText = this.title.getString();
		for (SideTab tab : this.leftTabs) {
			if (tab.matches(titleText)) {
				this.activeTabId = tab.id();
				return;
			}
		}
		for (SideTab tab : this.rightTabs) {
			if (tab.matches(titleText)) {
				this.activeTabId = tab.id();
				return;
			}
		}
	}

	private boolean recordVisibleItems() {
		boolean recordedAny = false;
		if (this.browserLayout) {
			for (int slot : collectRegionSlots(BROWSER_START_ROW, BROWSER_START_COL, BROWSER_ROWS, BROWSER_COLS)) {
				this.spec.catalog().record(this.menu.getSlot(slot).getItem());
				recordedAny = true;
			}
		} else {
			int upperEnd = Math.max(0, getContainerSlotCount() - GRID_COLS);
			for (int i = 0; i < upperEnd; i++) {
				ItemStack stack = this.menu.getSlot(i).getItem();
				if (!stack.isEmpty() && !SlotItemHelper.isFillerPane(stack)) {
					this.spec.catalog().record(stack);
					recordedAny = true;
				}
			}
		}
		return recordedAny;
	}

	private List<Integer> collectRegionSlots(int startRow, int startCol, int rows, int cols) {
		List<Integer> slots = new ArrayList<>(rows * cols);
		int total = getContainerSlotCount();
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				int serverSlot = (startRow + r) * GRID_COLS + (startCol + c);
				if (serverSlot >= total) continue;
				ItemStack stack = this.menu.getSlot(serverSlot).getItem();
				if (!stack.isEmpty() && !SlotItemHelper.isGlassPane(stack)) {
					slots.add(serverSlot);
				}
			}
		}
		return slots;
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

	private int leftTabX() {
		return this.leftPos - TAB_WIDTH + TAB_OVERLAP;
	}

	private int rightTabX() {
		return this.leftPos + PANEL_WIDTH - TAB_OVERLAP;
	}

	private int tabY(int index) {
		return this.topPos + TAB_START_Y_OFFSET + index * TAB_STEP;
	}

	private static int parseTabSlot(String tabId) {
		if (tabId == null || !tabId.startsWith(TAB_ID_PREFIX)) {
			return -1;
		}
		try {
			return Integer.parseInt(tabId.substring(TAB_ID_PREFIX.length()));
		} catch (NumberFormatException ignored) {
			return -1;
		}
	}
}
