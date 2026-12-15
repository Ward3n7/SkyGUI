package mc.warden.client.gui.forging;

import mc.warden.client.gui.base.screens.templates.TieredPerkTreeScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class Hotf extends TieredPerkTreeScreen {
    private static final int[] UTILITY_SLOTS = {47, 48, 49, 50, 51, 52};

    public Hotf(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    public static boolean matchesTitle(String lowerTitle) {
        return lowerTitle.equals("heart of the forest");
    }

    @Override
    protected String getTreeSpritePrefix() {
        return "hotf";
    }

    @Override
    protected int[] getUtilitySlots() {
        return UTILITY_SLOTS;
    }
}
