package mc.warden.client.gui.base.draw;

import mc.warden.SkyGUI;
import mc.warden.client.data.MenuTextParsers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.List;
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

	public static boolean isExplicitlyEnchanted(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		Boolean glintOverride = stack.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE);
		ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
		boolean hasEnchantments = enchantments != null && !enchantments.isEmpty();
		return isExplicitlyEnchanted(stack.hasFoil(), glintOverride, hasEnchantments, itemPath(stack));
	}

	public static boolean isExplicitlyEnchanted(
			boolean hasFoil,
			Boolean glintOverride,
			boolean hasEnchantments,
			String itemPath
	) {
		if (glintOverride != null) {
			return glintOverride;
		}
		if (hasEnchantments) {
			return true;
		}
		if (!hasFoil) {
			return false;
		}
		return !"enchanted_book".equals(itemPath)
				&& !"written_book".equals(itemPath)
				&& !"nether_star".equals(itemPath)
				&& !"experience_bottle".equals(itemPath)
				&& !"enchanted_golden_apple".equals(itemPath)
				&& !"end_crystal".equals(itemPath)
				&& !"debug_stick".equals(itemPath);
	}

	public static float parseLorePercent(ItemStack stack) {
		ItemLore lore = stack.get(DataComponents.LORE);
		if (lore == null) {
			return -1.0F;
		}
		List<String> lines = new ArrayList<>(lore.lines().size());
		for (Component line : lore.lines()) {
			lines.add(line.getString());
		}
		return MenuTextParsers.parsePercent(lines);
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
		int parsed = MenuTextParsers.extractLevel(stack.getHoverName().getString());
		return parsed > 0 ? parsed : stack.getCount();
	}

	public static int parseRoman(String token) {
		return MenuTextParsers.parseRoman(token);
	}

	public static String stripLevelPrefix(String name) {
		return MenuTextParsers.stripLevelPrefix(name);
	}
}
