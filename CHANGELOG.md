# Changelog

## 0.0.4

### Added
- **V2 Architecture Rewrite**: Unified `SkyGuiScreen`, `SlotLayout`, `SlotRole`, `SlotSelectors`, `ScreenRegistry` (explicit `ScopeBehavior` and priority tiers), and declarative `ScreenDefinitions` driving 6 reusable templates (`SimpleGridScreen`, `CardScreen`, `SearchGridScreen`, `PerkTreeScreen`, `BrowserScreen`, `UniversalScreen`).
- **Universal Menu Fallback**: Added `UniversalScreen` at the lowest-priority `FALLBACK` tier for unregistered server menus (e.g. NPC shops, Kat exchanges), hiding blank glass panes while keeping interactive air input slots editable and leaving all registered/disabled routes unaffected.
- **GitHub Releases Update Checker**: Added `UpdateChecker` to asynchronously check `Ward3n7/SkyGUI` latest releases and send a clickable chat update link once per session on Hypixel servers.
- **Milestone Enchanted Outlines**: Added crisp `1px` white outlines (`0xFFFFFFFF`) in `SkillDetailScreen` around milestone nodes whose items have explicit enchantments/glint (`SlotItemHelper.isExplicitlyEnchanted`).
- **Debug Mode Toggle Command**: Added `/skygui debug` and `/skygui debug <true|false>` with a colored `SystemToast` notification, hiding `[D]` (`Copy Debug Info`) buttons unless debug mode is enabled.
- **Offline Testing & Fuzz Toolkit**: Added `MenuFixtureDumper` (`/skygui dump`), `MenuGalleryManager` (`/skygui gallery`), pure-Java `MenuTextParsers`, and 9 JUnit test suites.

### Changed
- **Flat Panels & Resource-Pack Divider**: Replaced recessed upper content trays with unified panel backgrounds by default and replaced hardcoded divider lines with `GuiDrawer.drawHorizontalDivider` sampled from `generic_54.png` across the full inner frame width (`upperPanelWidth - 8`).
- **Corner Pagination Arrows**: Updated `SkyGuiScreen.placeUtilitySlots` and `LoadoutsScreen` to pin `Previous Page` far-left and `Next Page` far-right while centering `Go Back` and middle controls.
- **Config & Cache Paths**: Migrated config, catalogs, profile cache, loadouts, and dumps under `config/skygui/` and scoped loadouts cleanly per player, slot, and name (`formatVersion = 3`).

### Fixed
- **Catharsis & Resource Pack Slot Pinning**: Added `GuiGraphicsExtractorMixin` (priority `2000`) alongside `SkyGuiScreen.extractSlot` so slot-context resource pack textures stay active without letting GUI modifiers shift utility buttons onto neighboring slots.
- **Profile & Active Pet Accuracy**: Fixed `StatsEquipmentScreen` active pet slot placement directly below Boots (`PET_SLOT = 47`), inspected-player pet syncing guards, normalized pet matching (`ProfileCache`), and fallback `Items.BONE` rendering for untextured skulls.
- **Bazaar Category Pagination**: Fixed `BrowserScreen.Spec.isBazaarCategoryBrowserMenu` and utility slot sets so multi-page Bazaar sub-menus display Next/Previous Page buttons properly.

## 0.0.3

### Added
- **Loadout Edit Screen** (`LoadoutEditScreen`): Dedicated edit view under the Loadouts config toggle with custom bottom utility buttons, keeping all 13 loadout slots visible and clickable even when deselected (e.g. empty Pet slot).
- **Drill Anvil**: Added Drill Anvil layout support to `AnvilScreen` with the 3-slot left-side extension panel and bottom utility bar.
- **Documentation & Resource Pack Guide**: Added the browsable HTML documentation site in `docs/` and `RESOURCE_PACK_GUIDE.md`.

### Changed
- **Loadouts & Inventory Overlay**: Enlarged `LoadoutsScreen` for better readability, removed background `ProfileSyncManager` syncing, and made clicking any Equipment slot in the inventory overlay run `/equipment` (matching the Pet button).
- **HotM & HotF Scroll Sound**: Suppressed the server-side button click noise when scrolling `Hotm` / `Hotf` (`SoundManagerMixin`) and replaced it with a soft amethyst chime (`AMETHYST_BLOCK_CHIME`).
- **Universal Menus & NPC Shops**: `UniversalServerScreen` now handles NPC shops directly, no longer carries sticky flow into other screens, and `ScreenRouter` only replaces exact vanilla `ContainerScreen` instances.
- **Dynamic Mod Version**: `SkyGuiConfig` now reads the mod version automatically from `gradle.properties` via Fabric metadata.

### Fixed
- **Mod Compatibility**: Excluded `Fast Travel`, `Warp`, `Travel`, and `Chocolate Factory` menus so mods like Modern Warp load normally, and preserved external mod buttons/overlays on custom screens.
- **Offer Pets & Cursor Grabs**: Excluded `Offer Pets` from `PetsScreen` so George's pet-selling menu keeps its input slot, and prevented grabbing glass panes or menu items into the cursor in `LoadoutEditScreen` and sub-menus.
