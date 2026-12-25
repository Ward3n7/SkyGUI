package mc.warden.client.gui.core;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

public final class ContainerLayoutHelper {
	private ContainerLayoutHelper() {}

	public static boolean isValidActionSlot(AbstractContainerMenu menu, int slotIndex, int containerSlots) {
		if (menu == null || slotIndex < 0 || slotIndex >= containerSlots) {
			return false;
		}
		ItemStack stack = menu.getSlot(slotIndex).getItem();
		return !stack.isEmpty() && !SlotItemHelper.isGlassPane(stack) && !stack.is(Items.BARRIER);
	}

	public static List<Integer> collectRange(AbstractContainerMenu menu, int startInclusive, int endExclusive, int containerSlots) {
		int clampedEnd = Math.min(Math.max(0, endExclusive), containerSlots);
		List<Integer> slots = new ArrayList<>();
		for (int i = Math.max(0, startInclusive); i < clampedEnd; i++) {
			if (isValidActionSlot(menu, i, containerSlots)) {
				slots.add(i);
			}
		}
		return slots;
	}

	public static List<Integer> collectValidSlots(AbstractContainerMenu menu, int containerSlots, int... candidateSlots) {
		List<Integer> slots = new ArrayList<>(candidateSlots.length);
		for (int slot : candidateSlots) {
			if (isValidActionSlot(menu, slot, containerSlots)) {
				slots.add(slot);
			}
		}
		return slots;
	}

	public static List<Integer> collectBottomRow(AbstractContainerMenu menu, int containerSlots) {
		return collectRange(menu, Math.max(0, containerSlots - SkyGuiScreen.GRID_COLS), containerSlots, containerSlots);
	}

	public static boolean isPreviousPageButton(int slotIndex, int totalSlots, boolean isArrow, String lowerName) {
		if (!isArrow) {
			return false;
		}
		String safe = lowerName == null ? "" : lowerName;
		if (safe.contains("go back") || safe.contains("next page")) {
			return false;
		}
		return safe.contains("previous page")
				|| (totalSlots >= SkyGuiScreen.GRID_COLS && slotIndex == totalSlots - SkyGuiScreen.GRID_COLS);
	}

	public static boolean isNextPageButton(int slotIndex, int totalSlots, boolean isArrow, String lowerName) {
		if (!isArrow) {
			return false;
		}
		String safe = lowerName == null ? "" : lowerName;
		if (safe.contains("go back") || safe.contains("previous page")) {
			return false;
		}
		return safe.contains("next page")
				|| (totalSlots >= SkyGuiScreen.GRID_COLS && slotIndex == totalSlots - 1);
	}

	public static void placeUtilitySlots(
			AbstractContainerMenu menu,
			SlotLayout.Builder builder,
			List<Integer> utilSlots,
			int containerSlots,
			int barY
	) {
		if (utilSlots == null || utilSlots.isEmpty()) {
			return;
		}
		int prevSlot = -1;
		int nextSlot = -1;
		List<Integer> centerSlots = new ArrayList<>(utilSlots.size());

		for (int slot : utilSlots) {
			if (slot < 0 || slot >= containerSlots) continue;
			ItemStack stack = menu.getSlot(slot).getItem();
			boolean isArrow = stack.is(Items.ARROW);
			String lowerName = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
			if (prevSlot < 0 && isPreviousPageButton(slot, containerSlots, isArrow, lowerName)) {
				prevSlot = slot;
			} else if (nextSlot < 0 && isNextPageButton(slot, containerSlots, isArrow, lowerName)) {
				nextSlot = slot;
			} else {
				centerSlots.add(slot);
			}
		}

		if (prevSlot >= 0) {
			builder.set(
					prevSlot,
					SlotRole.UTILITY,
					SkyGuiScreen.CONTENT_X_OFFSET + SkyGuiScreen.SLOT_PADDING,
					barY + SkyGuiScreen.SLOT_PADDING,
					false
			);
		}
		if (!centerSlots.isEmpty()) {
			builder.placeUtilityBar(
					centerSlots,
					utilityBarX(centerSlots.size()),
					barY,
					SkyGuiScreen.UTILITY_BTN_SIZE,
					SkyGuiScreen.UTILITY_BTN_GAP
			);
		}
		if (nextSlot >= 0) {
			int rightBx = SkyGuiScreen.PANEL_WIDTH - SkyGuiScreen.CONTENT_X_OFFSET - SkyGuiScreen.UTILITY_BTN_SIZE;
			builder.set(nextSlot, SlotRole.UTILITY, rightBx + SkyGuiScreen.SLOT_PADDING, barY + SkyGuiScreen.SLOT_PADDING, false);
		}
	}

