package mc.warden.client.gui.core;

import java.util.ArrayList;
import java.util.List;

public final class SlotSelectors {
	public static final int GRID_COLS = 9;

	private SlotSelectors() {}

	public static List<Integer> slots(int... indices) {
		List<Integer> out = new ArrayList<>(indices.length);
		for (int i : indices) {
			out.add(i);
		}
		return out;
	}

	public static List<Integer> range(int startInclusive, int endExclusive) {
		int start = Math.max(0, startInclusive);
		int end = Math.max(start, endExclusive);
		List<Integer> out = new ArrayList<>(end - start);
		for (int i = start; i < end; i++) {
			out.add(i);
		}
		return out;
	}

	public static List<Integer> region(int startRow, int startCol, int rows, int cols) {
		List<Integer> out = new ArrayList<>(Math.max(0, rows) * Math.max(0, cols));
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < cols; c++) {
				out.add((startRow + r) * GRID_COLS + (startCol + c));
			}
		}
		return out;
	}

	public static List<Integer> row(int rowIndex) {
		return region(rowIndex, 0, 1, GRID_COLS);
	}

	public static List<Integer> col(int colIndex, int totalRows) {
		List<Integer> out = new ArrayList<>(Math.max(0, totalRows));
		for (int r = 0; r < totalRows; r++) {
			out.add(r * GRID_COLS + colIndex);
		}
		return out;
	}

	public static List<Integer> bottomRow(int containerSize) {
		if (containerSize < GRID_COLS) {
			return range(0, Math.max(0, containerSize));
		}
		return range(containerSize - GRID_COLS, containerSize);
	}

	public static List<Integer> upperSlots(int containerSize, boolean reserveUtilityRow) {
		int end = reserveUtilityRow ? Math.max(0, containerSize - GRID_COLS) : Math.max(0, containerSize);
		return range(0, end);
	}
}
