/* SkyGUI Documentation — Hypixel Feature Screens & Helpers (35 classes) */
window.SKYGUI_DOCS.registerGroup({
  id: "screens-general",
  title: "General Screens & Overlays",
  pages: [
    {
      id: "SkyblockMenuScreen",
      kind: "api",
      title: "SkyblockMenuScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.SkyblockMenuScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/SkyblockMenuScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SkyblockMenuScreen"],
      matchRule: "lowerTitle.contains(\"skyblock menu\")",
      configOption: "ScreenOption.SKYBLOCK_MENU",
      layoutSummary: "Clean 4-row menu frame with player inventory below; places top-level profile, skills, pets, collections, wardrobe, and storage actions in compact trimmed rows while suppressing external side tabs.",
      summary: "Styled replacement for the main Hypixel /sbmenu screen showing only non-glass action items in a clean trimmed chest panel.",
      parameters: [
        { name: "menu", type: "AbstractContainerMenu", desc: "Server menu instance." },
        { name: "playerInventory", type: "Inventory", desc: "Client player inventory." },
        { name: "title", type: "Component", desc: "Screen title." }
      ],
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Returns true when lowerTitle contains \"skyblock menu\".", returns: "boolean" },
        { name: "renderContentSlots / mouseClicked", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Renders interactive SkyBlock Menu action buttons and bottom utility bar while syncing slots.", returns: "ItemStack" }
      ]
    },

    {
      id: "InventoryOverlayHelper",
      kind: "api",
      title: "InventoryOverlayHelper",
      signature: "public final class mc.warden.client.gui.skyblockmenu.profile.InventoryOverlayHelper",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/profile/InventoryOverlayHelper.java",
      configOption: "ScreenOption.INVENTORY_EQUIPMENT / ScreenOption.INVENTORY_PET",
      layoutSummary: "Hooks into vanilla InventoryScreen via InventoryScreenMixin & AbstractRecipeBookScreenMixin. Draws a 4-slot vertical Equipment strip at (leftPos + 76, topPos + 7) and a clickable Active Pet slot at (leftPos + 151, topPos + 61).",
      summary: "Passive inventory HUD overlay rendering cached SkyBlock Equipment (Necklace, Cloak, Belt, Gloves) and the player's currently summoned Active Pet inside the survival inventory without background menu syncing.",
      fields: [
        { name: "EQUIP_X / EQUIP_START_Y / SLOT_SIZE", type: "int (76 / 7 / 18)", desc: "Inventory-relative position and slot pitch of the vertical 4-slot Equipment column." },
        { name: "PET_X / PET_Y", type: "int (151 / 61)", desc: "Far-right position of the Active Pet slot (kept clear of the recipe book toggle button)." },
        { name: "EQUIPMENT_OUTLINES / EQUIPMENT_LABELS", type: "Identifier[4] / String[4]", desc: "Slot silhouette sprites and default labels (Necklace, Cloak, Belt, Gloves)." }
      ],
      methods: [
        { name: "render", sig: "public static void render(GuiGraphicsExtractor graphics, Font font, int leftPos, int topPos, int mouseX, int mouseY)", mods: "static", desc: "Checks INVENTORY_EQUIPMENT / INVENTORY_PET toggles, draws cached slots from ProfileCache with silhouettes, and renders hover tooltips.", returns: "void" },
        { name: "mouseClicked", sig: "public static boolean mouseClicked(int leftPos, int topPos, MouseButtonEvent event)", mods: "static", desc: "Sends /equipment when an Equipment slot is clicked, or /pets when the Pet slot is clicked.", returns: "boolean" }
      ]
    }
  ]
});

