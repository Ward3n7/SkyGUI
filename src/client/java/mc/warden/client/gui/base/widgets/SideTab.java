package mc.warden.client.gui.base.widgets;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;


public record SideTab(String id, ItemStack icon, Component label, List<String> keywords) {
	public SideTab(String id, Item item, String label) {
		this(id, new ItemStack(item), Component.literal(label), List.of(label.toLowerCase(Locale.ROOT)));
	}

	public SideTab(String id, Item item, String label, List<String> keywords) {
		this(id, new ItemStack(item), Component.literal(label), keywords);
	}

	public boolean matches(String text) {
		if (text == null || text.isEmpty()) {
			return false;
		}
		String lower = text.toLowerCase(Locale.ROOT);
		for (String keyword : this.keywords) {
			if (lower.contains(keyword.toLowerCase(Locale.ROOT))) {
				return true;
			}
		}
		return false;
	}
}
