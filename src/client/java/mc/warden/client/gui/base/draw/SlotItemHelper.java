package mc.warden.client.gui.base.draw;

import mc.warden.SkyGUI;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.Locale;

public final class SlotItemHelper {
	public static final Identifier HELD_ITEM_PLACEHOLDER =
			Identifier.withDefaultNamespace("container/slot/sword");

	public static final Identifier[] ARMOR_PLACEHOLDERS = {
			InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
			InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
			InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
			InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
	};

	public static final Identifier[] EQUIPMENT_PLACEHOLDERS = {
			SkyGUI.id("container/slot/necklace"),
			SkyGUI.id("container/slot/cloak"),
			SkyGUI.id("container/slot/belt"),
			SkyGUI.id("container/slot/gloves")
	};

	private SlotItemHelper() {}

	public static String itemPath(ItemStack stack) {
		return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
	}

	public static boolean isGlassPane(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		String path = itemPath(stack);
		return path.endsWith("stained_glass_pane") || path.equals("glass_pane");
	}

	public static boolean isFillerPane(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		String path = itemPath(stack);
		return path.equals("gray_stained_glass_pane")
				|| path.equals("black_stained_glass_pane")
				|| path.equals("light_gray_stained_glass_pane")
				|| path.equals("glass_pane");
	}

	public static float parseLorePercent(ItemStack stack) {
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) {
			return -1.0F;
		}
		for (Component line : lore.lines()) {
			String text = line.getString().trim();
			int pctIdx = text.indexOf('%');
			if (pctIdx <= 0) {
				continue;
			}
			int start = pctIdx - 1;
			while (start >= 0 && (Character.isDigit(text.charAt(start)) || text.charAt(start) == '.')) {
				start--;
			}
			String numStr = text.substring(start + 1, pctIdx);
			if (!numStr.isEmpty()) {
				return Math.clamp(Float.parseFloat(numStr) / 100.0F, 0.0F, 1.0F);
			}
		}
		return -1.0F;
	}

	public static boolean hasLoreContaining(ItemStack stack, String... lowerNeedles) {
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) {
			return false;
		}
		for (Component line : lore.lines()) {
			String lower = line.getString().toLowerCase(Locale.ROOT);
			for (String needle : lowerNeedles) {
				if (lower.contains(needle)) {
					return true;
				}
			}
		}
		return false;
	}

	public static int extractLevel(ItemStack stack) {
		String name = stack.getHoverName().getString().trim();
		int lastSpace = name.lastIndexOf(' ');
		if (lastSpace >= 0 && lastSpace + 1 < name.length()) {
			String token = name.substring(lastSpace + 1).trim();
			try {
				return Integer.parseInt(token);
			} catch (NumberFormatException ignored) {
				int roman = parseRoman(token);
				if (roman > 0) {
					return roman;
				}
			}
		}
		return stack.getCount();
	}

	public static int parseRoman(String token) {
		int total = 0;
		int prev = 0;
		for (int i = token.length() - 1; i >= 0; i--) {
			int val = switch (token.charAt(i)) {
				case 'I' -> 1;
				case 'V' -> 5;
				case 'X' -> 10;
				case 'L' -> 50;
				case 'C' -> 100;
				default -> -1;
			};
			if (val < 0) {
				return -1;
			}
			total += val < prev ? -val : val;
			prev = val;
		}
		return total;
	}

	public static String stripLevelPrefix(String name) {
		if (name != null && name.startsWith("[Lvl ")) {
			int close = name.indexOf(']');
			if (close > 0 && close + 1 < name.length()) {
				return name.substring(close + 1).trim();
			}
		}
		return name == null ? "" : name;
	}
}