window.SKYGUI_DOCS.registerGroup({
  id: "screens-profile",
  title: "Profile & Gear Screens",
  pages: [
    {
      id: "StatsEquipmentScreen",
      kind: "api",
      title: "StatsEquipmentScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.profile.StatsEquipmentScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/profile/StatsEquipmentScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "StatsEquipmentScreen"],
      matchRule: "lowerTitle.contains(\"stats & equipment\") || lowerTitle.contains(\"your skyblock profile\") || lowerTitle.contains(\"'s profile\")",
      configOption: "ScreenOption.STATS_EQUIPMENT",
      layoutSummary: "Clean player paper-doll + gear layout: cols 2 & 3 render 4 Equipment slots + held item and 4 Armor slots with vanilla silhouettes; col 4 holds social/profile icons; cols 5..7 display a 3x3 Stat Summary grid above a 5-button utility strip.",
      summary: "Unified profile overview replacing Hypixel's spread-out Stats & Equipment and /profile viewer screens, while passively updating ProfileCache equipment when viewing your own equipment.",
      fields: [
        { name: "EQUIPMENT_SLOTS / ARMOR_SLOTS / HELD_ITEM_SLOT", type: "int[] ({10,19,28,37} / {11,20,29,38} / 2)", desc: "Vertical gear columns aligned with vanilla paper-doll silhouettes." },
        { name: "OTHERS_PROFILE_SLOTS / UTILITY_SLOTS", type: "int[] ({22,31} / {47,48,50,51,52})", desc: "Secondary profile toggles (Co-op/Trade/Visit) and bottom actions." }
      ],
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches self Stats & Equipment, Your SkyBlock Profile, and inspected <Player>'s Profile menus.", returns: "boolean" },
        { name: "containerTick / renderContentSlots / handleContentSlotClick", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Syncs equipped pieces into ProfileCache on tick (when viewing your own menu), renders gear silhouettes + 3x3 stats, and dispatches slot clicks.", returns: "ItemStack" }
      ]
    },

    {
      id: "StatsBreakdownScreen",
      kind: "api",
      title: "StatsBreakdownScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.profile.StatsBreakdownScreen extends CardGridScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/profile/StatsBreakdownScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "CardGridScreen", "StatsBreakdownScreen"],
      matchRule: "lowerTitle.contains(\"stats breakdown\")",
      configOption: "ScreenOption.STATS_BREAKDOWN",
      summary: "Scrollable 2-column CardGridScreen listing every detailed combat, gathering, and wisdom stat.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"Stats Breakdown\".", returns: "boolean" },
        { name: "getCardSlots", sig: "protected List<Integer> getCardSlots()", mods: "override", desc: "Collects non-glass interior stat slots (rows 1..3, cols 1..7) plus additional populated slots.", returns: "List<Integer>" }
      ]
    },

    {
      id: "ActiveEffectsScreen",
      kind: "api",
      title: "ActiveEffectsScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.profile.ActiveEffectsScreen extends CardGridScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/profile/ActiveEffectsScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "CardGridScreen", "ActiveEffectsScreen"],
      matchRule: "lowerTitle.contains(\"active effects\")",
      configOption: "ScreenOption.ACTIVE_EFFECTS",
      summary: "Scrollable 2-column CardGridScreen showing active potions, Booster Cookie timers, and mixin effects.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"Active Effects\".", returns: "boolean" },
        { name: "getCardSlots", sig: "protected List<Integer> getCardSlots()", mods: "override", desc: "Collects upper active effect slots above the utility row.", returns: "List<Integer>" }
      ]
    },

    {
      id: "LoadoutsScreen",
      kind: "api",
      title: "LoadoutsScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.profile.LoadoutsScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/profile/LoadoutsScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "LoadoutsScreen"],
      matchRule: "lowerTitle.equals(\"loadouts\") || lowerTitle.endsWith(\" loadouts\")",
      configOption: "ScreenOption.LOADOUTS",
      layoutSummary: "Expanded UPPER_W = 344px wide frame displaying 4 vertical 74x104 loadout cards per page with horizontal SlimScrollbar. Each card previews 13 items (4 HotM/HotF/Power/Tuning, 4 Equipment, 4 Armor, 1 Pet), an Equip button, and an Edit gear icon.",
      summary: "Full visual loadout switcher integrating directly with LoadoutStorage and ProfileCache. Switching or editing a loadout automatically caches its 13-slot snapshot on disk and updates the survival inventory overlay.",
      notes: [
        { warn: false, text: "Exposes isEditingLoadoutTitle(lowerTitle) so clicking a loadout's edit button remembers its exact title and keeps the UniversalServerScreen route active inside the loadout editor." }
      ],
      fields: [
        { name: "UPPER_W / CARD_COLS / CARD_W / CARD_H", type: "int (344 / 4 / 74 / 104)", desc: "High-resolution widened frame and card dimensions." },
        { name: "PREVIEW_SLOTS", type: "int[13]", desc: "Maps server edit-menu slots {9,18,27,36, 10,19,28,37, 11,20,29,38, 21} into 13 preview cells." },
        { name: "PREV_PAGE_SLOT / NEXT_PAGE_SLOT", type: "int (17 / 44)", desc: "Server pagination slots queried inside Loadouts menus." }
      ],
      methods: [
        { name: "matchesTitle / isEditingLoadoutTitle", sig: "public static boolean isEditingLoadoutTitle(String lowerTitle)", mods: "static", desc: "Matches the Loadouts browser as well as the specific loadout editor screen last opened via the Edit button.", returns: "boolean" },
        { name: "renderContentSlots / handleContentSlotClick", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Draws 4 card previews backed by LoadoutStorage, Equips on card click, updates ProfileCache, and handles horizontal scrolling.", returns: "ItemStack" }
      ]
    },

    {
      id: "ArmorSetsScreen",
      kind: "api",
      title: "ArmorSetsScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.profile.ArmorSetsScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/profile/ArmorSetsScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "ArmorSetsScreen"],
      matchRule: "lowerTitle.contains(\"armor sets\") || lowerTitle.contains(\"equipment sets\")",
      configOption: "ScreenOption.ARMORSETS",
      layoutSummary: "5-row grid supporting interactive item placement/removal for all 9 wardrobe armor columns (slots 0..35) with Armor/Equipment silhouette placeholders and row 4 (slots 36..44) rendered as live toggle switches.",
      summary: "Unified styled Wardrobe supporting both Hypixel's Armor Sets and Equipment Sets menus. Keeps ContainerScreen Slot coordinates synchronized via syncContainerSlotPositions() so Shift-click, dragging, and item pickup feel completely native.",
      fields: [
        { name: "GEAR_SLOT_COUNT / TOGGLE_ROW_END", type: "int (36 / 45)", desc: "Top 4x9 gear slots (real editable container slots) and row 4 equip toggle buttons." },
        { name: "SWITCH_W / SWITCH_H", type: "int (16 / 10)", desc: "Pill dimensions passed to GuiDrawer.drawToggleSwitch()." }
      ],
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches both \"Armor Sets\" and \"Equipment Sets\".", returns: "boolean" },
        { name: "syncContainerSlotPositions", sig: "protected void syncContainerSlotPositions()", mods: "override", desc: "Maps slots 0..35 into real container coordinates while hiding all other container slots.", returns: "void" },
        { name: "containerTick", sig: "protected void containerTick()", mods: "override", desc: "Updates ProfileCache when an Equipment Set toggle row shows an actively equipped column.", returns: "void" },
        { name: "renderContentSlots / handleContentSlotClick", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Renders armor/equipment silhouettes behind empty gear slots, draws toggle switches on slots 36..44, and sends real container clicks for slots 0..35.", returns: "ItemStack" }
      ]
    }
  ]
});

