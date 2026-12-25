package mc.warden.client;

import com.mojang.brigadier.arguments.BoolArgumentType;
import mc.warden.client.config.SkyGuiConfig;
import mc.warden.client.config.SkyGuiConfigScreen;
import mc.warden.client.data.AuctionCatalog;
import mc.warden.client.data.BazaarCatalog;
import mc.warden.client.data.ProfileCache;
import mc.warden.client.data.UpdateChecker;
import mc.warden.client.debug.MenuFixtureDumper;
import mc.warden.client.debug.MenuGalleryManager;
import mc.warden.client.gui.ScreenDefinitions;
import mc.warden.client.gui.ScreenRegistry;
import mc.warden.client.gui.core.SignSearchBridge;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

public class SkyGUIClient implements ClientModInitializer {
	private static final SystemToast.SystemToastId DEBUG_TOAST_ID = new SystemToast.SystemToastId(2500L);
	@Override
	public void onInitializeClient() {
		SkyGuiConfig.load();
		ProfileCache.registerListeners();
		UpdateChecker.register();
		SignSearchBridge.register();
		MenuFixtureDumper.registerListeners();
		MenuGalleryManager.registerListeners();

		ScreenRegistry registry = ScreenRegistry.createWithDefaultExclusions();
		ScreenDefinitions.registerAll(registry);
		ScreenRegistry.setGlobal(registry);
		registry.attachToFabric();

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(ClientCommands.literal("skygui")
						.executes(ctx -> {
							var client = ctx.getSource().getClient();
							client.execute(() -> client.gui.setScreen(new SkyGuiConfigScreen(null)));
							return 1;
						})
						.then(ClientCommands.literal("dump").executes(ctx -> {
							var client = ctx.getSource().getClient();
							client.execute(() -> {
								try {
									var saved = MenuFixtureDumper.dumpLastMenu(client);
									if (saved != null && client.player != null) {
										client.player.sendOverlayMessage(Component.literal("[SkyGUI] Saved fixture: " + saved.getFileName()));
									} else if (client.player != null) {
										client.player.sendOverlayMessage(Component.literal("[SkyGUI] Open a chest menu first, then run /skygui dump"));
									}
								} catch (Exception e) {
									if (client.player != null) {
										client.player.sendOverlayMessage(Component.literal("[SkyGUI] Failed to dump fixture: " + e.getMessage()));
									}
								}
							});
							return 1;
						}))
						.then(ClientCommands.literal("gallery").executes(ctx -> {
							var client = ctx.getSource().getClient();
							client.execute(() -> MenuGalleryManager.openGallery(client));
							return 1;
						}))
						.then(ClientCommands.literal("debug")
								.executes(ctx -> {
									var client = ctx.getSource().getClient();
									client.execute(() -> showDebugNotification(client, SkyGuiConfig.toggleDebugMode()));
									return 1;
								})
								.then(ClientCommands.argument("enabled", BoolArgumentType.bool())
										.executes(ctx -> {
											var client = ctx.getSource().getClient();
											boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
											client.execute(() -> showDebugNotification(client, SkyGuiConfig.setDebugMode(enabled)));
											return 1;
										})
								)
						)
				)
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player != null) {
				BazaarCatalog.ensureSynced();
				AuctionCatalog.ensureSynced();
			}
		});
	}

	private static void showDebugNotification(Minecraft client, boolean enabled) {
		Component title = Component.literal("SkyGUI Debug").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
		Component stateText = enabled
				? Component.literal("ENABLED").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
				: Component.literal("DISABLED").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
		Component body = Component.literal("Debug buttons: ").withStyle(ChatFormatting.GRAY).append(stateText);
		if (client.gui != null && client.gui.toastManager() != null) {
			SystemToast.addOrUpdate(client.gui.toastManager(), DEBUG_TOAST_ID, title, body);
		}
		if (client.player != null) {
			client.player.sendOverlayMessage(
					Component.literal("[SkyGUI] ").withStyle(ChatFormatting.GOLD).append(body)
			);
		}
	}
}
