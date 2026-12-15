package mc.warden.client.gui.base.screens.templates;

import mc.warden.client.gui.base.screens.ServerScreen;

import mc.warden.client.gui.SignSearchBridge;
import mc.warden.client.gui.base.widgets.SearchPopup;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SignItem;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public abstract class SearchableScreen extends ServerScreen {
	protected SearchPopup searchPopup;

	protected SearchableScreen(
			AbstractContainerMenu menu,
			Inventory playerInventory,
			Component title,
			int gridRows,
			int extraMiddleHeight
	) {
		super(menu, playerInventory, title, gridRows, extraMiddleHeight);
	}

	protected final void attachSearchPopup(SearchPopup popup) {
		this.searchPopup = popup;
	}
	protected final void attachSignSearch(
			List<String> recentSearches,
			Supplier<List<Integer>> candidateSlotsSupplier,
			UnaryOperator<String> nameNormalizer
	) {
		attachSearchPopup(new SearchPopup(
				query -> searchVisibleSlots(query, recentSearches, candidateSlotsSupplier.get(), nameNormalizer),
				query -> submitSignSearch(query, recentSearches),
				recentSearches::remove,
				this::updateLayoutForSearch
		));
	}

	protected final boolean tryToggleSearchPopup(List<Integer> utilSlots, double mx, double my) {
		if (this.searchPopup == null) {
			return false;
		}
		int clickedSlot = getUtilityBarSlotAt(utilSlots, mx, my);
		if (clickedSlot >= 0 && isSearchSignSlot(clickedSlot)) {
			playClickSound();
			this.searchPopup.toggle(this);
			return true;
		}
		return false;
	}

	protected final boolean tryToggleSubMenuSearchPopup(double mx, double my) {
		if (this.searchPopup == null) {
			return false;
		}
		int clickedSlot = getSubMenuSlotAt(mx, my);
		if (clickedSlot >= 0 && isSearchSignSlot(clickedSlot)) {
			playClickSound();
			this.searchPopup.toggle(this);
			return true;
		}
		return false;
	}

	protected boolean isSearchSignSlot(int slotIndex) {
		ItemStack stack = this.menu.getSlot(slotIndex).getItem();
		return !stack.isEmpty() && (stack.getItem() instanceof SignItem
				|| stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains("search"));
	}

	private void submitSignSearch(String query, List<String> recentSearches) {
		String trimmed = query == null ? "" : query.trim();
		if (trimmed.isEmpty()) return;

		int searchSlot = findSearchSignSlot();
		if (searchSlot < 0) return;

		recentSearches.remove(trimmed);
		recentSearches.add(0, trimmed);
		if (recentSearches.size() > 10) {
			recentSearches.remove(recentSearches.size() - 1);
		}
		this.searchPopup.setOpen(this, false);
		SignSearchBridge.queueSearch(trimmed);
		clickServerButton(searchSlot, 0, ContainerInput.PICKUP);
	}

	private int findSearchSignSlot() {
		for (int slot : getSubMenuUtilitySlots()) {
			if (isSearchSignSlot(slot)) {
				return slot;
			}
		}
		int total = getContainerSlotCount();
		for (int i = 0; i < total; i++) {
			if (isSearchSignSlot(i)) {
				return i;
			}
		}
		return -1;
	}

	private List<SearchPopup.Entry> searchVisibleSlots(
			String query,
			List<String> recentSearches,
			List<Integer> candidateSlots,
			UnaryOperator<String> nameNormalizer
	) {
		String lower = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
		List<SearchPopup.Entry> entries = new ArrayList<>();
		if (lower.isEmpty()) {
			for (String recent : recentSearches) {
				entries.add(new SearchPopup.Entry(recent, new ItemStack(Items.OAK_SIGN)));
			}
			return entries;
		}
		Set<String> seen = new LinkedHashSet<>();
		for (int slot : candidateSlots) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty() || isGlassPane(stack)) continue;
			String name = nameNormalizer.apply(stack.getHoverName().getString().trim());
			if (!name.isEmpty() && name.toLowerCase(Locale.ROOT).contains(lower) && seen.add(name)) {
				entries.add(new SearchPopup.Entry(name, stack));
			}
		}
		return entries;
	}

	protected int searchMinPanelX() {
		return 4;
	}
	protected int searchPopupY() {
		return this.panelY + TAB_START_Y_OFFSET;
	}

	@Override
	protected void init() {
		super.init();
		if (this.searchPopup == null) {
			return;
		}
		updateLayoutForSearch();
		this.addRenderableWidget(this.searchPopup.init(
				this.font,
				this.panelX + PANEL_WIDTH + SearchPopup.GAP,
				searchPopupY(),
				this.width,
				this.height
		));
	}

	protected final void updateLayoutForSearch() {
		if (this.searchPopup == null) {
			return;
		}
		int centeredX = centeredOrigin(0, this.width, PANEL_WIDTH);
		if (!this.searchPopup.isOpen()) {
			this.panelX = centeredX;
		} else {
			int minPanelX = searchMinPanelX();
			int maxPanelX = this.width - PANEL_WIDTH - SearchPopup.GAP - SearchPopup.DEFAULT_WIDTH - 4;
			this.panelX = Math.max(minPanelX, Math.min(centeredX, maxPanelX));
		}
		this.leftPos = this.panelX;
		this.searchPopup.updateBounds(
				this.panelX + PANEL_WIDTH + SearchPopup.GAP,
				searchPopupY(),
				this.width,
				this.height
		);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		if (this.searchPopup != null) {
			this.searchPopup.render(graphics, this.font, mouseX, mouseY);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.searchPopup != null && this.searchPopup.mouseClicked(this, event, doubleClick, this::playClickSound)) {
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (this.searchPopup != null) {
			this.searchPopup.mouseReleased();
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (this.searchPopup != null && this.searchPopup.mouseDragged(event.y())) {
			return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (this.searchPopup != null && this.searchPopup.mouseScrolled(mouseX, mouseY, verticalAmount)) {
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.searchPopup != null && this.searchPopup.keyPressed(this, event)) {
			return true;
		}
		return super.keyPressed(event);
	}
}