window.SKYGUI_DOCS.registerGroup({
  id: "screens-progression",
  title: "Progression Screens",
  pages: [
    {
      id: "SkillsScreen",
      kind: "api",
      title: "SkillsScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.progression.SkillsScreen extends CardGridScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/progression/SkillsScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "CardGridScreen", "SkillsScreen"],
      matchRule: "lowerTitle.contains(\"your skills\")",
      configOption: "ScreenOption.SKILLS",
      summary: "2-column CardGridScreen displaying each SkyBlock skill card along with parsed Roman/Arabic level badges and XP progress bars.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"Your Skills\".", returns: "boolean" },
        { name: "getCardSlots / getCardUtilitySlots / splitCardText / getCardProgress", sig: "protected float getCardProgress(ItemStack stack)", mods: "override", desc: "Extracts skill slots, parses skill levels and XP lore percentages, and includes Skill Average utility controls.", returns: "float" }
      ]
    },

    {
      id: "SkillDetailScreen",
      kind: "api",
      title: "SkillDetailScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.progression.SkillDetailScreen extends NodeTrackScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/progression/SkillDetailScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "NodeTrackScreen", "SkillDetailScreen"],
      matchRule: "lowerTitle.endsWith(\" skill\") || lowerTitle.endsWith(\" class perks\") || lowerTitle.endsWith(\" collection\") (plus \"bestiary milestones\")",
      configOption: "ScreenOption.SKILL_DETAIL",
      layoutSummary: "Connects multi-row stained-glass/milestone level nodes across a winding horizontal snake track using NodeTrackScreen track segments, paired with bonus reward row (slots 36..44) and utility bar.",
      summary: "Progression track GUI shared by individual Skill pages (Mining Skill, Combat Skill...), Dungeon Class Perks, Collection milestone tracks, and Bestiary Milestones.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches screens ending with \" skill\", \" class perks\", or \" collection\" (routed explicitly alongside Bestiary Milestones in SkyGUIClient).", returns: "boolean" },
        { name: "renderContentSlots / handleContentSlotClick", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Orders level nodes by parsed Roman/integer level, draws contiguous colored track connectors, and renders milestone rewards.", returns: "ItemStack" }
      ]
    },

    {
      id: "LevelingScreen",
      kind: "api",
      title: "LevelingScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.progression.LevelingScreen extends NodeTrackScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/progression/LevelingScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "NodeTrackScreen", "LevelingScreen"],
      matchRule: "lowerTitle.equals(\"skyblock leveling\")",
      configOption: "ScreenOption.LEVELING",
      summary: "Draws a horizontal 5-node level track across slots 19..23 framed by central summary icons (4, 30), a right-side action column (16, 25, 34, 43), and utility strip.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"SkyBlock Leveling\".", returns: "boolean" }
      ]
    },

    {
      id: "PetsScreen",
      kind: "api",
      title: "PetsScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.progression.PetsScreen extends SearchableScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/progression/PetsScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "PetsScreen"],
      matchRule: "!lowerTitle.equals(\"offer pets\") && (lowerTitle.equals(\"pets\") || lowerTitle.endsWith(\" pets\") || lowerTitle.startsWith(\"pets \"))",
      configOption: "ScreenOption.PETS",
      layoutSummary: "Clean 5-row panel: top summary/utility row + packed 4x7 grid of pet items with attachSignSearch autocomplete filtering over all pet slots.",
      summary: "Pets browser with floating search popup and explicit exclusion for George's \"Offer Pets\" NPC screen so offering pets preserves interactive slot input.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches Pet menu titles (including paginated \"Pets (1/2)\") while explicitly returning false for \"offer pets\".", returns: "boolean" }
      ]
    },

    {
      id: "BestiaryScreen",
      kind: "api",
      title: "BestiaryScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.progression.BestiaryScreen extends SearchableSubMenuScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/progression/BestiaryScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "SearchableSubMenuScreen", "BestiaryScreen"],
      matchRule: "!lowerTitle.equals(\"bestiary milestones\") && (lowerTitle.equals(\"bestiary\") || lowerTitle.startsWith(\"bestiary \") || lowerTitle.endsWith(\" bestiary\"))",
      configOption: "ScreenOption.BESTIARY",
      summary: "Searchable sub-menu screen for Bestiary zones & mob categories while delegating \"Bestiary Milestones\" to SkillDetailScreen.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches Bestiary overview/category pages while excluding Bestiary Milestones.", returns: "boolean" }
      ]
    }
  ]
});

