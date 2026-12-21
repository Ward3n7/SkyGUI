package mc.warden.client;

import mc.warden.client.config.SkyGuiConfig;
import mc.warden.client.config.SkyGuiConfig.ScreenOption;
import mc.warden.client.config.SkyGuiConfigScreen;
import mc.warden.client.data.ProfileCache;
import mc.warden.client.debug.MenuFixtureDumper;
import mc.warden.client.debug.MenuGalleryManager;
import mc.warden.client.gui.ScreenRouter;
import mc.warden.client.gui.SignSearchBridge;
import mc.warden.client.gui.auction.AuctionCatalog;
import mc.warden.client.gui.auction.AuctionScreen;
import mc.warden.client.gui.base.screens.SimpleMenuScreen;
import mc.warden.client.gui.base.screens.UniversalServerScreen;
import mc.warden.client.gui.bazaar.BazaarCatalog;
import mc.warden.client.gui.bazaar.BazaarScreen;
import mc.warden.client.gui.forging.Hotf;
import mc.warden.client.gui.skyblockmenu.SkyblockMenuScreen;
import mc.warden.client.gui.skyblockmenu.profile.*;
import mc.warden.client.gui.skyblockmenu.utility.*;
import mc.warden.client.gui.mining.ForgeScreen;
import mc.warden.client.gui.mining.ForgeSubScreen;
import mc.warden.client.gui.mining.Hotm;
import mc.warden.client.gui.mining.RngMeterScreen;
import mc.warden.client.gui.shop.NpcShopScreen;
import mc.warden.client.gui.skyblockmenu.progression.BestiaryScreen;
import mc.warden.client.gui.skyblockmenu.progression.LevelingScreen;
import mc.warden.client.gui.skyblockmenu.progression.PetsScreen;
import mc.warden.client.gui.skyblockmenu.progression.SkillDetailScreen;
import mc.warden.client.gui.skyblockmenu.progression.SkillsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class SkyGUIClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SkyGuiConfig.load();
		ProfileCache.registerListeners();
		SignSearchBridge.register();
		MenuFixtureDumper.registerListeners();
		MenuGalleryManager.registerListeners();

		ScreenRouter.register(BazaarScreen::matchesTitle, BazaarScreen::new, true, () -> SkyGuiConfig.isStyled(ScreenOption.BAZAAR));
		ScreenRouter.register(AuctionScreen::matchesTitle, AuctionScreen::new, true, () -> SkyGuiConfig.isStyled(ScreenOption.AUCTION));

		ScreenRouter.register(SkyblockMenuScreen::matchesTitle, SkyblockMenuScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.SKYBLOCK_MENU));
		ScreenRouter.register(StatsEquipmentScreen::matchesTitle, StatsEquipmentScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.STATS_EQUIPMENT));
		ScreenRouter.register(StatsBreakdownScreen::matchesTitle, StatsBreakdownScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.STATS_BREAKDOWN));
		ScreenRouter.register(ActiveEffectsScreen::matchesTitle, ActiveEffectsScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.ACTIVE_EFFECTS));
		ScreenRouter.register(PetsScreen::matchesTitle, PetsScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.PETS));
		ScreenRouter.register(SkillsScreen::matchesTitle, SkillsScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.SKILLS));
		ScreenRouter.register(SkillDetailScreen::matchesTitle, SkillDetailScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.SKILL_DETAIL));

		ScreenRouter.register(Hotm::matchesTitle, Hotm::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.HOTM));
		ScreenRouter.register(Hotf::matchesTitle, Hotf::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.HOTF));

		ScreenRouter.register(ForgeScreen::matchesTitle, ForgeScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.FORGE));
		ScreenRouter.register(ForgeSubScreen::matchesTitle, ForgeSubScreen::new, true, () -> SkyGuiConfig.isStyled(ScreenOption.FORGE));
		ScreenRouter.register(lower -> lower.equals("confirm process"), UniversalServerScreen::withUtilityBar, false, () -> SkyGuiConfig.isStyled(ScreenOption.FORGE));

		ScreenRouter.register(RngMeterScreen::matchesTitle, RngMeterScreen::new, true, () -> SkyGuiConfig.isStyled(ScreenOption.HOTM));
		ScreenRouter.register(RecipeBookScreen::matchesTitle, RecipeBookScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.RECIPE_BOOK));

		ScreenRouter.register(lower -> lower.equals("bestiary milestones"), SkillDetailScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.BESTIARY));
		ScreenRouter.register(BestiaryScreen::matchesTitle, BestiaryScreen::new, true, () -> SkyGuiConfig.isStyled(ScreenOption.BESTIARY));

		ScreenRouter.register(LevelingScreen::matchesTitle, LevelingScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.LEVELING));

		ScreenRouter.register(CalendarScreen::matchesTitle, CalendarScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.CALENDAR));
		ScreenRouter.register(StorageBagScreen::matchesTitle, StorageBagScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.BAGS));

		ScreenRouter.register(CraftItemScreen::matchesTitle, CraftItemScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.CRAFT_ITEM));
		ScreenRouter.register(AnvilScreen::matchesTitle, AnvilScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.ANVIL));
		ScreenRouter.register(BrewingStandScreen::matchesTitle, BrewingStandScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.BREWING_STAND));
		ScreenRouter.register(EnchantItemScreen::matchesTitle, EnchantItemScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.ENCHANT_ITEM));
		ScreenRouter.register(EnchantmentGuideScreen::matchesTitle, EnchantmentGuideScreen::new, true, () -> SkyGuiConfig.isStyled(ScreenOption.ENCHANT_ITEM));
		ScreenRouter.register(ExperimentationScreen::matchesTitle, ExperimentationScreen::new, true, () -> SkyGuiConfig.isStyled(ScreenOption.EXPERIMENTATION));

		ScreenRouter.register(LoadoutsScreen::matchesTitle, LoadoutsScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.LOADOUTS));
		ScreenRouter.register(LoadoutsScreen::isEditingLoadoutTitle, LoadoutEditScreen::new, true, () -> SkyGuiConfig.isStyled(ScreenOption.LOADOUTS));
		ScreenRouter.register(ArmorSetsScreen::matchesTitle, ArmorSetsScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.ARMORSETS));

		ScreenRouter.register(BankScreen::matchesTitle, BankScreen::new, true, () -> SkyGuiConfig.isStyled(ScreenOption.BANK));

		ScreenRouter.register(MinionSubScreen::matchesTitle, MinionSubScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.MINION));
		ScreenRouter.register(MinionScreen::matchesTitle, MinionScreen::new, false, () -> SkyGuiConfig.isStyled(ScreenOption.MINION));

		ScreenRouter.register(SimpleMenuScreen::matchesTitle, SimpleMenuScreen::new, true, () -> SkyGuiConfig.isStyled(ScreenOption.SIMPLE_MENUS));
		ScreenRouter.register(lower -> lower.equals("offer pets"), (m, inv, t) -> UniversalServerScreen.withInputAndUtilityBar(m, inv, t, 13), false, () -> SkyGuiConfig.isStyled(ScreenOption.NPC_SHOPS));
		ScreenRouter.registerMenuFallback(RecipeViewScreen::isRecipeMenu, RecipeViewScreen::new, () -> SkyGuiConfig.isStyled(ScreenOption.RECIPE_BOOK));
		ScreenRouter.registerMenuFallback(UniversalServerScreen::isUniversalMenu, UniversalServerScreen::new, () -> SkyGuiConfig.isStyled(ScreenOption.UNIVERSAL_MENUS));

		ScreenRouter.init();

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
										client.player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("[SkyGUI] Saved fixture: " + saved.getFileName()));
									} else if (client.player != null) {
										client.player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("[SkyGUI] Open a chest menu first, then run /skygui dump"));
									}
								} catch (Exception e) {
									if (client.player != null) {
										client.player.sendOverlayMessage(net.minecraft.network.chat.Component.literal("[SkyGUI] Failed to dump fixture: " + e.getMessage()));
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
				)
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player != null) {
				BazaarCatalog.ensureSynced();
				AuctionCatalog.ensureSynced();
			}
		});
	}
}
