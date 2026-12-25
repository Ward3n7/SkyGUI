package mc.warden.client.gui.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class SlotLayout {
	public static final int HIDDEN_COORD = -10000;

	public record SlotEntry(int index, SlotRole role, int x, int y, boolean drawFrame) {}

	private final int containerSize;
	private final SlotEntry[] entries;
	private final List<Integer> utilitySlots;

	private SlotLayout(int containerSize, SlotEntry[] entries, List<Integer> utilitySlots) {
		this.containerSize = containerSize;
		this.entries = entries;
		this.utilitySlots = utilitySlots;
	}

	public int containerSize() {
		return this.containerSize;
	}

	public SlotRole roleOf(int slotIndex) {
		if (slotIndex < 0 || slotIndex >= this.entries.length) {
			return SlotRole.HIDDEN;
		}
		return this.entries[slotIndex].role();
	}

	public SlotEntry entryOf(int slotIndex) {
		if (slotIndex < 0 || slotIndex >= this.entries.length) {
			return null;
		}
		return this.entries[slotIndex];
	}

	public List<SlotEntry> entries() {
		return List.of(this.entries);
	}

	public List<Integer> utilitySlots() {
		return this.utilitySlots;
	}

	public static Builder builder(int containerSize) {
		return new Builder(Math.max(0, containerSize));
	}

	public static final class Builder {
		private final int containerSize;
		private final SlotEntry[] entries;
		private final List<Integer> utilitySlots = new ArrayList<>();

		private Builder(int containerSize) {
			this.containerSize = containerSize;
			this.entries = new SlotEntry[containerSize];
			for (int i = 0; i < containerSize; i++) {
				this.entries[i] = new SlotEntry(i, SlotRole.HIDDEN, HIDDEN_COORD, HIDDEN_COORD, false);
			}
		}

		public Builder set(int slotIndex, SlotRole role, int x, int y) {
			return set(slotIndex, role, x, y, role != SlotRole.HIDDEN && role != SlotRole.UTILITY);
		}

		public Builder set(int slotIndex, SlotRole role, int x, int y, boolean drawFrame) {
			if (slotIndex < 0 || slotIndex >= this.containerSize) {
				return this;
			}
			SlotRole safeRole = role != null ? role : SlotRole.HIDDEN;
			if (safeRole == SlotRole.HIDDEN) {
				this.entries[slotIndex] = new SlotEntry(slotIndex, SlotRole.HIDDEN, HIDDEN_COORD, HIDDEN_COORD, false);
				this.utilitySlots.remove(Integer.valueOf(slotIndex));
			} else {
				this.entries[slotIndex] = new SlotEntry(slotIndex, safeRole, x, y, drawFrame);
				if (safeRole == SlotRole.UTILITY && !this.utilitySlots.contains(slotIndex)) {
					this.utilitySlots.add(slotIndex);
				} else if (safeRole != SlotRole.UTILITY) {
					this.utilitySlots.remove(Integer.valueOf(slotIndex));
				}
			}
			return this;
		}

		public Builder hide(int slotIndex) {
			return set(slotIndex, SlotRole.HIDDEN, HIDDEN_COORD, HIDDEN_COORD, false);
		}

		public Builder hideAll(int... slotIndices) {
			for (int idx : slotIndices) {
				hide(idx);
			}
			return this;
		}

		public Builder placeGrid(int slotIndex, SlotRole role, int gridCol, int gridRow, int originX, int originY, int cellSize) {
			return set(slotIndex, role, originX + gridCol * cellSize + 1, originY + gridRow * cellSize + 1, true);
		}

		public Builder placeUtilityBar(List<Integer> slots, int barStartX, int barY, int btnSize, int btnGap) {
			if (slots == null || slots.isEmpty()) {
				return this;
			}
			int iconOffset = (btnSize - 16) / 2;
			for (int i = 0; i < slots.size(); i++) {
				int idx = slots.get(i);
				int bx = barStartX + i * (btnSize + btnGap);
				set(idx, SlotRole.UTILITY, bx + iconOffset, barY + iconOffset, false);
			}
			return this;
		}

		public SlotLayout build() {
			return new SlotLayout(
					this.containerSize,
					Arrays.copyOf(this.entries, this.entries.length),
					Collections.unmodifiableList(new ArrayList<>(this.utilitySlots))
			);
		}
	}
}