window.SKYGUI_DOCS.registerGroup({
  id: "screens-mining-foraging",
  title: "Mining & Foraging Screens",
  pages: [
    {
      id: "Hotm",
      kind: "api",
      title: "Hotm",
      signature: "public class mc.warden.client.gui.mining.Hotm extends TieredPerkTreeScreen",
      source: "src/client/java/mc/warden/client/gui/mining/Hotm.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "NodeTrackScreen", "AdvancementTreeScreen", "TieredPerkTreeScreen", "Hotm"],
      matchRule: "lowerTitle.equals(\"heart of the mountain\")",
      configOption: "ScreenOption.HOTM",
      summary: "Advancement-style vertical TieredPerkTreeScreen for Heart of the Mountain (10 tiers, 5 tiers per page) using optional hotm_frame_* textures and utility slots {47..52}.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"Heart of the Mountain\".", returns: "boolean" },
        { name: "getTreeSpritePrefix / getUtilitySlots", sig: "protected String getTreeSpritePrefix()", mods: "override", desc: "Returns \"hotm\" sprite prefix and bottom utility slot indices {47, 48, 49, 50, 51, 52}.", returns: "String" }
      ]
    },

    {
      id: "Hotf",
      kind: "api",
      title: "Hotf",
      signature: "public class mc.warden.client.gui.forging.Hotf extends TieredPerkTreeScreen",
      source: "src/client/java/mc/warden/client/gui/forging/Hotf.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "NodeTrackScreen", "AdvancementTreeScreen", "TieredPerkTreeScreen", "Hotf"],
      matchRule: "lowerTitle.equals(\"heart of the forest\")",
      configOption: "ScreenOption.HOTF",
      summary: "Advancement-style vertical TieredPerkTreeScreen for Heart of the Forest (located in package mc.warden.client.gui.forging) using hotf_frame_* sprite prefix and utility slots {47..52}.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"Heart of the Forest\".", returns: "boolean" },
        { name: "getTreeSpritePrefix / getUtilitySlots", sig: "protected String getTreeSpritePrefix()", mods: "override", desc: "Returns \"hotf\" sprite prefix and bottom utility slots.", returns: "String" }
      ]
    },

    {
      id: "ForgeScreen",
      kind: "api",
      title: "ForgeScreen",
      signature: "public class mc.warden.client.gui.mining.ForgeScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/mining/ForgeScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "ForgeScreen"],
      matchRule: "lowerTitle.equals(\"the forge\")",
      configOption: "ScreenOption.FORGE",
      layoutSummary: "Widened UPPER_W = 212px scrollable card list showing up to 7 active/empty/locked Forge slots (starting at container slot 10) with parsed remaining duration bars, item icons, and bottom utility buttons.",
      summary: "Scrollable dashboard for The Forge displaying each forge slot as a recessed card with color-coded readiness (green ready, yellow forging, gray empty/locked), duration progress meter, and click-to-claim/start action.",
      fields: [
        { name: "UPPER_W / FORGE_SLOTS / FORGE_START_SLOT", type: "int (212 / 7 / 10)", desc: "Upper frame width and server slot span (10..16)." },
        { name: "CARD_W / CARD_H / BAR_H", type: "int (182 / 25 / 4)", desc: "Per-slot Forge card dimensions and duration bar thickness." }
      ],
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"The Forge\".", returns: "boolean" },
        { name: "renderContentSlots / handleContentSlotClick", sig: "protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)", mods: "override", desc: "Parses forge item lore timers/percentages via TIME_TOKEN_PATTERN, draws cards with SlimScrollbar, and handles card + utility clicks.", returns: "ItemStack" }
      ]
    },

    {
      id: "ForgeSubScreen",
      kind: "api",
      title: "ForgeSubScreen",
      signature: "public class mc.warden.client.gui.mining.ForgeSubScreen extends SearchableScreen",
      source: "src/client/java/mc/warden/client/gui/mining/ForgeSubScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "ForgeSubScreen"],
      matchRule: "lowerTitle.equals(\"select process\")",
      configOption: "ScreenOption.FORGE",
      summary: "Sticky flow SearchableScreen for \"Select Process\" and downstream category/item recipe pages inside The Forge. Note that \"confirm process\" routes explicitly to UniversalServerScreen.withUtilityBar.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"Select Process\".", returns: "boolean" }
      ]
    },

    {
      id: "RngMeterScreen",
      kind: "api",
      title: "RngMeterScreen",
      signature: "public class mc.warden.client.gui.mining.RngMeterScreen extends SearchableSubMenuScreen",
      source: "src/client/java/mc/warden/client/gui/mining/RngMeterScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "SearchableSubMenuScreen", "RngMeterScreen"],
      matchRule: "lowerTitle.contains(\"rng meter\")",
      configOption: "ScreenOption.HOTM",
      summary: "SearchableSubMenuScreen styling RNG Meter category & item selection menus.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches any title containing \"rng meter\".", returns: "boolean" }
      ]
    }
  ]
});

