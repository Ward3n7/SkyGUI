package mc.warden.client.gui.base.widgets;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;


public record GridButton(
		int gridX,
		int gridY,
		ItemStack icon,
		Component label,
		Runnable onClick
) {
	public GridButton(int gridX, int gridY, Item item, String label, Runnable onClick) {
		this(gridX, gridY, new ItemStack(item), Component.literal(label), onClick);
	}
}
