package mc.warden.client.gui.templates;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.widgets.SearchPopup;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import mc.warden.client.gui.core.SlotSelectors;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.UnaryOperator;

public class SearchGridScreen extends SkyGuiScreen {
	public enum LayoutMode {
		TRIMMED,
		ORIGINAL_GRID,
		PETS_GRID
	}

	private static final int PET_ROWS = 4;
	private static final int PET_COLS = 7;
	private static final int PET_START_ROW = 1;
	private static final int PET_START_COL = 1;
	private static final int MAX_RECENT_SEARCHES = 10;

	public record Spec(
			LayoutMode layoutMode,
			List<String> recentSearches,
			UnaryOperator<String> nameNormalizer
	) {
		public static Spec trimmed() {
			return new Spec(LayoutMode.TRIMMED, new ArrayList<>(), UnaryOperator.identity());
		}

		public static Spec originalGrid() {
			return new Spec(LayoutMode.ORIGINAL_GRID, new ArrayList<>(), UnaryOperator.identity());
		}

		public static Spec petsGrid() {
			return new Spec(LayoutMode.PETS_GRID, new ArrayList<>(), SlotItemHelper::stripLevelPrefix);
		}
	}

	private final Spec spec;

	public SearchGridScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title, Spec spec) {
		super(menu, playerInventory, title, computeRows(menu, spec.layoutMode()), UTILITY_BAR_EXTRA_HEIGHT);
		this.spec = spec;
		attachSearchPopup(new SearchPopup(
				this::searchVisibleSlots,
				this::handleSearchSubmit,
				this.spec.recentSearches()::remove,
				this::syncSearchPopupLayout
		));
	}

	private static int computeRows(AbstractContainerMenu menu, LayoutMode mode) {
		return mode == LayoutMode.PETS_GRID ? 1 + PET_ROWS : SimpleGridScreen.computeRows(menu, true);
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int upperEnd = Math.max(0, total - GRID_COLS);

		switch (this.spec.layoutMode()) {
			case TRIMMED -> layoutTrimmedRows(builder, upperEnd, this::isVisibleButton);
			case ORIGINAL_GRID -> layoutOriginal(builder, upperEnd);
			case PETS_GRID -> layoutPets(builder, total);
		}

		placeBottomUtilityBar(builder);
	}

	private void layoutOriginal(SlotLayout.Builder builder, int upperEnd) {
		for (int i = 0; i < upperEnd; i++) {
			if (isVisibleButton(this.menu.getSlot(i).getItem())) {
				builder.placeGrid(i, SlotRole.BUTTON, i % GRID_COLS, i / GRID_COLS, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
			}
		}
	}

	private void layoutPets(SlotLayout.Builder builder, int total) {
		int topEnd = Math.min(GRID_COLS, total);
		for (int c = 0; c < topEnd; c++) {
			if (isValidActionSlot(c)) {
				builder.placeGrid(c, SlotRole.BUTTON, c, 0, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
			}
		}
		for (int r = 0; r < PET_ROWS; r++) {
			for (int c = 0; c < PET_COLS; c++) {
				int slot = (PET_START_ROW + r) * GRID_COLS + (PET_START_COL + c);
				if (slot < total && isVisibleButton(this.menu.getSlot(slot).getItem())) {
					builder.placeGrid(slot, SlotRole.BUTTON, PET_START_COL + c, PET_START_ROW + r, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
				}
			}
		}
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		return handleSearchSignClick(event);
	}

	private boolean isVisibleButton(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		return this.spec.layoutMode() == LayoutMode.PETS_GRID
				? !SlotItemHelper.isGlassPane(stack)
				: !SlotItemHelper.isFillerPane(stack);
	}

	private void handleSearchSubmit(String query) {
		submitSignSearch(query, trimmed -> {
			List<String> recents = this.spec.recentSearches();
			recents.remove(trimmed);
			recents.add(0, trimmed);
			if (recents.size() > MAX_RECENT_SEARCHES) {
				recents.remove(recents.size() - 1);
			}
		});
	}

	private List<SearchPopup.Entry> searchVisibleSlots(String query) {
		String lower = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
		List<SearchPopup.Entry> entries = new ArrayList<>();
		if (lower.isEmpty()) {
			for (String recent : this.spec.recentSearches()) {
				entries.add(new SearchPopup.Entry(recent, new ItemStack(Items.OAK_SIGN)));
			}
			return entries;
		}
		Set<String> seen = new LinkedHashSet<>();
		for (int slot : collectCandidateSlots()) {
			ItemStack stack = this.menu.getSlot(slot).getItem();
			if (stack.isEmpty() || SlotItemHelper.isGlassPane(stack)) continue;
			String name = this.spec.nameNormalizer().apply(stack.getHoverName().getString().trim());
			if (!name.isEmpty() && name.toLowerCase(Locale.ROOT).contains(lower) && seen.add(name)) {
				entries.add(new SearchPopup.Entry(name, stack));
			}
		}
		return entries;
	}

	private List<Integer> collectCandidateSlots() {
		int total = getContainerSlotCount();
		if (this.spec.layoutMode() == LayoutMode.PETS_GRID) {
			List<Integer> candidates = new ArrayList<>(PET_ROWS * PET_COLS);
			for (int slot : SlotSelectors.region(PET_START_ROW, PET_START_COL, PET_ROWS, PET_COLS)) {
				if (slot < total) candidates.add(slot);
			}
			return candidates;
		}
		return SlotSelectors.range(0, Math.max(0, total - GRID_COLS));
	}
}