window.SKYGUI_DOCS.registerGroup({
  id: "screens-economy",
  title: "Economy & Shops",
  pages: [
    {
      id: "BazaarScreen",
      kind: "api",
      title: "BazaarScreen",
      signature: "public class mc.warden.client.gui.bazaar.BazaarScreen extends TabbedBrowserScreen",
      source: "src/client/java/mc/warden/client/gui/bazaar/BazaarScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "TabbedBrowserScreen", "BazaarScreen"],
      matchRule: "lowerTitle.contains(\"bazaar\") || lowerTitle.contains(\"manage orders\")",
      configOption: "ScreenOption.BAZAAR",
      summary: "Sticky TabbedBrowserScreen for Hypixel Bazaar browsing, sub-categories, product views, instant buy/sell, and order management, paired with BazaarCatalog.",
      fields: [
        { name: "LEFT_TAB_SLOTS / RIGHT_TAB_SLOT / UTILITY_SLOTS", type: "int[] ({0,9,18,27,36} / 45 / {47,48,50,51,52})", desc: "Bazaar category side tabs, search sign slot, and bottom action controls." }
      ],
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches main Bazaar, product searches, and Manage Orders menus.", returns: "boolean" },
        { name: "isBrowserActive", sig: "protected boolean isBrowserActive(AbstractContainerMenu menu)", mods: "override", desc: "Enables 4x6 tabbed browser layout when menu has 54 container slots and category tabs are present.", returns: "boolean" }
      ]
    },

    {
      id: "BazaarCatalog",
      kind: "api",
      title: "BazaarCatalog",
      signature: "public final class mc.warden.client.gui.bazaar.BazaarCatalog",
      source: "src/client/java/mc/warden/client/gui/bazaar/BazaarCatalog.java",
      summary: "Static facade wrapping an ItemCatalog instance (bazaar-catalog.json / bazaar-recent.json) synced asynchronously against SkyblockApiClient Hypixel Bazaar + Item endpoints.",
      methods: [
        { name: "ensureSynced / record / addRecentSearch / removeRecentSearch / search", sig: "public static void ensureSynced()", mods: "static", desc: "Syncs Bazaar product IDs once on client login and delegates ItemCatalog recording/autocomplete queries.", returns: "void" }
      ]
    },

    {
      id: "AuctionScreen",
      kind: "api",
      title: "AuctionScreen",
      signature: "public class mc.warden.client.gui.auction.AuctionScreen extends TabbedBrowserScreen",
      source: "src/client/java/mc/warden/client/gui/auction/AuctionScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "TabbedBrowserScreen", "AuctionScreen"],
      matchRule: "lowerTitle contains \"auction house\", \"auctions browser\", \"auctions:\", \"manage auctions\", \"your bids\", \"create auction\", \"bin auction view\", or \"auction view\"",
      configOption: "ScreenOption.AUCTION",
      summary: "Sticky TabbedBrowserScreen for Auction House, category browser, BIN/Auction views, Bids, Create Auction, and AuctionCatalog search.",
      fields: [
        { name: "LEFT_TAB_SLOTS / RIGHT_SEARCH_SLOT / UTILITY_SLOTS", type: "int[] ({0,9,18,27,36,45} / 48 / {46,49,50,51,52,53})", desc: "Auction category tabs, search slot 48, and bottom filters/sort controls." }
      ],
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches main Auction House, browser, view, create, and bid management menus.", returns: "boolean" }
      ]
    },

    {
      id: "AuctionCatalog",
      kind: "api",
      title: "AuctionCatalog",
      signature: "public final class mc.warden.client.gui.auction.AuctionCatalog",
      source: "src/client/java/mc/warden/client/gui/auction/AuctionCatalog.java",
      summary: "Static facade wrapping an ItemCatalog instance (auction-catalog.json / auction-recent.json) synced asynchronously from SkyblockApiClient.fetchItems().",
      methods: [
        { name: "ensureSynced / record / addRecentSearch / removeRecentSearch / search", sig: "public static void ensureSynced()", mods: "static", desc: "Seeds Auction House searchable items asynchronously and records live browsed items.", returns: "void" }
      ]
    },

    {
      id: "BankScreen",
      kind: "api",
      title: "BankScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.BankScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/BankScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "BankScreen"],
      matchRule: "lowerTitle.equals(\"bank\") || lowerTitle.contains(\"bank account\") || lowerTitle.startsWith(\"bank \")",
      configOption: "ScreenOption.BANK",
      summary: "Sticky ServerScreen handling Personal/Co-op Bank, Deposit, Withdraw, and Recent Transactions menus with clean sub-menu rows and utility controls.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches Bank and Bank Account sub-pages.", returns: "boolean" }
      ]
    },

    {
      id: "NpcShopScreen",
      kind: "api",
      title: "NpcShopScreen",
      signature: "public class mc.warden.client.gui.shop.NpcShopScreen extends SimpleMenuScreen",
      source: "src/client/java/mc/warden/client/gui/shop/NpcShopScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SimpleMenuScreen", "NpcShopScreen"],
      matchRule: "Menu fallback isNpcShopMenu(menu)",
      configOption: "ScreenOption.NPC_SHOPS",
      layoutSummary: "Clean auto-trimmed NPC merchant UI extending SimpleMenuScreen. Automatically preserves empty interactive trade input slots (such as Kat pet upgrade input slots) while still forwarding item clicks safely.",
      summary: "Automatic styled GUI fallback for arbitrary SkyBlock NPC merchants and trade/upgrade NPCs without needing per-NPC title rules.",
      notes: [
        { warn: false, text: "includeEmptySlot(int slot) records empty container slots as interactive inputSlots so clicking them (or clicking while holding a cursor stack) routes through clickContainerSlot() instead of button-only clickServerButton()." }
      ],
      methods: [
        { name: "isNpcShopMenu", sig: "public static boolean isNpcShopMenu(AbstractContainerMenu menu)", mods: "static", desc: "Detects NPC shops asynchronously via ScreenRouter menu fallback by checking bottom-center Hopper or \"Close\" Barrier bordered by glass panes.", returns: "boolean" },
        { name: "includeEmptySlot / handleContentSlotClick", sig: "protected boolean includeEmptySlot(int slot)", mods: "override", desc: "Retains empty interactive input slots and dispatches real container item interactions when depositing/withdrawing items.", returns: "boolean" }
      ]
    }
  ]
});

