package mc.warden.client.gui.core;

import mc.warden.client.gui.ScreenRegistry;

import mc.warden.SkyGUI;
import mc.warden.client.gui.base.widgets.NumberInputScreen;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;

import java.lang.reflect.Field;
import java.util.Locale;

public final class SignSearchBridge {
	private static String pendingQuery = null;
	private static int awaitingResultTicks = 0;
	private static boolean suppressNextRemoved = false;
	private static Field signEntityField = null;

	private SignSearchBridge() {}

	public static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (!(screen instanceof AbstractSignEditScreen signScreen)) {
				return;
			}
			SignBlockEntity sign = extractSign(signScreen);
			if (sign == null) {
				return;
			}

			if (pendingQuery != null) {
				String query = pendingQuery;
				pendingQuery = null;
				sendSignUpdate(client, sign.getBlockPos(), query);
				suppressNextRemoved = true;
				client.gui.setScreen(null);
				return;
			}

			String prompt = extractPrompt(sign);
			if (isNumericPrompt(prompt)) {
				BlockPos pos = sign.getBlockPos();
				suppressNextRemoved = true;
				client.gui.setScreen(new NumberInputScreen(prompt, value -> sendSignUpdate(client, pos, value)));
			} else if (ScreenRegistry.isGlobalInFlow() || isSearchPrompt(prompt)) {
				BlockPos pos = sign.getBlockPos();
				suppressNextRemoved = true;
				client.gui.setScreen(NumberInputScreen.textSearch(prompt, value -> sendSignUpdate(client, pos, value)));
			}
		});
	}

	public static boolean consumeSuppressRemoved() {
		if (!suppressNextRemoved) {
			return false;
		}
		suppressNextRemoved = false;
		return true;
	}

	public static void queueSearch(String query) {
		if (query != null && !query.isBlank()) {
			pendingQuery = query.trim();
		}
	}

	public static boolean hasPendingSearch() {
		return pendingQuery != null || awaitingResultTicks > 0;
	}

	public static void tick() {
		if (awaitingResultTicks > 0) {
			awaitingResultTicks--;
		}
	}

	public static void clearAwaitingResult() {
		awaitingResultTicks = 0;
	}

	private static SignBlockEntity extractSign(AbstractSignEditScreen signScreen) {
		try {
			if (signEntityField == null) {
				signEntityField = AbstractSignEditScreen.class.getDeclaredField("sign");
				signEntityField.setAccessible(true);
			}
			return (SignBlockEntity) signEntityField.get(signScreen);
		} catch (ReflectiveOperationException e) {
			SkyGUI.LOGGER.error("Failed to read sign entity from AbstractSignEditScreen", e);
			return null;
		}
	}

	private static String extractPrompt(SignBlockEntity sign) {
		SignText text = sign.getText(true);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 4; i++) {
			String line = text.getMessage(i, false).getString().trim();
			if (line.isEmpty() || line.chars().allMatch(ch -> ch == '^')) {
				continue;
			}
			if (!sb.isEmpty()) sb.append(' ');
			sb.append(line);
		}
		return sb.toString();
	}

	private static boolean isSearchPrompt(String prompt) {
		return !prompt.isEmpty() && prompt.toLowerCase(Locale.ROOT).contains("search");
	}

	private static boolean isNumericPrompt(String prompt) {
		if (prompt.isEmpty()) {
			return false;
		}
		String lower = prompt.toLowerCase(Locale.ROOT);
		return lower.contains("amount")
				|| lower.contains("price")
				|| lower.contains("order")
				|| lower.contains("bid")
				|| lower.contains("coins")
				|| lower.contains("custom");
	}

	private static void sendSignUpdate(Minecraft client, BlockPos pos, String line0) {
		awaitingResultTicks = 40;
		if (client.getConnection() != null) {
			client.getConnection().send(
					new ServerboundSignUpdatePacket(pos, true, line0 == null ? "" : line0, "", "", "")
			);
		}
	}
}
