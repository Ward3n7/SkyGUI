package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.screens.templates.SearchableSubMenuScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.ArrayList;
import java.util.List;

public class RecipeBookScreen extends SearchableSubMenuScreen {
	private static final List<String> RECENT_SEARCHES = new ArrayList<>();

	public RecipeBookScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, RECENT_SEARCHES);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.equals("recipe book") || lowerTitle.endsWith(" recipes");
	}
}