window.SKYGUI_DOCS.registerGroup({
  id: "screens-stations",
  title: "Stations, Crafting & Island Utilities",
  pages: [
    {
      id: "CraftItemScreen",
      kind: "api",
      title: "CraftItemScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.CraftItemScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/CraftItemScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "CraftItemScreen"],
      matchRule: "lowerTitle.equals(\"craft item\")",
      configOption: "ScreenOption.CRAFT_ITEM",
      layoutSummary: "Renders vanilla Crafting Table chrome (drawCraftingTableTop) with synced interactive 3x3 crafting grid (10..30), result slot (23), vanilla Recipe Book button mapped to \"Back\" (48), and a docked 28x66 right-side panel for VIP Quick Craft slots {16, 25, 34}.",
      summary: "Rebuilds Hypixel's \"Craft Item\" chest screen into an authentic vanilla Crafting Table layout with full real-slot dragging, shift-crafting, and VIP Quick Crafting.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"Craft Item\".", returns: "boolean" }
      ]
    },

    {
      id: "AnvilScreen",
      kind: "api",
      title: "AnvilScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.AnvilScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/AnvilScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "AnvilScreen"],
      matchRule: "lowerTitle.equals(\"anvil\") || lowerTitle.equals(\"drill anvil\")",
      configOption: "ScreenOption.ANVIL",
      layoutSummary: "Vanilla Anvil header chrome mapping left input (29), right input (33), combine action button (22), and result output (13); when opened as \"Drill Anvil\", adds a left-side 3-slot extension panel ({9, 18, 27}) for drill fuel/engine/module parts plus the bottom utility bar.",
      summary: "Dual-mode Anvil and Drill Anvil station GUI supporting both standard enchanting/reforging anvil actions and Dwarven Mines Drill Anvil upgrade parts.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"Anvil\" and \"Drill Anvil\".", returns: "boolean" }
      ]
    },

    {
      id: "BrewingStandScreen",
      kind: "api",
      title: "BrewingStandScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.BrewingStandScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/BrewingStandScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "BrewingStandScreen"],
      matchRule: "lowerTitle.equals(\"brewing stand\")",
      configOption: "ScreenOption.BREWING_STAND",
      layoutSummary: "Vanilla Brewing Stand sprite mapping container slots {13, 38, 40, 42} onto vanilla ingredient + 3 bottle coordinates ({78, 55, 78, 101}, {16, 50, 57, 50}), masking fuel tube and scraping server pipe progress / timer strings beside the animated brew arrow.",
      summary: "Replaces Hypixel's 6-row Brewing Stand with vanilla Brewing Stand visuals driven dynamically by server stained-glass pipe states and server countdown timers.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"Brewing Stand\".", returns: "boolean" }
      ]
    },

    {
      id: "EnchantItemScreen",
      kind: "api",
      title: "EnchantItemScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.EnchantItemScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/EnchantItemScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "EnchantItemScreen"],
      matchRule: "lowerTitle.equals(\"enchant item\") || lowerTitle.startsWith(\"enchant item ➜\")",
      configOption: "ScreenOption.ENCHANT_ITEM",
      summary: "Enchanting Table revamp docking the target item slot (19) and enchant book info (28) on the left beside a scrollable list of enchantment cards (slots 12..34) showing XP level requirements in enchanting-table green.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches main \"Enchant Item\" and book enchantment sub-screens.", returns: "boolean" }
      ]
    },

    {
      id: "EnchantmentGuideScreen",
      kind: "api",
      title: "EnchantmentGuideScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.EnchantmentGuideScreen extends SearchableSubMenuScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/EnchantmentGuideScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "SearchableSubMenuScreen", "EnchantmentGuideScreen"],
      matchRule: "lowerTitle.contains(\"enchantment guide\")",
      configOption: "ScreenOption.ENCHANT_ITEM",
      summary: "SearchableSubMenuScreen styling the Enchantment Guide opened from inside the Enchanting Table.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches titles containing \"enchantment guide\".", returns: "boolean" }
      ]
    },

    {
      id: "ExperimentationScreen",
      kind: "api",
      title: "ExperimentationScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.ExperimentationScreen extends ChestGridScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/ExperimentationScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ChestGridScreen", "ExperimentationScreen"],
      matchRule: "lowerTitle.equals(\"experimentation table\") || lowerTitle.startsWith(\"ultrasequencer\") || lowerTitle.startsWith(\"chronomatron\") || lowerTitle.startsWith(\"superpairs\")",
      configOption: "ScreenOption.EXPERIMENTATION",
      layoutSummary: "Clean ChestGridScreen keeping real 9x6 vanilla container slot geometry intact while hiding dark gray/black border panes and keeping gameplay-critical colored glass panes visible.",
      summary: "Mod-compatible Experimentation Table & solver minigame screen preserving exact ChestGridScreen coordinates so SkyHanni/Skyblocker solvers highlight notes and pairs accurately.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches Experimentation Table, Ultrasequencer, Chronomatron, and Superpairs.", returns: "boolean" },
        { name: "isHiddenSlot", sig: "protected boolean isHiddenSlot(ItemStack stack)", mods: "override", desc: "Hides decorative border glass panes while retaining colored interactive puzzle glass.", returns: "boolean" }
      ]
    },

    {
      id: "RecipeBookScreen",
      kind: "api",
      title: "RecipeBookScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.RecipeBookScreen extends SearchableSubMenuScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/RecipeBookScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "SearchableSubMenuScreen", "RecipeBookScreen"],
      matchRule: "lowerTitle.equals(\"recipe book\") || lowerTitle.endsWith(\" recipes\")",
      configOption: "ScreenOption.RECIPE_BOOK",
      summary: "SearchableSubMenuScreen for Hypixel's Recipe Book overview and category recipe lists.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches \"Recipe Book\" and \"* Recipes\" category menus.", returns: "boolean" }
      ]
    },

    {
      id: "RecipeViewScreen",
      kind: "api",
      title: "RecipeViewScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.RecipeViewScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/RecipeViewScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "RecipeViewScreen"],
      matchRule: "Menu fallback isRecipeMenu(menu)",
      configOption: "ScreenOption.RECIPE_BOOK",
      layoutSummary: "Vanilla Crafting Table 3x3 top layout rendering ingredient slots {10..30} and result slot (25) with bottom Supercraft (32) and utility actions.",
      summary: "Async-detected Crafting Table style preview for individual item recipes opened from Recipe Book, Collections, or /viewrecipe.",
      methods: [
        { name: "isRecipeMenu", sig: "public static boolean isRecipeMenu(AbstractContainerMenu menu)", mods: "static", desc: "Detects recipe previews via CRAFTING_TABLE at slot 23, non-pane result at 25, and close/back controls.", returns: "boolean" }
      ]
    },

    {
      id: "StorageBagScreen",
      kind: "api",
      title: "StorageBagScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.StorageBagScreen extends SearchableScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/StorageBagScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "SearchableScreen", "StorageBagScreen"],
      matchRule: "lowerTitle.equals(\"sack of sacks\") || lowerTitle.equals(\"quiver\") || lowerTitle.equals(\"potion bag\") || lowerTitle.contains(\"accessory bag\")",
      configOption: "ScreenOption.BAGS",
      summary: "Trimmed real-slot storage screen for Sack of Sacks, Quiver, Potion Bag, and Accessory Bag with search popup enabled specifically on Accessory Bag.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches Sack of Sacks, Quiver, Potion Bag, and paginated Accessory Bag screens.", returns: "boolean" },
        { name: "syncContainerSlotPositions / renderContentSlots", sig: "protected void syncContainerSlotPositions()", mods: "override", desc: "Keeps interior bag storage slots genuinely interactive while mapping bottom utility navigation.", returns: "void" }
      ]
    },

    {
      id: "MinionScreen",
      kind: "api",
      title: "MinionScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.MinionScreen extends MinionSubScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/MinionScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "MinionSubScreen", "MinionScreen"],
      matchRule: "!lowerTitle.contains(\"crafted minions\") && (lowerTitle.contains(\" minion \") || lowerTitle.endsWith(\" minion\"))",
      configOption: "ScreenOption.MINION",
      layoutSummary: "Structured minion console: top header buttons {3,4,5}, left vertical upgrade rail {10,19,28,37,46} with custom skin/fuel/shipping/upgrade sprites, center 3x5 storage grid {21..43}, and bottom utility actions {48,50,53}. Automatically switches to MinionSubScreen's sub-grid layout when viewing Next Tier Previews.",
      summary: "Custom island Minion control screen presenting minion upgrades, fuel, automated shipping, and collected output cleanly.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches active minion screens while excluding Crafted Minions overview.", returns: "boolean" }
      ]
    },

    {
      id: "MinionSubScreen",
      kind: "api",
      title: "MinionSubScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.MinionSubScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/MinionSubScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "MinionSubScreen"],
      matchRule: "lowerTitle.contains(\"ideal layout\")",
      configOption: "ScreenOption.MINION",
      summary: "Shared base and concrete screen for Minion sub-menus (Ideal Layout, Next Tier Preview) preserving dark layout reference panes while stripping outer borders.",
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches Minion Ideal Layout screens.", returns: "boolean" },
        { name: "isDarkFillerPane", sig: "protected static boolean isDarkFillerPane(ItemStack stack)", mods: "static", desc: "Distinguishes outer background glass panes from colored minion footprint layout panes.", returns: "boolean" }
      ]
    },

    {
      id: "CalendarScreen",
      kind: "api",
      title: "CalendarScreen",
      signature: "public class mc.warden.client.gui.skyblockmenu.utility.CalendarScreen extends ServerScreen",
      source: "src/client/java/mc/warden/client/gui/skyblockmenu/utility/CalendarScreen.java",
      inherits: ["AbstractContainerScreen<AbstractContainerMenu>", "ContainerScreen", "BaseScreen", "ServerScreen", "CalendarScreen"],
      matchRule: "lowerTitle.contains(\", year \")",
      configOption: "ScreenOption.CALENDAR",
      layoutSummary: "Compact 7x5 day calendar grid (22x17px recessed day cells) paired with an animated sliding 140px-wide Event Details side popup anchored alongside the selected day.",
      summary: "Interactive SkyBlock Calendar screen rendering all month days in a clean 7-column calendar with smooth SLIDE_DURATION_MS = 140ms event preview cards.",
      fields: [
        { name: "CAL_ROWS / CAL_COLS / CELL_W / CELL_H", type: "int (5 / 7 / 22 / 17)", desc: "Day cell dimensions across the 7-column calendar grid." },
        { name: "POPUP_W / POPUP_GAP / SLIDE_DURATION_MS", type: "int / long (140 / 4 / 140L)", desc: "Animated side event details panel dimensions and animation duration." }
      ],
      methods: [
        { name: "matchesTitle", sig: "public static boolean matchesTitle(String lowerTitle)", mods: "static", desc: "Matches SkyBlock Calendar titles formatted as \"<Season>, Year <N>\".", returns: "boolean" }
      ]
    }
  ]
});
