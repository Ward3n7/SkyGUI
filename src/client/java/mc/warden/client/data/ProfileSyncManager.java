package mc.warden.client.data;

import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.HashedStack;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Locale;

/**
 * This class syncs the equipment and pets from player's profile and stores them to use when player open their inventory.
 */
public final class ProfileSyncManager {
	private enum State { IDLE, WAITING_SBMENU, WAITING_PROFILE }

	private static final int[] EQUIPMENT_SLOTS = {10, 19, 28, 37};
	private static final int PET_SLOT = 47;
	private static final int DEFAULT_PROFILE_SLOT = 13;
	private static final long SYNC_COOLDOWN_MS = 1_000L;
	private static final long SYNC_TIMEOUT_MS = 1_000L;

	private static State state = State.IDLE;
	private static int silentContainerId = -1;
	private static long stateStartedAt = 0L;
	private static long lastCompletedAt = 0L;

	private ProfileSyncManager() {}

	public static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof InventoryScreen) {
				triggerIfSkyblock(client);
			}
		});
	}

	private static void triggerIfSkyblock(Minecraft client) {
		if (client.player == null || client.player.connection == null) {
			return;
		}

		if (client.player.getInventory().getItem(8).getItem() != Items.NETHER_STAR) {
			return;
		}
		long now = System.currentTimeMillis();
		if (state != State.IDLE && now - stateStartedAt < SYNC_TIMEOUT_MS) {
			return;
		}
		if (now - lastCompletedAt < SYNC_COOLDOWN_MS) {
			return;
		}
		state = State.WAITING_SBMENU;
		silentContainerId = -1;
		stateStartedAt = now;
		client.player.connection.sendCommand("sbmenu");
	}

	public static boolean onOpenScreen(ClientboundOpenScreenPacket packet) {
		if (state == State.IDLE) {
			return false;
		}
		if (System.currentTimeMillis() - stateStartedAt > SYNC_TIMEOUT_MS) {
			state = State.IDLE;
			return false;
		}

		String title = packet.getTitle().getString().toLowerCase(Locale.ROOT);
		if (state == State.WAITING_SBMENU && title.contains("skyblock menu")) {
			silentContainerId = packet.getContainerId();
			return true;
		}
		if (state == State.WAITING_PROFILE
				&& (title.contains("stats & equipment") || title.contains("your skyblock profile"))) {
			silentContainerId = packet.getContainerId();
			return true;
		}
		return false;
	}

	public static boolean onContainerContent(Minecraft client, ClientboundContainerSetContentPacket packet) {
		if (state == State.IDLE || packet.containerId() != silentContainerId) {
			return false;
		}
		if (client.player == null || client.player.connection == null) {
			state = State.IDLE;
			return false;
		}

		List<ItemStack> items = packet.items();
		if (state == State.WAITING_SBMENU) {
			int profileSlot = findProfileSlot(items);
			state = State.WAITING_PROFILE;
			stateStartedAt = System.currentTimeMillis();
			client.player.connection.send(new ServerboundContainerClickPacket(
					silentContainerId,
					packet.stateId(),
					(short) profileSlot,
					(byte) 0,
					ContainerInput.PICKUP,
					Int2ObjectMaps.emptyMap(),
					HashedStack.EMPTY
			));
			return true;
		}

		if (state == State.WAITING_PROFILE) {
			for (int i = 0; i < EQUIPMENT_SLOTS.length; i++) {
				int slot = EQUIPMENT_SLOTS[i];
				if (slot < items.size()) {
					ItemStack stack = items.get(slot);
					ProfileCache.setEquipment(i, isGlassPane(stack) ? ItemStack.EMPTY : stack);
				}
			}
			if (PET_SLOT < items.size()) {
				ItemStack pet = items.get(PET_SLOT);
				if (!pet.isEmpty() && !isGlassPane(pet)) {
					ProfileCache.setActivePet(pet);
				}
			}
			client.player.connection.send(new ServerboundContainerClosePacket(silentContainerId));
			silentContainerId = -1;
			state = State.IDLE;
			lastCompletedAt = System.currentTimeMillis();
			return true;
		}

		return false;
	}

	private static int findProfileSlot(List<ItemStack> items) {
		int limit = Math.min(54, items.size());
		for (int i = 0; i < limit; i++) {
			ItemStack stack = items.get(i);
			if (!stack.isEmpty()
					&& stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains("skyblock profile")) {
				return i;
			}
		}
		return DEFAULT_PROFILE_SLOT;
	}

	private static boolean isGlassPane(ItemStack stack) {
		return stack.isEmpty() || stack.getItem().toString().endsWith("glass_pane");
	}
}
