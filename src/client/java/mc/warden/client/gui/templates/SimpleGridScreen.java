package mc.warden.client.gui.templates;

import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.core.SkyGuiScreen;
import mc.warden.client.gui.core.SlotLayout;
import mc.warden.client.gui.core.SlotRole;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Set;

public class SimpleGridScreen extends SkyGuiScreen {
	public record Spec(
			boolean useUtilityBar,
			boolean preserveOriginalGrid,
			boolean hideOnlyFillerPanes,
			boolean keepInteriorPanes,
			Set<Integer> inputSlots,
			Set<Integer> buttonSlots
	) {
		public static Spec trimmed() {
			return new Spec(true, false, true, false, Set.of(), Set.of());
		}

		public static Spec originalGrid() {
			return new Spec(true, true, true, false, Set.of(), Set.of());
		}

		public Spec withUtilityBar(boolean useUtilityBar) {
			return new Spec(useUtilityBar, this.preserveOriginalGrid, this.hideOnlyFillerPanes, this.keepInteriorPanes, this.inputSlots, this.buttonSlots);
		}

		public Spec withKeepInteriorPanes(boolean keepInteriorPanes) {
			return new Spec(this.useUtilityBar, this.preserveOriginalGrid, this.hideOnlyFillerPanes, keepInteriorPanes, this.inputSlots, this.buttonSlots);
		}

		public Spec withInputSlots(int... slots) {
			Set<Integer> copy = new HashSet<>(this.inputSlots);
			for (int s : slots) copy.add(s);
			return new Spec(this.useUtilityBar, this.preserveOriginalGrid, this.hideOnlyFillerPanes, this.keepInteriorPanes, Set.copyOf(copy), this.buttonSlots);
		}

		public Spec withButtonSlots(int... slots) {
			Set<Integer> copy = new HashSet<>(this.buttonSlots);
			for (int s : slots) copy.add(s);
			return new Spec(this.useUtilityBar, this.preserveOriginalGrid, this.hideOnlyFillerPanes, this.keepInteriorPanes, this.inputSlots, Set.copyOf(copy));
		}
	}

	private final Spec spec;

	public SimpleGridScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title, Spec spec) {
		super(menu, playerInventory, title, computeRows(menu, spec.useUtilityBar()), spec.useUtilityBar() ? UTILITY_BAR_EXTRA_HEIGHT : 0);
		this.spec = spec;
	}

	public static int computeRows(AbstractContainerMenu menu, boolean useUtilityBar) {
		int containerSlots = Math.max(0, menu.slots.size() - PLAYER_INV_SLOTS);
		int reserved = useUtilityBar ? GRID_COLS : 0;
		int maxRows = useUtilityBar ? 5 : 6;
		return Math.clamp((containerSlots - reserved + GRID_COLS - 1) / GRID_COLS, 1, maxRows);
	}

	public static boolean matchesSimpleMenu(String lowerTitle) {
		return lowerTitle.equals("skyblock achievements")
				|| lowerTitle.startsWith("skyblock challenge")
				|| lowerTitle.equals("dungeoneering")
				|| lowerTitle.equals("collections")
				|| lowerTitle.endsWith(" collections")
				|| lowerTitle.equals("rewards")
				|| lowerTitle.endsWith(" rewards")
				|| lowerTitle.endsWith(" reward")
				|| lowerTitle.equals("crafted minions")
				|| lowerTitle.equals("ways to level up")
				|| lowerTitle.equals("emblems")
				|| lowerTitle.endsWith(" tasks")
				|| lowerTitle.equals("quests & chapters")
				|| lowerTitle.equals("chapters")
				|| lowerTitle.equals("quest log")
				|| lowerTitle.equals("dungeon journals")
				|| lowerTitle.equals("calendar and events")
				|| lowerTitle.equals("your bags")
				|| lowerTitle.equals("heart of the mountain slot")
				|| lowerTitle.equals("heart of the forest slot")
				|| lowerTitle.startsWith("reset heart of the mountain")
				|| lowerTitle.endsWith("'s pets")
				|| lowerTitle.endsWith("'s wardrobe")
				|| lowerTitle.endsWith("'s accessories")
				|| lowerTitle.endsWith("'s ender chest")
				|| lowerTitle.endsWith("'s storage")
				|| lowerTitle.endsWith("'s stats")
				|| lowerTitle.endsWith("'s skills")
				|| lowerTitle.endsWith("'s collections")
				|| lowerTitle.endsWith("'s museum");
	}

	@Override
	protected void buildLayout(SlotLayout.Builder builder) {
		int total = getContainerSlotCount();
		int upperEnd = this.spec.useUtilityBar() ? Math.max(0, total - GRID_COLS) : total;

		if (this.spec.preserveOriginalGrid()) {
			layoutOriginalGrid(builder, upperEnd);
		} else {
			layoutTrimmedRows(builder, upperEnd, this::isUpperSlotVisible);
		}

		if (this.spec.useUtilityBar()) {
			placeBottomUtilityBar(builder);
		}
	}

	private void layoutOriginalGrid(SlotLayout.Builder builder, int upperEnd) {
		for (int i = 0; i < upperEnd; i++) {
			SlotRole role = resolveUpperRole(i, this.menu.getSlot(i).getItem());
			if (role.isVisible()) {
				builder.placeGrid(i, role, i % GRID_COLS, i / GRID_COLS, CONTENT_X_OFFSET, CONTENT_Y_OFFSET, SLOT_SIZE);
			}
		}
	}

	private boolean isUpperSlotVisible(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		return !(this.spec.hideOnlyFillerPanes() ? SlotItemHelper.isFillerPane(stack) : SlotItemHelper.isGlassPane(stack));
	}

	private SlotRole resolveUpperRole(int slotIndex, ItemStack stack) {
		if (this.spec.inputSlots().contains(slotIndex)) {
			return SlotRole.INPUT;
		}
		if (this.spec.buttonSlots().contains(slotIndex)) {
			return SlotRole.BUTTON;
		}
		if (stack.isEmpty()) {
			return SlotRole.HIDDEN;
		}
		if (this.spec.keepInteriorPanes()) {
			int col = slotIndex % GRID_COLS;
			if (col == 0 || col == GRID_COLS - 1) {
				return SlotItemHelper.isGlassPane(stack) ? SlotRole.HIDDEN : SlotRole.BUTTON;
			}
			return SlotRole.BUTTON;
		}
		boolean hidden = this.spec.hideOnlyFillerPanes()
				? SlotItemHelper.isFillerPane(stack)
				: SlotItemHelper.isGlassPane(stack);
		return hidden ? SlotRole.HIDDEN : SlotRole.BUTTON;
	}
}
