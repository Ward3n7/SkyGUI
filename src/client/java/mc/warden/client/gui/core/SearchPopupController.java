package mc.warden.client.gui.core;

import mc.warden.client.gui.base.widgets.SearchPopup;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SignItem;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public final class SearchPopupController {
	private SearchPopup popup;

	public void attach(SearchPopup popup) {
		this.popup = popup;
	}

	public SearchPopup popup() {
		return this.popup;
	}

	public boolean isAttached() {
		return this.popup != null;
	}

	public int computeAdjustedPanelLeft(int screenWidth, int minPanelX) {
		int centeredX = Math.max(0, (screenWidth - SkyGuiScreen.PANEL_WIDTH) / 2);
		if (this.popup == null || !this.popup.isOpen()) {
			return centeredX;
		}
		int maxLeft = screenWidth - SkyGuiScreen.PANEL_WIDTH - SearchPopup.GAP - SearchPopup.DEFAULT_WIDTH - 4;
		return Math.max(minPanelX, Math.min(centeredX, maxLeft));
	}

	public void updateBounds(int leftPos, int topPos, int yOffset, int screenWidth, int screenHeight) {
		if (this.popup != null) {
			this.popup.updateBounds(
					leftPos + SkyGuiScreen.PANEL_WIDTH + SearchPopup.GAP,
					topPos + yOffset,
					screenWidth,
					screenHeight
			);
		}
	}

	public EditBox initWidget(Font font, int leftPos, int topPos, int yOffset, int screenWidth, int screenHeight) {
		if (this.popup == null) {
			return null;
		}
		return this.popup.init(
				font,
				leftPos + SkyGuiScreen.PANEL_WIDTH + SearchPopup.GAP,
				topPos + yOffset,
				screenWidth,
				screenHeight
		);
	}

	public void render(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
		if (this.popup != null) {
			this.popup.render(graphics, font, mouseX, mouseY);
		}
	}

	public boolean mouseClicked(SkyGuiScreen screen, MouseButtonEvent event, boolean doubleClick, Runnable playClick) {
		return this.popup != null && this.popup.mouseClicked(screen, event, doubleClick, playClick);
	}

	public void mouseReleased() {
		if (this.popup != null) {
			this.popup.mouseReleased();
		}
	}

	public boolean mouseDragged(double mouseY) {
		return this.popup != null && this.popup.mouseDragged(mouseY);
	}

	public boolean mouseScrolled(double mouseX, double mouseY, double verticalAmount) {
		return this.popup != null && this.popup.mouseScrolled(mouseX, mouseY, verticalAmount);
	}

	public boolean keyPressed(SkyGuiScreen screen, KeyEvent event) {
		return this.popup != null && this.popup.keyPressed(screen, event);
	}

	public static boolean isSearchSignSlot(AbstractContainerMenu menu, int slotIndex, int containerSlots) {
		if (menu == null || slotIndex < 0 || slotIndex >= containerSlots) {
			return false;
		}
		ItemStack stack = menu.getSlot(slotIndex).getItem();
		return !stack.isEmpty() && (stack.getItem() instanceof SignItem
				|| stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains("search"));
	}

	public static int findSearchSignSlot(AbstractContainerMenu menu, int containerSlots, int... preferredSlots) {
		if (menu == null) {
			return -1;
		}
		for (int preferred : preferredSlots) {
			if (preferred >= 0 && preferred < containerSlots) {
				ItemStack stack = menu.getSlot(preferred).getItem();
				if (!stack.isEmpty() && stack.getItem() instanceof SignItem) {
					return preferred;
				}
			}
		}
		int bottomStart = Math.max(0, containerSlots - SkyGuiScreen.GRID_COLS);
		for (int i = bottomStart; i < containerSlots; i++) {
			if (isSearchSignSlot(menu, i, containerSlots)) {
				return i;
			}
		}
		for (int i = 0; i < bottomStart; i++) {
			if (isSearchSignSlot(menu, i, containerSlots)) {
				return i;
			}
		}
		return -1;
	}

	public boolean handleSearchSignClick(
			SkyGuiScreen screen,
			SlotLayout layout,
			AbstractContainerMenu menu,
			int containerSlots,
			MouseButtonEvent event,
			Runnable playClick
	) {
		if (this.popup == null || event.button() != 0) {
			return false;
		}
		for (SlotLayout.SlotEntry entry : layout.entries()) {
			if (!entry.role().isClickable() || !isSearchSignSlot(menu, entry.index(), containerSlots)) {
				continue;
			}
			if (screen.isSlotEntryHit(event.x(), event.y(), entry.index())) {
				playClick.run();
				this.popup.toggle(screen);
				return true;
			}
		}
		return false;
	}

	public boolean submitSignSearch(
			SkyGuiScreen screen,
			AbstractContainerMenu menu,
			int containerSlots,
			String query,
			Consumer<String> onRecordRecent,
			IntConsumer clickSignSlot,
			int... preferredSignSlots
	) {
		String trimmed = query == null ? "" : query.trim();
		if (trimmed.isEmpty()) {
			return false;
		}
		int searchSlot = findSearchSignSlot(menu, containerSlots, preferredSignSlots);
		if (searchSlot < 0) {
			return false;
		}
		if (onRecordRecent != null) {
			onRecordRecent.accept(trimmed);
		}
		if (this.popup != null) {
			this.popup.setOpen(screen, false);
		}
		SignSearchBridge.queueSearch(trimmed);
		clickSignSlot.accept(searchSlot);
		return true;
	}
}
