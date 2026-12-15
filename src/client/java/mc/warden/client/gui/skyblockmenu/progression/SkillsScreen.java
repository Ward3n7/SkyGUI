package mc.warden.client.gui.skyblockmenu.progression;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.templates.CardGridScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class SkillsScreen extends CardGridScreen {
	public SkillsScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.contains("your skills");
	}

	@Override
	protected List<Integer> getCardSlots() {
		return collectRegionSlots(1, 1, 4, 7);
	}

	@Override
	protected List<Integer> getCardUtilitySlots() {
		return getTopAndBottomUtilitySlots();
	}

	@Override
	protected String[] splitCardText(ItemStack stack) {
		String trimmed = stack.getHoverName().getString().trim();
		int lastSpace = trimmed.lastIndexOf(' ');
		if (lastSpace > 0 && lastSpace < trimmed.length() - 1) {
			return new String[]{trimmed.substring(0, lastSpace), trimmed.substring(lastSpace + 1)};
		}
		return new String[]{trimmed, ""};
	}

	@Override
	protected float getCardProgress(ItemStack stack) {
		if (SlotItemHelper.hasLoreContaining(stack, "max skill level", "max level reached")) {
			return 1.0F;
		}
		return parseLorePercent(stack);
	}
}