	public static int utilityBarX(int count) {
		int totalW = count * SkyGuiScreen.UTILITY_BTN_SIZE
				+ Math.max(0, count - 1) * SkyGuiScreen.UTILITY_BTN_GAP;
		return (SkyGuiScreen.PANEL_WIDTH - totalW) / 2;
	}

	public static void layoutTrimmedRows(
			AbstractContainerMenu menu,
			SlotLayout.Builder builder,
			int upperEnd,
			int contentHeight,
			Predicate<ItemStack> visiblePredicate
	) {
		List<List<Integer>> rows = new ArrayList<>();
		int upperRows = Math.max(0, upperEnd) / SkyGuiScreen.GRID_COLS;
		for (int r = 0; r < upperRows; r++) {
			List<Integer> rowSlots = new ArrayList<>();
			for (int c = 0; c < SkyGuiScreen.GRID_COLS; c++) {
				int idx = r * SkyGuiScreen.GRID_COLS + c;
				if (idx < upperEnd && visiblePredicate.test(menu.getSlot(idx).getItem())) {
					rowSlots.add(idx);
				}
			}
			if (!rowSlots.isEmpty()) {
				rows.add(rowSlots);
			}
		}

		int totalRows = rows.size();
		int startY = SkyGuiScreen.CONTENT_Y_OFFSET + Math.max(0, (contentHeight - totalRows * SkyGuiScreen.SLOT_SIZE) / 2);
		for (int r = 0; r < totalRows; r++) {
			List<Integer> rowSlots = rows.get(r);
			int rowW = rowSlots.size() * SkyGuiScreen.SLOT_SIZE;
			int startX = SkyGuiScreen.CONTENT_X_OFFSET + (SkyGuiScreen.CONTENT_WIDTH - rowW) / 2;
			int y = startY + r * SkyGuiScreen.SLOT_SIZE + SkyGuiScreen.SLOT_PADDING;
			for (int c = 0; c < rowSlots.size(); c++) {
				builder.set(rowSlots.get(c), SlotRole.BUTTON, startX + c * SkyGuiScreen.SLOT_SIZE + SkyGuiScreen.SLOT_PADDING, y, true);
			}
		}
	}

	public static void syncMenuSlots(AbstractContainerMenu menu, SlotLayout layout, int containerSlots, int invYOffset) {
		for (int i = 0; i < containerSlots; i++) {
			Slot slot = menu.getSlot(i);
			SlotLayout.SlotEntry entry = layout.entryOf(i);
			if (entry != null && entry.role().isVisible()) {
				slot.x = entry.x();
				slot.y = entry.y();
			} else {
				slot.x = SlotLayout.HIDDEN_COORD;
				slot.y = SlotLayout.HIDDEN_COORD;
			}
		}

		for (int row = 0; row < 4; row++) {
			int relY = invYOffset + row * SkyGuiScreen.SLOT_SIZE + (row == 3 ? SkyGuiScreen.HOTBAR_GAP : 0) + SkyGuiScreen.SLOT_PADDING;
			for (int col = 0; col < SkyGuiScreen.GRID_COLS; col++) {
				int idx = containerSlots + row * SkyGuiScreen.GRID_COLS + col;
				if (idx < menu.slots.size()) {
					Slot slot = menu.getSlot(idx);
					slot.x = SkyGuiScreen.CONTENT_X_OFFSET + col * SkyGuiScreen.SLOT_SIZE + SkyGuiScreen.SLOT_PADDING;
					slot.y = relY;
				}
			}
		}
	}
}
