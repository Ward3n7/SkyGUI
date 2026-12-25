package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.widgets.SearchPopup;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import mc.warden.client.gui.templates.SimpleGridScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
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

public class StorageBagScreen extends SkyGuiScreen {
	private static final int MAX_RECENT_SEARCHES = 10;
	private static final List<String> RECENT_SEARCHES = new ArrayList<>();

	private final boolean accessoryBag;

	public StorageBagScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, SimpleGridScreen.computeRows(menu, true), UTILITY_BAR_EXTRA_HEIGHT);
		this.accessoryBag = title != null && title.getString().toLowerCase(Locale.ROOT).contains("accessory bag");
		if (this.accessoryBag) {
			attachSearchPopup(new SearchPopup(
					this::searchVisibleSlots,
					this::handleSearchSubmit,
					RECENT_SEARCHES::remove,
					this::syncSearchPopupLayout
			));
		}
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int upperEnd = Math.max(0, total - GRID_COLS);

		if (this.accessoryBag) {
			for (int c = 0; c < Math.min(GRID_COLS, upperEnd); c++) {
				if (isValidActionSlot(c)) {
					builder.set(c, SlotRole.BUTTON, CONTENT_X_OFFSET + c * SLOT_SIZE + SLOT_PADDING, CONTENT_Y_OFFSET + SLOT_PADDING, false);
				}
			}
			for (int r = 1; r < this.gridRows; r++) {
				for (int c = 1; c < GRID_COLS - 1; c++) {
					int slot = r * GRID_COLS + c;
					if (slot >= upperEnd) continue;
					builder.placeGrid(slot, inputOrButtonForStack(this.menu.getSlot(slot).getItem()), c, r, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
				}
			}
		} else {
			for (int slot = 0; slot < upperEnd; slot++) {
				int r = slot / GRID_COLS;
				int c = slot % GRID_COLS;
				if (r >= this.gridRows) break;
				builder.placeGrid(slot, inputOrButtonForStack(this.menu.getSlot(slot).getItem()), c, r, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
			}
		}

		placeBottomUtilityBar(builder);
	}

	@Override
	protected void drawContentExtras(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		if (this.accessoryBag) {
			int upperEnd = Math.max(0, getContainerSlotCount() - GRID_COLS);
			drawRaisedButtonForRange(graphics, mouseX, mouseY, 0, Math.min(GRID_COLS, upperEnd));
		}
	}

	@Override
	protected boolean handleCustomClick(MouseButtonEvent event, boolean doubleClick) {
		if (!this.accessoryBag) {
			return false;
		}
		int upperEnd = Math.max(0, getContainerSlotCount() - GRID_COLS);
		if (playClickIfSlotRangeHit(event.x(), event.y(), 0, Math.min(GRID_COLS, upperEnd))) {
			return false;
		}
		return handleSearchSignClick(event);
	}

	private void handleSearchSubmit(String query) {
		submitSignSearch(query, trimmed -> {
			RECENT_SEARCHES.remove(trimmed);
			RECENT_SEARCHES.add(0, trimmed);
			if (RECENT_SEARCHES.size() > MAX_RECENT_SEARCHES) {
				RECENT_SEARCHES.remove(RECENT_SEARCHES.size() - 1);
			}
		});
	}

	private List<SearchPopup.Entry> searchVisibleSlots(String query) {
		String lower = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
		List<SearchPopup.Entry> entries = new ArrayList<>();
		if (lower.isEmpty()) {
			for (String recent : RECENT_SEARCHES) {
				entries.add(new SearchPopup.Entry(recent, new ItemStack(Items.OAK_SIGN)));
			}
			return entries;
		}
		Set<String> seen = new LinkedHashSet<>();
		int upperEnd = Math.max(0, getContainerSlotCount() - GRID_COLS);
		for (int r = 1; r < this.gridRows; r++) {
			for (int c = 1; c < GRID_COLS - 1; c++) {
				int slot = r * GRID_COLS + c;
				if (slot >= upperEnd) continue;
				ItemStack stack = this.menu.getSlot(slot).getItem();
				if (stack.isEmpty() || SlotItemHelper.isGlassPane(stack)) continue;
				String name = stack.getHoverName().getString().trim();
				if (!name.isEmpty() && name.toLowerCase(Locale.ROOT).contains(lower) && seen.add(name)) {
					entries.add(new SearchPopup.Entry(name, stack));
				}
			}
		}
		return entries;
	}
}
