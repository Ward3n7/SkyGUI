package mc.warden.client.gui.skyblockmenu.profile;

import mc.warden.client.gui.base.screens.templates.CardGridScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.List;


public class ActiveEffectsScreen extends CardGridScreen {
	public ActiveEffectsScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
	}

	public static boolean matchesTitle(String lowerTitle) {
		return lowerTitle.contains("active effects");
	}

	@Override
	protected List<Integer> getCardSlots() {
		return collectRegionSlots(1, 1, 4, 7);
	}
}
