# SkyGUI Developer Guide

SkyGUI swaps Hypixel SkyBlock's chest menus for custom screens. A vanilla `ContainerScreen` is
intercepted by title, wrapped in a SkyGUI screen that **still talks to the same server menu**, and
re-drawn with resource-pack-aware primitives.

This guide has three parts:

* **[Part 1 — Tutorials](#part-1--tutorials)**: build new GUIs by reusing the existing framework.
* **[Part 2 — API Reference](#part-2--api-reference)**: lookup reference for every base class, helper and widget.
* **[Part 3 — Resource packs, best practices & troubleshooting](#part-3--resource-packs-best-practices--troubleshooting)**

All paths below are relative to `src/client/java/mc/warden/client/` unless they start with `src/`.
`base.*` is short for `mc.warden.client.hub.gui.base.*`.

```
BaseScreen                      (base.screens)  panel, tabs, grid buttons, player inventory, click routing
└── ServerScreen                                server-slot rendering, utility bar, sub-menu layout
    ├── SimpleMenuScreen                        generic "centred rows + utility bar" sub-menu
    ├── CardGridScreen                          scrollable 2-column cards with progress bars
    ├── NodeTrackScreen                         node/track state helpers
    │   └── AdvancementTreeScreen               scrollable perk tree with tier rail (Hotm, Hotf)
    └── SearchableScreen                        Sign-backed search popup
        ├── SearchableSubMenuScreen             SimpleMenuScreen layout + search
        └── TabbedBrowserScreen                 side tabs + 4x6 browser + catalog search (Bazaar, Auction)
```

---

# Part 1 — Tutorials

Every SkyGUI screen follows the same contract:

1. A **public constructor** `(AbstractContainerMenu menu, Inventory playerInventory, Component title)`
   so `YourScreen::new` satisfies `ScreenRouter.ScreenFactory`.
2. A **static** `matchesTitle(String lowerTitle)` predicate. The router lower-cases the title with
   `Locale.ROOT` *before* calling it, so compare against lower-case literals only.
3. A `SkyGuiConfig.ScreenOption` so the user can switch the screen between *Styled GUI* and
   *Inventory GUI* in `/skygui`.
4. A `ScreenRouter.register(...)` call in `SkyGUIHubClient.onInitializeClient()`.

> The code samples in Part 1 were compiled against this repository (`./gradlew compileClientJava`)
> before being added to this guide.

## Tutorial A: Simple GUI

Use this when the menu is a plain grid of items with a bottom row of buttons (back / close / page
arrows). `SimpleMenuScreen` already renders the non-filler items as centred rows plus a utility bar
and forwards clicks to the server.

### Option 1 — just add the title

If the default layout is enough, add the title to `SimpleMenuScreen.matchesTitle`
(`hub/gui/base/screens/SimpleMenuScreen.java`). It is already routed and toggled by
`ScreenOption.SIMPLE_MENUS`:

```java
public static boolean matchesTitle(String lowerTitle) {
    return lowerTitle.equals("your achievements")
            // ...existing titles...
            || lowerTitle.equals("museum");          // <- new
}
```

### Option 2 — your own class with its own toggle

**Step 1 — create the screen** (e.g. `hub/gui/skyblockmenu/utility/MuseumScreen.java`):

```java
package mc.warden.client.hub.gui.skyblockmenu.utility;

import mc.warden.client.hub.gui.base.screens.SimpleMenuScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class MuseumScreen extends SimpleMenuScreen {
    public MuseumScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    // Input is already lower-cased. Keep it narrow: exact titles or a clear prefix.
    public static boolean matchesTitle(String lowerTitle) {
        return lowerTitle.equals("museum") || lowerTitle.startsWith("museum ");
    }
}
```

`MuseumScreen.matchesTitle` *hides* (does not override) the static `SimpleMenuScreen.matchesTitle`;
the method reference you register decides which one is used.

**Step 2 — add a config entry** in `hub/config/SkyGuiConfig.java`. The pattern is
`ID("key", Category.X, "Label", "Description")`; insert before the final entry's `;`:

```java
public enum ScreenOption {
    // ...
    MUSEUM("museum", Category.SKYBLOCK_MENU, "Museum", "Museum donations & rewards"),
    // ...
    INVENTORY_OVERLAY("inventory_overlay", Category.SKYBLOCK_MENU, "Inventory Overlay", "Equipment & Pet in player inventory");
}
```

New options default to `GuiStyle.STYLED` and are persisted in `config/skygui.json`. Available
categories: `HUB`, `BAZAAR`, `AUCTION`, `MINING`, `SKYBLOCK_MENU`, `Foraging`.

**Step 3 — register the route** in `SkyGUIHubClient.java`, **before** any broader route that could
also match (in particular before the `SimpleMenuScreen` catch-all, which is registered last):

```java
ScreenRouter.register(MuseumScreen::matchesTitle, MuseumScreen::new, false,
        () -> SkyGuiConfig.isStyled(ScreenOption.MUSEUM));
// ...
ScreenRouter.register(SimpleMenuScreen::matchesTitle, SimpleMenuScreen::new, true,
        () -> SkyGuiConfig.isStyled(ScreenOption.SIMPLE_MENUS));
ScreenRouter.init();
```

**Step 4 — build:**

```bash
./gradlew build
```

The project targets Java 25 (`options.release = 25`), so run Gradle with a JDK 25.

### Registration order — first match wins

`ScreenRouter` checks routes **in registration order** and uses the first whose matcher returns
`true`. Register specific matchers before general ones. Real example from `SkyGUIClient`:

```java
ScreenRouter.register(MinionSubScreen::matchesTitle, MinionSubScreen::new, false,
        () -> SkyGuiConfig.isStyled(ScreenOption.MINION));
ScreenRouter.register(MinionScreen::matchesTitle, MinionScreen::new, false,
        () -> SkyGuiConfig.isStyled(ScreenOption.MINION));
```

`MinionSubScreen` handles minion sub-pages; it is registered before `MinionScreen` so those pages do
not fall through to the main minion layout.

### `stickyFlow`

When a route with `stickyFlow = true` opens, it becomes the router's *active flow route*. If the server
then opens another container whose title matches **no** route (a sub-page, a confirmation page, a
search-result page), that container is wrapped with the **same factory** instead of falling back to
vanilla. Use `true` for multi-page flows that keep one layout (Bazaar, Auction House, Bank, Bestiary,
`SimpleMenuScreen`). Use `false` for single, self-contained screens (Anvil, Craft Item, Minion) where an
unknown follow-up page should stay vanilla. A non-sticky match clears the active flow. See
[`ScreenRouter`](#screenrouter) for the clearing rules.

---

## Tutorial B: Complex GUI

Choose the base class whose layout is closest to what you need:

| Base class | Layout you get for free | Real subclasses |
|---|---|---|
| `SearchableSubMenuScreen` | `SimpleMenuScreen` layout + Sign search popup | `RngMeterScreen`, `RecipeBookScreen`, `BestiaryScreen`, `EnchantmentGuideScreen` |
| `CardGridScreen` | Scrollable 2-column cards (name + value + progress bar), utility bar | `SkillsScreen`, `StatsBreakdownScreen`, `ActiveEffectsScreen` |
| `AdvancementTreeScreen` | Wide viewport, scrollable node tree, tier rail, server page arrows | `Hotm`, `Hotf` |
| `TabbedBrowserScreen` | Server-driven side tabs, 4x6 browser, catalog-backed search | `BazaarScreen`, `AuctionScreen` |

### B.1 — Card grid with progress bars (`CardGridScreen`)

```java
package mc.warden.client.hub.gui.skyblockmenu.progression;

import mc.warden.client.hub.gui.base.draw.SlotItemHelper;
import mc.warden.client.hub.gui.base.screens.CardGridScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class CropMilestonesScreen extends CardGridScreen {
    public CropMilestonesScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    public static boolean matchesTitle(String lowerTitle) {
        return lowerTitle.equals("crop milestones");
    }

    @Override
    protected List<Integer> getCardSlots() {
        // Inner 4x7 region of a 6-row chest (rows 1..4, cols 1..7), skipping empties/panes.
        // Re-evaluated every frame, so items that arrive late still show up.
        return collectRegionSlots(1, 1, 4, 7);
    }

    @Override
    protected List<Integer> getCardUtilitySlots() {
        return getTopAndBottomUtilitySlots();   // default: getSubMenuUtilitySlots()
    }

    @Override
    protected String[] splitCardText(ItemStack stack) {
        // "Wheat XV" -> ["Wheat", "XV"]
        String name = stack.getHoverName().getString().trim();
        int lastSpace = name.lastIndexOf(' ');
        if (lastSpace > 0 && SlotItemHelper.parseRoman(name.substring(lastSpace + 1)) > 0) {
            return new String[]{name.substring(0, lastSpace), name.substring(lastSpace + 1)};
        }
        return new String[]{name, ""};
    }

    @Override
    protected float getCardProgress(ItemStack stack) {
        if (SlotItemHelper.hasLoreContaining(stack, "maxed")) {
            return 1.0F;
        }
        return SlotItemHelper.parseLorePercent(stack);  // -1.0F = no bar
    }
}
```

Compare with the real `SkillsScreen` (`hub/gui/skyblockmenu/progression/SkillsScreen.java`).

### B.2 — Perk tree (`AdvancementTreeScreen`), modelled on `Hotm` / `Hotf`

```java
package mc.warden.client.hub.gui.mining;

import mc.warden.client.hub.gui.base.screens.AdvancementTreeScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class HeartOfTheCaveScreen extends AdvancementTreeScreen {
    private static final int[] UTILITY_SLOTS = {47, 48, 49, 50, 51, 52};

    public HeartOfTheCaveScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    public static boolean matchesTitle(String lowerTitle) {
        return lowerTitle.equals("heart of the cave");
    }

    @Override
    protected int[] getUtilitySlots() {     // required
        return UTILITY_SLOTS;
    }

    @Override
    protected String getTreeSpritePrefix() { // sprites/hotc/<suffix>, falls back to sprites/tree/<suffix>
        return "hotc";
    }

    @Override
    protected int getTotalTiers() {         // default 10
        return 8;
    }

    @Override
    protected int getPageUpSlot() {         // default 8
        return 8;
    }

    @Override
    protected int getPageDownSlot() {       // default 53
        return 53;
    }
}
```

The tree reads perk items from the 7 middle columns of each row, classifies them with
`isPerkSlot` / `isLockedPerk` / `isGoldPerk`, and scrolls through tiers by clicking the server's
page-up / page-down arrows. Override those predicates if your menu uses different items.

### B.3 — Wiring Sign-backed search (`SearchableScreen`)

Hypixel searches open a Sign editor. SkyGUI replaces that round-trip with a popup:

1. `attachSignSearch(recentSearches, candidateSlotsSupplier, nameNormalizer)` creates a `SearchPopup`
   that filters the item names in `candidateSlotsSupplier` (after `nameNormalizer`), and shows
   `recentSearches` when the query is empty.
2. A click on the search-sign utility button is intercepted with `tryToggleSearchPopup(...)` (bottom
   bar) or `tryToggleSubMenuSearchPopup(...)` (item rows) and opens the popup instead.
3. On submit the query is stored in `recentSearches` (max 10), queued with
   `SignSearchBridge.queueSearch(query)`, and the real sign button is clicked with
   `clickServerButton`. When the server opens the Sign editor, `SignSearchBridge` fills it in
   automatically.

`SearchableSubMenuScreen` does all of this for you:

```java
public class MyListScreen extends SearchableSubMenuScreen {
    private static final List<String> RECENT_SEARCHES = new ArrayList<>();

    public MyListScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, RECENT_SEARCHES);
    }

    public static boolean matchesTitle(String lowerTitle) {
        return lowerTitle.equals("my list");
    }
}
```

For a custom layout, extend `SearchableScreen` and wire it yourself:

```java
package mc.warden.client.hub.gui.skyblockmenu.utility;

import mc.warden.client.hub.gui.base.draw.SlotItemHelper;
import mc.warden.client.hub.gui.base.screens.SearchableScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class GardenVisitorsScreen extends SearchableScreen {
    private static final List<String> RECENT_SEARCHES = new ArrayList<>();

    public GardenVisitorsScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 4, UTILITY_BAR_EXTRA_HEIGHT);
        attachSignSearch(
                RECENT_SEARCHES,                    // List<String> recentSearches
                this::browserSlots,                 // Supplier<List<Integer>> candidateSlotsSupplier
                SlotItemHelper::stripLevelPrefix    // UnaryOperator<String> nameNormalizer
        );
    }

    public static boolean matchesTitle(String lowerTitle) {
        return lowerTitle.equals("visitor's logbook");
    }

    private List<Integer> browserSlots() {
        return collectRegionSlots(1, 1, 4, 7);
    }

    @Override
    protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        ItemStack hovered = renderPackedSlots(graphics, browserSlots(), mouseX, mouseY);
        ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
        return !util.isEmpty() ? util : hovered;
    }

    @Override
    protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
        ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
        List<Integer> utilSlots = getSubMenuUtilitySlots();
        if (tryToggleSearchPopup(utilSlots, mx, my)) {
            return true;                            // sign button -> popup, not the vanilla sign
        }
        return handlePackedSlotClick(browserSlots(), mx, my, button, inputType)
                || handleUtilityBarClick(utilSlots, mx, my, button, inputType);
    }
}
```

`SearchableScreen` already forwards render, mouse, scroll and key events to the popup.

### B.4 — Tabbed browser (`TabbedBrowserScreen`)

`TabbedBrowserScreen` is the layout behind the Bazaar and Auction House: server tab slots become
SkyGUI side tabs, a 4x6 region becomes the browser, and search is backed by an `ItemCatalog`
(`hub/data/`) instead of the visible slots. Follow `BazaarScreen`:

```java
public BazaarScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
    super(
            menu,
            playerInventory,
            title,
            hasSixRowChest(menu) ? 5 : computeFallbackRows(menu),  // gridRows
            isCategoryMenu(menu),                                  // browserLayout
            BazaarCatalog.INSTANCE,                                // ItemCatalog
            LEFT_TAB_SLOTS,                                        // {0, 9, 18, 27, 36}
            RIGHT_TAB_SLOT,                                        // 45
            UTILITY_SLOTS                                          // {47, 48, 50, 51, 52}
    );
    BazaarCatalog.ensureSynced();
}
```

---

## Tutorial C: Fully custom GUI with `GuiDrawer`

When none of the layouts fit, extend `ServerScreen` directly. You still get the panel, player
inventory, tooltips, carried item, server-click plumbing and utility bar; you implement two hooks:

* `ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)`: draw the upper
  area and return the hovered stack (or `ItemStack.EMPTY`) so `BaseScreen` can show its tooltip.
* `boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown)`: return `true`
  if you consumed the click.

Real examples to copy from:

| Screen | Shows how to |
|---|---|
| `hub/gui/mining/ForgeScreen.java` | wide panel (`drawWideUpperPanelFrame`), `SlimScrollbar` viewport, `wideBoxX/Y/W` |
| `hub/gui/skyblockmenu/utility/EnchantItemScreen.java` | free-form columns, dynamic `Items.BARRIER` filtering |
| `hub/gui/skyblockmenu/utility/MinionScreen.java` | `renderServerSlot` with `container/slot/*` placeholder sprites |
| `hub/gui/skyblockmenu/utility/AnvilScreen.java` | vanilla-style header (`drawAnvilTop`), custom slot positions, `isHiddenSlot` override |
| `hub/gui/skyblockmenu/utility/CraftItemScreen.java` | crafting-table layout (`drawCraftingTableTop`) |

### Worked example

Assumed server layout (6-row chest): slot 19 = input, slot 25 = action button,
slots 12–16 / 21–23 / 30–34 = recipes, 45–53 = bottom utility row.

```java
package mc.warden.client.hub.gui.skyblockmenu.utility;

import mc.warden.SkyGUI;
import mc.warden.client.hub.gui.base.draw.GuiDrawer;
import mc.warden.client.hub.gui.base.draw.SlotItemHelper;
import mc.warden.client.hub.gui.base.screens.ServerScreen;
import mc.warden.client.hub.gui.base.widgets.SlimScrollbar;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class ExampleWorkbenchScreen extends ServerScreen {
    private static final int INPUT_SLOT = 19;
    private static final int ACTION_SLOT = 25;
    private static final int[] RECIPE_SLOTS = {12, 13, 14, 15, 16, 21, 22, 23, 30, 31, 32, 33, 34};
    private static final int[] UTILITY_SLOTS = {45, 46, 47, 48, 49, 50, 51, 52, 53};
    private static final Identifier INPUT_PLACEHOLDER = SkyGUIHub.id("container/slot/minion_upgrade");
    private static final Identifier LIST_BACKGROUND = SkyGUIHub.id("workbench/list_background");

    private static final int LIST_X = 40;
    private static final int CARD_W = 110;
    private static final int CARD_H = 20;
    private static final int VISIBLE_CARDS = 4;
    private static final int SCROLLBAR_W = 6;

    private final SlimScrollbar scrollbar = new SlimScrollbar(false);

    public ExampleWorkbenchScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        // 5 content rows (90 px) + room for the utility bar. Do NOT read slots here.
        super(menu, playerInventory, title, 5, UTILITY_BAR_EXTRA_HEIGHT);
    }

    public static boolean matchesTitle(String lowerTitle) {
        return lowerTitle.equals("example workbench");
    }

    // Recomputed every frame: the server fills slots after the screen opens.
    private List<Integer> liveRecipes() {
        List<Integer> slots = collectValidSlots(RECIPE_SLOTS);
        slots.removeIf(slot -> this.menu.getSlot(slot).getItem().is(Items.BARRIER));
        return slots;
    }

    private List<Integer> liveUtility() {
        List<Integer> slots = collectValidSlots(UTILITY_SLOTS);
        slots.removeIf(slot -> this.menu.getSlot(slot).getItem().is(Items.BARRIER));
        return slots;
    }

    private int listX() { return this.panelX + CONTENT_X_OFFSET + LIST_X; }
    private int listY() { return this.panelY + CONTENT_Y_OFFSET + 2; }
    private int maxScroll() { return Math.max(0, liveRecipes().size() - VISIBLE_CARDS); }

    @Override
    protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        ItemStack hovered = ItemStack.EMPTY;
        int total = getContainerSlotCount();

        // Left column: input slot (placeholder outline when empty) + raised action button
        int inX = this.panelX + CONTENT_X_OFFSET + 8;
        int inY = this.panelY + CONTENT_Y_OFFSET + 20;
        if (INPUT_SLOT < total) {
            ItemStack h = renderServerSlot(graphics, INPUT_SLOT, inX, inY, mouseX, mouseY, INPUT_PLACEHOLDER);
            if (!h.isEmpty()) hovered = h;
        }
        if (ACTION_SLOT < total) {
            ItemStack h = renderServerButton(graphics, ACTION_SLOT, inX, inY + SLOT_SIZE + 6, mouseX, mouseY);
            if (!h.isEmpty()) hovered = h;
        }

        // Right column: recessed list box with an optional resource-pack background
        int lx = listX();
        int ly = listY();
        int listH = VISIBLE_CARDS * CARD_H;
        GuiDrawer.drawRecessedBox(graphics, lx - 1, ly - 1, CARD_W + 2, listH + 2);
        GuiDrawer.drawOptionalSprite(graphics, LIST_BACKGROUND, lx, ly, CARD_W, listH);

        List<Integer> recipes = liveRecipes();
        this.scrollbar.clamp(maxScroll());
        int start = this.scrollbar.offset();
        for (int i = 0; i < VISIBLE_CARDS && start + i < recipes.size(); i++) {
            int slot = recipes.get(start + i);
            ItemStack stack = this.menu.getSlot(slot).getItem();
            int cy = ly + i * CARD_H;
            boolean cardHovered = isInside(mouseX, mouseY, lx, cy, CARD_W, CARD_H);

            GuiDrawer.drawRaisedButton(graphics, lx, cy, CARD_W, CARD_H, cardHovered);
            renderContainerSlotItem(graphics, this.menu.getSlot(slot), lx + 2, cy + 2, mouseX, mouseY);
            GuiDrawer.drawScaledText(graphics, this.font, stack.getHoverName().getString(),
                    lx + 20, cy + 6, 0.75F, 0xFFFFFFFF, true);

            int state = SlotItemHelper.hasLoreContaining(stack, "click to craft") ? 0
                    : SlotItemHelper.hasLoreContaining(stack, "in progress") ? 1 : 2;
            GuiDrawer.drawColoredNode(graphics, lx + CARD_W - 10, cy + 6, 8, state, false);

            if (cardHovered) hovered = stack;
        }
        this.scrollbar.render(graphics, lx + CARD_W + 3, ly, SCROLLBAR_W, listH,
                maxScroll(), VISIBLE_CARDS, recipes.size());

        if (recipes.isEmpty()) {
            GuiDrawer.drawCenteredScaledText(graphics, this.font, "No recipes",
                    lx + CARD_W / 2, ly + listH / 2.0F - 3, 0.75F, 0xFFAAAAAA, true);
        }

        ItemStack util = renderUtilityBar(graphics, liveUtility(), mouseX, mouseY);
        return !util.isEmpty() ? util : hovered;
    }

    @Override
    protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
        ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
        int total = getContainerSlotCount();
        int inX = this.panelX + CONTENT_X_OFFSET + 8;
        int inY = this.panelY + CONTENT_Y_OFFSET + 20;
        int lx = listX();
        int ly = listY();
        int listH = VISIBLE_CARDS * CARD_H;

        if (button == 0 && this.scrollbar.handleMouseDown(mx, my, lx + CARD_W + 3, ly, SCROLLBAR_W, listH, maxScroll())) {
            return true;
        }
        // A real item slot: PICKUP / QUICK_MOVE should move the item normally
        if (INPUT_SLOT < total && isInside(mx, my, inX + SLOT_PADDING, inY + SLOT_PADDING, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
            clickContainerSlot(INPUT_SLOT, button, inputType);
            return true;
        }
        // A menu button: never let the icon stick to the cursor
        if (ACTION_SLOT < total && isInside(mx, my, inX, inY + SLOT_SIZE + 6, UTILITY_BTN_SIZE, UTILITY_BTN_SIZE)) {
            playClickSound();
            clickServerButton(ACTION_SLOT, button, ContainerInput.PICKUP);
            return true;
        }
        List<Integer> recipes = liveRecipes();
        int start = this.scrollbar.offset();
        for (int i = 0; i < VISIBLE_CARDS && start + i < recipes.size(); i++) {
            if (isInside(mx, my, lx, ly + i * CARD_H, CARD_W, CARD_H)) {
                playClickSound();
                clickServerButton(recipes.get(start + i), button, inputType);
                return true;
            }
        }
        return handleUtilityBarClick(liveUtility(), mx, my, button, inputType);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.scrollbar.handleMouseDrag(event.y(), listY(), VISIBLE_CARDS * CARD_H, maxScroll())) {
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.scrollbar.handleMouseUp();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isInside(mouseX, mouseY, listX(), listY(), CARD_W + SCROLLBAR_W + 3, VISIBLE_CARDS * CARD_H)) {
            this.scrollbar.scrollBy(verticalAmount > 0 ? -1 : 1, maxScroll());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }
}
```

Register it like any other screen (Tutorial A, steps 2–4).

### Rules for custom screens

1. **Never cache slot contents in the constructor.** The screen is created when the container opens,
   *before* the server sends the items. Read `this.menu.getSlot(i).getItem()` (or call
   `collectValidSlots` / `collectRegionSlots`) at render/click time.
2. **Draw items with `renderContainerSlotItem`** (or `renderServerSlot` / `renderServerButton`, which
   call it). It goes through vanilla `extractSlot`, so resource-pack item models, CIT and decorations
   work. Don't call `graphics.item(...)` directly for server items.
3. **Use `clickServerButton`, not `clickContainerSlot`, for menu buttons.** It snapshots the slot and
   carried stack, sends the click, then restores both, so the button icon never sticks to the cursor.
   Keep `clickContainerSlot` for real item slots (input slots, player inventory).
4. **Filter `Items.BARRIER` dynamically.** Hypixel puts barriers (Close, locked states) in slots that
   can change while the menu is open. Filter in the per-frame slot list, as `EnchantItemScreen`
   does, or use `isValidUtilitySlot(slot)`.
5. **Keep `matchesTitle` narrow.** Prefer `equals` or a clear `startsWith`/`endsWith`. A loose
   `contains` can take over unrelated menus because the first match wins.

---

# Part 2 — API Reference

Each entry follows the PyTorch layout: signature, description, **Parameters**, **Methods**
(or **Variables** / **Hooks**) and **Examples**. Unless stated otherwise, members are
`protected` and meant to be used from subclasses.

---

## ScreenRouter

```
final class mc.warden.client.hub.gui.ScreenRouter
```

Static registry that replaces vanilla container screens with SkyGUI screens. `init()` registers a
`ScreenEvents.BEFORE_INIT` listener: when a `ContainerScreen` is about to initialise, its title is
lower-cased with `Locale.ROOT`, routes are tested in registration order, and the first match whose
`enabled` supplier returns `true` is opened instead via `client.gui.setScreen(factory.create(menu,
inventory, title))`. If nothing matches, the active sticky-flow route (if any) is used.

**Parameters** (of `register`):

* **lowerTitleMatcher** (`Predicate<String>`): receives the lower-cased container title.
* **factory** (`ScreenFactory`): `Screen create(AbstractContainerMenu menu, Inventory playerInventory, Component title)`;
  normally `YourScreen::new`.
* **stickyFlow** (`boolean`, default `true`): keep this route active for later containers that match no route.
* **enabled** (`BooleanSupplier`, default `() -> true`): checked on every open; normally
  `() -> SkyGuiConfig.isStyled(ScreenOption.X)`.

**Methods:**

* `public static void register(Predicate<String> lowerTitleMatcher, ScreenFactory factory, boolean stickyFlow, BooleanSupplier enabled)`: append a route.
* `public static void register(Predicate<String> lowerTitleMatcher, ScreenFactory factory, boolean stickyFlow)`: `enabled = () -> true`.
* `public static void register(Predicate<String> lowerTitleMatcher, ScreenFactory factory)`: `stickyFlow = true`, `enabled = () -> true`.
* `public static boolean isInFlow()`: `true` while an active flow route is set.
* `public static void init()`: registers the tick and `BEFORE_INIT` listeners. Call once, **after** all `register` calls.
* `public static void markFlowActive()`: called by `SignSearchBridge.queueSearch`. Currently a no-op; the active route is kept by the rules below.

**Variables:**

* `activeFlowRoute` (private): set to the matched route when it has `stickyFlow = true`, otherwise set to `null`.

**Flow rules** (from `init()`):

| Event | Effect |
|---|---|
| `AbstractSignEditScreen` opens while `SignSearchBridge.hasPendingSearch()` or `isInFlow()` | ignored; flow kept |
| `ContainerScreen` opens | `SignSearchBridge.clearAwaitingResult()`; route by title, else by `activeFlowRoute` |
| Matched route is disabled | flow cleared; vanilla screen shown |
| Any other screen that is not a `BaseScreen` or `NumberInputScreen` opens | flow cleared |
| End of client tick with no screen open and no pending search | flow cleared |

**Examples:**

```java
ScreenRouter.register(BazaarScreen::matchesTitle, BazaarScreen::new, true,
        () -> SkyGuiConfig.isStyled(ScreenOption.BAZAAR));
ScreenRouter.register(AnvilScreen::matchesTitle, AnvilScreen::new, false,
        () -> SkyGuiConfig.isStyled(ScreenOption.ANVIL));
ScreenRouter.init();
```

---

## SignSearchBridge

```
final class mc.warden.client.hub.gui.SignSearchBridge
```

Replaces Hypixel's Sign-editor prompts. `register()` adds a `ScreenEvents.AFTER_INIT` hook for
`AbstractSignEditScreen`. When a sign editor opens:

1. If a query is queued, it is sent immediately with `sendSignUpdate` and the screen is closed.
2. Else, if the sign prompt (non-empty lines that are not all `^`) contains `amount`, `price`,
   `order`, `bid`, `coins` or `custom` (case-insensitive), a numeric `NumberInputScreen` opens.
3. Else, if a router flow is active or the prompt contains `search`, `NumberInputScreen.textSearch` opens.

`sendSignUpdate` sends `new ServerboundSignUpdatePacket(pos, true, value, "", "", "")` and sets
`awaitingResultTicks = 40`, keeping the router flow alive for 40 client ticks (≈2 s) while the server
opens the result container. Every replacement sets `suppressNextRemoved = true`;
`AbstractSignEditScreenMixin` calls `consumeSuppressRemoved()` so vanilla's `removed()` does not send
its own (empty) sign update.

**Parameters** (of `queueSearch`):

* **query** (`String`): text for the first sign line. `null`/blank is ignored; otherwise trimmed.

**Methods:**

* `public static void register()`: install the `AFTER_INIT` hook (called from `SkyGUIClient`).
* `public static void queueSearch(String query)`: queue a query for the next sign editor.
* `public static boolean hasPendingSearch()`: `pendingQuery != null || awaitingResultTicks > 0`.
* `public static void tick()`: decrement `awaitingResultTicks`; called each tick by `ScreenRouter`.
* `public static void clearAwaitingResult()`: reset `awaitingResultTicks` to 0 when a container opens.
* `public static boolean consumeSuppressRemoved()`: read-and-clear `suppressNextRemoved`; used by the mixin.

**Examples:**

```java
// What SearchableScreen does on submit:
SignSearchBridge.queueSearch("enchanted diamond");
clickServerButton(searchSignSlot, 0, ContainerInput.PICKUP); // server opens a sign -> auto-filled
```

---

## BaseScreen

```
abstract class mc.warden.client.hub.gui.base.screens.BaseScreen
        extends AbstractContainerScreen<AbstractContainerMenu>
```

Root of all SkyGUI screens. Draws the upper panel (background, recessed content box, header, side
tabs), optional grid buttons, the 9x4 player inventory, carried item and tooltips, and routes mouse
input. Subclasses fill the content box via `renderContentSlots` / `handleContentSlotClick`.

**Parameters:**

* **menu** (`AbstractContainerMenu`): the server menu.
* **playerInventory** (`Inventory`): the local player's inventory.
* **title** (`Component`): container title.
* **gridRows** (`int`): content height in 18 px rows (`contentHeight = gridRows * SLOT_SIZE`).
* **extraMiddleHeight** (`int`): extra px between the content box and the player inventory (e.g. `UTILITY_BAR_EXTRA_HEIGHT`).

**Variables:**

| Constant | Value | Meaning |
|---|---|---|
| `PANEL_WIDTH` | `176` | panel width (vanilla chest) |
| `CONTENT_X_OFFSET` | `7` | content box x offset from `panelX` |
| `CONTENT_Y_OFFSET` | `14` | content box y offset from `panelY` |
| `CONTENT_WIDTH` | `162` | `9 * 18` |
| `GRID_COLS` | `9` | columns per row |
| `SLOT_SIZE` | `18` | slot pitch |
| `SLOT_INNER_SIZE` | `16` | item area |
| `SLOT_PADDING` | `1` | item inset inside a slot |
| `HEADER_TEXT_COLOR` | `0xFF404040` | title colour |

Fields available to subclasses include `panelX`, `panelY`, `panelHeight`, `contentHeight`, `font`,
`menu` and `title`.

**Hooks:**

* `protected abstract void setupTabs()`: add side tabs (`ServerScreen` implements it as empty).
* `protected abstract void onTabSelected(SideTab tab)`: a side tab was clicked.
* `protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY)`: draw the content area; return the hovered stack.
* `protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown)`: handle a content click; return `true` if consumed.
* `protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY)`: draw the header (default title text).
* `protected void drawUpperPanelFrame(GuiGraphicsExtractor graphics)`: draw upper panel background, content box, tabs and header. Override for wide layouts.

**Methods:**

* `protected final void addLeftTab(String id, Item icon, String label)` / `addLeftTab(String id, Item icon, String label, List<String> keywords)`
* `protected final void addRightTab(String id, Item icon, String label)` / `addRightTab(String id, Item icon, String label, List<String> keywords)`
* `protected final void addButton(int gridX, int gridY, Item icon, String label, Runnable onClick)`: 1-based grid button.
* `protected final void renderContainerSlotItem(GuiGraphicsExtractor graphics, Slot slot, int itemX, int itemY, int mouseX, int mouseY)`: draw a real menu slot at any position by translating the pose and calling vanilla `extractSlot`.
* `protected final int gridSlotX(int gridX)` / `gridSlotY(int gridY)`: **1-based** grid column/row to screen x/y.
* `protected final void clickContainerSlot(int menuSlotId, int button, ContainerInput inputType)`: plain vanilla slot click (`-999` = outside).
* `protected final void playClickSound()`: UI button click sound.
* `protected static boolean isInside(double mx, double my, int x, int y, int w, int h)`: hit test.
* `protected static int centeredOrigin(int outerStart, int outerSize, int innerSize)`: centre helper.

**Render pipeline** (`extractRenderState`):

1. `extractBackground`
2. `drawUpperPanelFrame`
3. `renderContentSlots`
4. grid buttons (only if no content stack is hovered)
5. player inventory grid
6. carried item, or tooltip (content stack → grid button → inventory stack → tab)

**Click priority** (`mouseClicked`):

1. side tabs (left button)
2. grid buttons (left button)
3. `handleContentSlotClick` (left/right)
4. player inventory slots (left/right; shift = `QUICK_MOVE`)
5. carried item dropped when clicking outside the panel

**Examples:**

```java
@Override
protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
    graphics.text(this.font, "Anvil", this.panelX + 60, this.panelY + 6, HEADER_TEXT_COLOR, false);
}
```

---

## ServerScreen

```
abstract class mc.warden.client.hub.gui.base.screens.ServerScreen extends BaseScreen
```

Base for every screen backed by a server container. Adds server-slot rendering and clicking,
cursor-safe button clicks, the bottom utility bar, centred sub-menu rows, server-driven side tabs
and wide-panel helpers. Glass panes are hidden by default.

**Parameters:**

* **menu**, **playerInventory**, **title**: as `BaseScreen`.
* **gridRows** (`int`): content rows; `computeUpperRows(menu)` derives it from the container size.
* **extraMiddleHeight** (`int`): pass `UTILITY_BAR_EXTRA_HEIGHT` (`18`) when using the utility bar, else `0`.

**Variables:** `UTILITY_BTN_SIZE = 18`, `UTILITY_BTN_GAP = 2`, `UTILITY_BAR_TOP_GAP = 6`,
`UTILITY_BAR_EXTRA_HEIGHT = 18`, `UTILITY_ROW_SLOTS = 9`.

**Methods: slots and layout**

* `protected int getContainerSlotCount()`: `menu.slots.size() - 36` (player inventory excluded).
* `protected static int computeUpperRows(AbstractContainerMenu menu)`: rows above the bottom utility row, clamped to `1..5`.
* `protected boolean isHiddenSlot(ItemStack stack)`: default `isGlassPane(stack)`.
* `protected static boolean isGlassPane(ItemStack stack)`: delegates to `SlotItemHelper`.
* `protected final int serverSlotX(int slot)` / `serverSlotY(int slot)`: **0-based** server slot to its chest-grid position.
* `protected final boolean isServerSlotHit(int slot, double mx, double my)`: hit test on the 16x16 item area.
* `protected final boolean isServerButtonHit(int slot, double mx, double my)`: hit test on the 18x18 button.
* `protected final List<Integer> collectValidSlots(int... candidateSlots)`: in-range, non-empty, non-glass slots.
* `protected final List<Integer> collectRegionSlots(int startRow, int startCol, int rows, int cols)`: same, for a rectangular region.
* `protected final boolean isValidUtilitySlot(int slot)`: non-empty, not glass, not `Items.BARRIER`.
* `protected static float parseLorePercent(ItemStack stack)`: delegates to `SlotItemHelper`.

**Methods: rendering and clicking**

* `protected final ItemStack renderServerSlot(GuiGraphicsExtractor graphics, int serverSlot, int sx, int sy, int mouseX, int mouseY)`: recessed slot + item + hover highlight. Overloads add a trailing `Identifier emptyPlaceholderSprite` or `ItemStack emptyPlaceholderItem` drawn when the slot is empty.
* `protected final ItemStack renderServerButton(GuiGraphicsExtractor graphics, int serverSlot, int bx, int by, int mouseX, int mouseY)`: raised 18x18 button with the slot's item.
* `protected final ItemStack renderServerSlotGrid(GuiGraphicsExtractor graphics, int[] slots, int mouseX, int mouseY)`: `renderServerSlot` at each slot's chest position.
* `protected final boolean handleServerSlotGridClick(int[] slots, double mx, double my, int button, ContainerInput inputType)`: matching click handler (uses `clickServerButton`).
* `protected final ItemStack renderPackedSlots(GuiGraphicsExtractor graphics, List<Integer> serverSlots, int mouseX, int mouseY)` / `handlePackedSlotClick(List<Integer> serverSlots, double mx, double my, int button, ContainerInput inputType)`: slots packed left-to-right, top-to-bottom.
* `protected final void clickServerButton(int slotIndex, int button, ContainerInput inputType)`: copies the slot and carried stacks, calls `clickContainerSlot`, then restores both copies, so client prediction can't put the button on the cursor.

**Methods: sub-menu and utility bar**

* `protected final ItemStack renderSubMenuSlots(...)` / `renderSubMenuButtons(...)` / `handleSubMenuSlotClick(double mx, double my, int button, ContainerInput inputType)`: centred rows of non-hidden items above the utility row.
* `protected final List<List<Integer>> getSubMenuRows()`: those rows.
* `protected final List<Integer> getSubMenuUtilitySlots()`: valid slots in the last 9 container slots.
* `protected final List<Integer> getTopAndBottomUtilitySlots()`: valid slots in the first and last 9.
* `protected final List<Integer> collectUtilityRange(int startInclusive, int endExclusive)`: valid utility slots in a range.
* `protected final ItemStack renderUtilityBar(GuiGraphicsExtractor graphics, List<Integer> slots, int mouseX, int mouseY)`: centred button bar below the content box.
* `protected final boolean handleUtilityBarClick(List<Integer> slots, double mx, double my, int button, ContainerInput inputType)`
* `protected final int getUtilityBarSlotAt(List<Integer> slots, double mx, double my)` / `utilityBarY()`

**Methods: server tabs**

* `protected final SideTab createTabFromSlot(int slot)`: tab from a server item, or `null`.
* `protected final boolean populateServerTabs(int[] leftSlots, int rightSlot)`: rebuild tabs from server slots (`rightSlot < 0` = none); returns `true` once every expected tab has arrived.
* `protected final void selectTabMatchingTitle()`: activate the tab whose keywords match the title.
* `protected final boolean clickMatchingServerTabSlot(SideTab tab)`: click the server slot whose name matches the tab.

**Methods: wide panel**

* `protected final void drawWideUpperPanelFrame(GuiGraphicsExtractor graphics, int upperWidth)`: upper panel wider than 176 px, centred on the inventory.
* `protected final int wideUpperX(int upperWidth)`, `wideBoxX(int upperWidth)` (`+7`), `wideBoxY()`, `wideBoxW(int upperWidth)` (`upperWidth - 14`).

**Examples:**

```java
@Override
protected void drawUpperPanelFrame(GuiGraphicsExtractor graphics) {
    drawWideUpperPanelFrame(graphics, 204);
}

@Override
protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    ItemStack hovered = renderServerSlotGrid(graphics, new int[]{10, 11, 12}, mouseX, mouseY);
    ItemStack util = renderUtilityBar(graphics, getSubMenuUtilitySlots(), mouseX, mouseY);
    return !util.isEmpty() ? util : hovered;
}
```

---

## SimpleMenuScreen

```
class mc.warden.client.hub.gui.base.screens.SimpleMenuScreen extends ServerScreen
```

Generic sub-menu: non-filler items as centred rows plus the bottom utility bar. Hides only neutral
filler panes (`SlotItemHelper.isFillerPane`), so coloured panes used as status icons stay visible.
Registered last with `stickyFlow = true` as the catch-all for `ScreenOption.SIMPLE_MENUS`.

**Parameters:** `menu` (`AbstractContainerMenu`), `playerInventory` (`Inventory`), `title` (`Component`).
Rows are `computeUpperRows(menu)`.

**Methods:**

* `public SimpleMenuScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title)`
* `public static boolean matchesTitle(String lowerTitle)`: built-in title list (achievements, collections, rewards, crafted minions, quests, calendar, bags, …).

**Examples:**

```java
ScreenRouter.register(SimpleMenuScreen::matchesTitle, SimpleMenuScreen::new, true,
        () -> SkyGuiConfig.isStyled(ScreenOption.SIMPLE_MENUS));
```

---

## SearchableScreen

```
abstract class mc.warden.client.hub.gui.base.screens.SearchableScreen extends ServerScreen
```

Adds a `SearchPopup` to the right of the panel and forwards render, mouse, scroll and key events to
it. While the popup is open the panel moves left (down to `searchMinPanelX()`) to make room.

**Parameters:** `menu`, `playerInventory`, `title`, `gridRows` (`int`), `extraMiddleHeight` (`int`).

**Methods:**

* `protected final void attachSignSearch(List<String> recentSearches, Supplier<List<Integer>> candidateSlotsSupplier, UnaryOperator<String> nameNormalizer)`: popup that searches the names of the visible candidate slots; submitting queues the query in `SignSearchBridge` and clicks the search sign.
* `protected final void attachSearchPopup(SearchPopup popup)`: attach a custom popup (e.g. catalog-backed).
* `protected final boolean tryToggleSearchPopup(List<Integer> utilSlots, double mx, double my)`: toggle the popup if the click hit a search-sign utility button.
* `protected final boolean tryToggleSubMenuSearchPopup(double mx, double my)`: same, for sub-menu row slots.
* `protected boolean isSearchSignSlot(int slotIndex)`: `SignItem`, or a name containing `search`.
* `protected int searchMinPanelX()` / `searchPopupY()`: popup layout hooks.
* `protected final void updateLayoutForSearch()`: re-layout after the popup opens or closes.

**Parameters** (of `attachSignSearch`):

* **recentSearches** (`List<String>`): mutable, usually `static`; newest first, max 10.
* **candidateSlotsSupplier** (`Supplier<List<Integer>>`): slots to search, evaluated per query.
* **nameNormalizer** (`UnaryOperator<String>`): e.g. `UnaryOperator.identity()` or `SlotItemHelper::stripLevelPrefix`.

**Examples:** see [Tutorial B.3](#b3--wiring-sign-backed-search-searchablescreen).

---

## SearchableSubMenuScreen

```
abstract class mc.warden.client.hub.gui.base.screens.SearchableSubMenuScreen extends SearchableScreen
```

`SimpleMenuScreen` layout plus Sign search over every upper (non-utility) slot. Clicks on a search
sign in either the rows or the utility bar open the popup.

**Parameters:**

* **menu**, **playerInventory**, **title**: as above.
* **recentSearches** (`List<String>`): history list passed to `attachSignSearch` (normaliser = identity).

**Examples:**

```java
public class RngMeterScreen extends SearchableSubMenuScreen {
    private static final List<String> RECENT_SEARCHES = new ArrayList<>();
    public RngMeterScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, RECENT_SEARCHES);
    }
}
```

---

## CardGridScreen

```
abstract class mc.warden.client.hub.gui.base.screens.CardGridScreen extends ServerScreen
```

Scrollable two-column card list. Each card shows the item, two text lines and an optional progress
bar. 4 visible rows, `CARD_W = 74`, `CARD_H = 20`, text scale `0.72F`, with a slim scrollbar and the
utility bar.

**Parameters:** `menu`, `playerInventory`, `title`.

**Hooks:**

* `protected abstract List<Integer> getCardSlots()`: slots to show as cards.
* `protected List<Integer> getCardUtilitySlots()`: default `getSubMenuUtilitySlots()`.
* `protected String[] splitCardText(ItemStack stack)`: `[line1, line2]`; default splits off the last word of the hover name when it starts with a digit, `+` or `-` (e.g. `"Strength +12"`), else `[name, ""]`.
* `protected float getCardProgress(ItemStack stack)`: `0..1`, or a negative value for no bar.

**Examples:** see [Tutorial B.1](#b1--card-grid-with-progress-bars-cardgridscreen).

---

## NodeTrackScreen

```
abstract class mc.warden.client.hub.gui.base.screens.NodeTrackScreen extends ServerScreen
```

Shared helpers for screens that draw nodes connected by tracks.

**Parameters:** `menu`, `playerInventory`, `title`, `gridRows`, `extraMiddleHeight`.

**Variables:** `STATE_UNLOCKED = 0`, `STATE_IN_PROGRESS = 1`, `STATE_LOCKED = 2` (same values as `GuiDrawer.drawColoredNode`).

**Methods:**

* `protected static int paneNodeState(ItemStack stack)`: lime/green pane → unlocked, yellow/orange → in progress, else locked.
* `protected static int trackColor(int state)`: `0xFF3E8E41` / `0xFFD4A017` / `0xFF4A4A4A`.
* `protected static void drawTrackSegment(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color)`: 2 px horizontal or vertical line (diagonals are ignored).

**Examples:**

```java
int state = paneNodeState(this.menu.getSlot(slot).getItem());
drawTrackSegment(graphics, x1, y, x2, y, trackColor(state));
GuiDrawer.drawColoredNode(graphics, x2, y - 9, 18, state, hovered);
```

---

## AdvancementTreeScreen

```
abstract class mc.warden.client.hub.gui.base.screens.AdvancementTreeScreen extends NodeTrackScreen
```

Wide, scrollable perk tree with a tier rail and slim scrollbar. Perks are read from columns 1–7 of
each visible row and connected with tracks. The mouse wheel and scrollbar clicks press the server's
page-up / page-down slots (with a 120 ms cooldown) instead of scrolling locally. Every visual can be
replaced by a resource pack through `drawCustomSprite`.

**Parameters:**

* **menu**, **playerInventory**, **title**: as above.
* **viewportRows** (`int`, default `DEFAULT_VIEWPORT_ROWS = 6`)
* **upperWidth** (`int`, default `DEFAULT_UPPER_W = 204`)

**Hooks:**

* `protected abstract int[] getUtilitySlots()`
* `protected int getPageUpSlot()`: default `8`.
* `protected int getPageDownSlot()`: default `53`.
* `protected int getVisibleTiers()`: default `DEFAULT_VISIBLE_TIERS = 5`.
* `protected int getTotalTiers()`: default `DEFAULT_TOTAL_TIERS = 10`.
* `protected String getTreeSpritePrefix()`: default `"tree"`.
* `protected boolean isPerkSlot(ItemStack stack)`: non-empty and not a filler pane.
* `protected boolean isLockedPerk(ItemStack stack)`: empty, `coal` or `coal_block`.
* `protected boolean isGoldPerk(ItemStack stack)`: `diamond`, `emerald_block` or `redstone_block`.
* `protected int extractPerkLevel(ItemStack stack)`: number after a lore line starting `Level `, else `0`.

**Methods:**

* `protected boolean drawCustomSprite(GuiGraphicsExtractor graphics, String suffix, int x, int y, int w, int h)`: tries `skygui:<prefix>/<suffix>` (when prefix ≠ `tree`), then `skygui:tree/<suffix>`; returns `false` if neither exists.

**Examples:** see [Tutorial B.2](#b2--perk-tree-advancementtreescreen-modelled-on-hotm--hotf).

---

## TabbedBrowserScreen

```
abstract class mc.warden.client.hub.gui.base.screens.TabbedBrowserScreen extends SearchableScreen
```

Bazaar/Auction-style layout. Server tab slots become side tabs (`populateServerTabs`), the active tab
follows the title, and tab clicks click the matching server slot. In browser layout, a 4x6 region
(`BROWSER_START_ROW = 1`, `BROWSER_START_COL = 2`) is drawn as the item browser; otherwise the
sub-menu layout is used. Search uses the `ItemCatalog` (`catalog::search`), not the visible slots.

**Parameters:**

* **menu**, **playerInventory**, **title**
* **gridRows** (`int`)
* **browserLayout** (`boolean`): use the 4x6 browser layout.
* **catalog** (`ItemCatalog`): search source and recent-search store.
* **leftTabSlots** (`int[]`), **rightTabSlot** (`int`), **utilitySlots** (`int[]`)

**Methods:**

* `protected static boolean hasSixRowChest(AbstractContainerMenu menu)` / `computeFallbackRows(AbstractContainerMenu menu)`
* `protected boolean isBrowserActive(AbstractContainerMenu menu)`

**Examples:** see [Tutorial B.4](#b4--tabbed-browser-tabbedbrowserscreen).

---

## GuiDrawer

```
final class mc.warden.client.hub.gui.base.draw.GuiDrawer
```

Static drawing primitives built on vanilla textures and sprites, so resource packs restyle SkyGUI
automatically. Optional SkyGUI sprites are drawn only when the pack provides them; otherwise a
built-in fallback is drawn.

**Parameters** (common):

* **graphics** (`GuiGraphicsExtractor`): current render context.
* **x, y, w, h** (`int`): rectangle in screen px.
* **itemX, itemY** (`int`): top-left of a 16x16 item area.

**Methods:**

| Signature | Description |
|---|---|
| `drawPanelBackground(GuiGraphicsExtractor graphics, int x, int y, int w, int h)` | vanilla container panel at any size |
| `drawRecessedBox(GuiGraphicsExtractor graphics, int x, int y, int w, int h)` | inset (slot-style) box |
| `drawRaisedButton(GuiGraphicsExtractor graphics, int x, int y, int w, int h, boolean hovered)` | vanilla `widget/button[_highlighted]` |
| `drawColoredNode(GuiGraphicsExtractor graphics, int bx, int by, int size, int state, boolean hovered)` | state `0` unlocked (green), `1` in progress (gold), other values locked (red); uses `skygui:node/*` if present |
| `drawSlotPlaceholder(GuiGraphicsExtractor graphics, Identifier sprite, int itemX, int itemY)` | 16x16 empty-slot outline sprite (no-op for `null`) |
| `drawSlotPlaceholderItem(GuiGraphicsExtractor graphics, ItemStack stack, int itemX, int itemY)` | item dimmed with `0x808B8B8B` as a placeholder |
| `drawSlotHighlightBack(GuiGraphicsExtractor graphics, int itemX, int itemY)` / `drawSlotHighlightFront(...)` | vanilla hover highlight, drawn before / after the item |
| `drawOptionalSprite(GuiGraphicsExtractor graphics, Identifier spriteId, int x, int y, int w, int h)` → `boolean` | draws only if `textures/gui/sprites/<path>.png` exists |
| `hasGuiSprite(Identifier spriteId)` → `boolean` | the existence check used above |
| `drawScaledText(GuiGraphicsExtractor graphics, Font font, String text, float x, float y, float scale, int color, boolean shadow)` | scaled text; a `FormattedCharSequence` overload exists |
| `drawCenteredScaledText(GuiGraphicsExtractor graphics, Font font, String text, int cx, float y, float scale, int color, boolean shadow)` | scaled text centred on `cx` |
| `drawScaledItem(GuiGraphicsExtractor graphics, ItemStack stack, float x, float y, float scale)` | scaled item icon |
| `drawAnvilTop(GuiGraphicsExtractor graphics, int panelX, int panelY)` | vanilla anvil header |
| `drawCraftingTableTop(GuiGraphicsExtractor graphics, int panelX, int panelY)` | vanilla crafting-table header |

All methods are `public static`.

**Examples:**

```java
GuiDrawer.drawPanelBackground(graphics, x, y, 120, 60);
GuiDrawer.drawRecessedBox(graphics, x + 7, y + 14, 106, 38);
if (!GuiDrawer.drawOptionalSprite(graphics, SkyGUIHub.id("mymenu/banner"), x + 8, y + 15, 104, 36)) {
    GuiDrawer.drawCenteredScaledText(graphics, font, "Banner", x + 60, y + 30, 0.75F, 0xFFFFFFFF, true);
}
GuiDrawer.drawColoredNode(graphics, x + 50, y + 40, 18, 1, hovered);
```

---

## SlotItemHelper

```
final class mc.warden.client.hub.gui.base.draw.SlotItemHelper
```

Static helpers for reading Hypixel menu items.

**Parameters** (common): **stack** (`ItemStack`).

**Methods:**

* `public static String itemPath(ItemStack stack)`: registry path, e.g. `"gray_stained_glass_pane"`.
* `public static boolean isGlassPane(ItemStack stack)`: any `*stained_glass_pane` or `glass_pane`.
* `public static boolean isFillerPane(ItemStack stack)`: only gray, light gray and black stained panes, or `glass_pane`.
* `public static float parseLorePercent(ItemStack stack)`: first `NN%` / `NN.N%` in lore as `0.0..1.0` (clamped), or `-1.0F` if none.
* `public static boolean hasLoreContaining(ItemStack stack, String... lowerNeedles)`: any lore line (lower-cased) contains any needle. Pass lower-case needles.
* `public static int extractLevel(ItemStack stack)`: trailing number or Roman numeral of the name, else the stack count.
* `public static int parseRoman(String token)`: `I V X L C`; returns `-1` for any other character.
* `public static String stripLevelPrefix(String name)`: removes a leading `[Lvl N] `.

**Examples:**

```java
float p = SlotItemHelper.parseLorePercent(stack);           // 0.42F, or -1.0F
int lvl = SlotItemHelper.extractLevel(stack);                // "Mining XXV" -> 25
boolean maxed = SlotItemHelper.hasLoreContaining(stack, "max level reached");
```

---

## SlimScrollbar

```
final class mc.warden.client.hub.gui.base.widgets.SlimScrollbar(boolean horizontal)
```

Scroll state, input handling and rendering for a thin scrollbar. The caller owns the layout and
passes the track rectangle and `maxScroll` on each call.

**Parameters:**

* **horizontal** (`boolean`): `true` for a horizontal bar, `false` for vertical.

**Methods:**

* `public int offset()`: current offset.
* `public void setOffset(int offset, int maxScroll)`: set and clamp to `0..maxScroll`.
* `public void clamp(int maxScroll)`: re-clamp after the content size changes.
* `public void scrollBy(int delta, int maxScroll)`
* `public boolean handleMouseDown(double mx, double my, int x, int y, int w, int h, int maxScroll)`: start dragging or jump; `true` if inside the track.
* `public boolean handleMouseDrag(double pointerPos, int trackOrigin, int trackLength, int maxScroll)`: pass `my`/`y`/`h` (vertical) or `mx`/`x`/`w` (horizontal).
* `public void handleMouseUp()`
* `public void render(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int maxScroll, int visibleCount, int totalCount)`: draws nothing when `maxScroll <= 0`.

**Examples:**

```java
private final SlimScrollbar scrollbar = new SlimScrollbar(false);
// render
scrollbar.clamp(maxScroll);
scrollbar.render(graphics, x, y, 6, h, maxScroll, visibleRows, totalRows);
// mouseClicked / mouseDragged / mouseReleased / mouseScrolled
scrollbar.handleMouseDown(mx, my, x, y, 6, h, maxScroll);
scrollbar.handleMouseDrag(event.y(), y, h, maxScroll);
scrollbar.handleMouseUp();
scrollbar.scrollBy(verticalAmount > 0 ? -1 : 1, maxScroll);
```

---

## NumberInputScreen

```
class mc.warden.client.hub.gui.base.widgets.NumberInputScreen(String prompt, Consumer<String> onSubmit)
        extends Screen
```

Replacement for Hypixel's amount/price sign prompts, opened by `SignSearchBridge`. Shows a text
field, preset buttons `1`, `64`, `160`, `512`, `1024`, and a clipboard button that appears only when
the clipboard holds a valid number. Input may be a number with an optional `k`/`m`/`b` suffix
(`1.5m`) or an expression evaluated by `MathEvaluator` (`2*64`, `(3+1)*1k`); the evaluated result is
previewed and submitted. `ScreenRouter` keeps the active flow while this screen is open.

**Parameters:**

* **prompt** (`String`): title; blank → `"Enter Amount"` (`"Enter Search"` for `textSearch`).
* **onSubmit** (`Consumer<String>`): receives the final value.

**Methods:**

* `public NumberInputScreen(String prompt, Consumer<String> onSubmit)`: numeric mode.
* `public static NumberInputScreen textSearch(String prompt, Consumer<String> onSubmit)`: plain text mode (no presets or math).

**Examples:**

```java
Minecraft.getInstance().gui.setScreen(
        new NumberInputScreen("Enter amount", value -> System.out.println("submit " + value)));
```

---

## SearchPopup

```
final class mc.warden.client.hub.gui.base.widgets.SearchPopup(
        Function<String, List<SearchPopup.Entry>> searchFn,
        Consumer<String> onSubmit,
        Consumer<String> onRemoveRecent,
        Runnable onStateChanged)
```

Floating search box with a scrollable result list (`DEFAULT_WIDTH = 132`, `DEFAULT_HEIGHT = 148`,
6 visible rows). Usually created for you by `SearchableScreen.attachSignSearch` (or
`TabbedBrowserScreen` with a catalog). **Enter** (or numpad Enter) calls `onSubmit` with the box text;
clicking a result calls it with the entry name. In sign-backed screens `onSubmit` stores the recent
search, calls `SignSearchBridge.queueSearch(query)` and clicks the search sign with `clickServerButton`.

**Parameters:**

* **searchFn** (`Function<String, List<Entry>>`): query → results; `record Entry(String name, ItemStack icon)`.
* **onSubmit** (`Consumer<String>`): submit callback.
* **onRemoveRecent** (`Consumer<String>`): remove-button callback for recent entries.
* **onStateChanged** (`Runnable`): called when the popup opens or closes (layout refresh).

**Methods:** `isOpen()`, `setOpen(Screen owner, boolean open)`, `toggle(Screen owner)`,
`refreshResults()`, `init(Font, int anchorX, int anchorY, int screenWidth, int screenHeight)`,
`updateBounds(...)`, `render(GuiGraphicsExtractor, Font, int mouseX, int mouseY)`, and input
forwarding (`mouseClicked`, `mouseReleased`, `mouseDragged`, `mouseScrolled`, `keyPressed`).

**Examples:**

```java
attachSearchPopup(new SearchPopup(
        catalog::search,
        this::submitSearch,
        catalog::removeRecentSearch,
        this::updateLayoutForSearch
));
```

---

## SkyGuiConfig

```
final class mc.warden.client.hub.config.SkyGuiConfig
```

Per-screen style settings, stored as JSON in `config/skygui.json`. Each `ScreenOption` maps to a
`GuiStyle`: `STYLED` (`"Styled GUI"`, default) or `INVENTORY` (`"Inventory GUI"`, vanilla).
`/skygui` opens `SkyGuiConfigScreen`, where options are grouped by `Category` and each can be switched between the two styles.

**Parameters** (of a `ScreenOption` entry):

* **key** (`String`): JSON key, lower snake case.
* **category** (`Category`): `HUB`, `BAZAAR`, `AUCTION`, `MINING`, `SKYBLOCK_MENU`, `Foraging`.
* **label** (`String`): name shown in `/skygui`.
* **description** (`String`): tooltip/description text.

**Methods:**

* `public static boolean isStyled(ScreenOption option)`: `getStyle(option) == GuiStyle.STYLED`.
* `public static GuiStyle getStyle(ScreenOption option)` / `setStyle(ScreenOption option, GuiStyle style)`
* `public static List<ScreenOption> getOptionsForCategory(Category category)`
* `public static void load()` / `save()`

**Examples:**

```java
// SkyGuiConfig.ScreenOption
MINION("minion", Category.SKYBLOCK_MENU, "Minion", "Minion storage, upgrades & actions"),

// SkyGUIHubClient
ScreenRouter.register(MinionScreen::matchesTitle, MinionScreen::new, false,
        () -> SkyGuiConfig.isStyled(ScreenOption.MINION));
```

---

# Part 3 — Resource packs, best practices & troubleshooting

## Sprite reference

SkyGUI draws with vanilla sprites wherever possible (`widget/button`, `recipe_book/tab`, slot
highlights, container/anvil/crafting textures), so any GUI pack restyles it. SkyGUI-specific sprites
live under `assets/skygui/textures/gui/sprites/` (sprite id `skygui:<path>`):

| Path | Used by | Shipped | Fallback |
|---|---|---|---|
| `container/slot/{belt,cloak,gloves,necklace}.png` | equipment slots (`StatsEquipmentScreen`, inventory overlay) | yes | — |
| `container/slot/{minion_skin,minion_fuel,minion_shipping,minion_upgrade}.png` | `MinionScreen` empty slots | yes | — |
| `node/{unlocked,in_progress,locked,hovered}.png` | `GuiDrawer.drawColoredNode` | no (optional) | coloured bevel box / white outline |
| `<prefix>/<suffix>.png` | `AdvancementTreeScreen.drawCustomSprite` (prefix from `getTreeSpritePrefix()`, e.g. `hotm`, `hotf`) | no (optional) | `tree/<suffix>.png`, then built-in drawing |
| `tree/<suffix>.png` | shared tree fallback | no (optional) | built-in drawing |

Tree suffixes used by `AdvancementTreeScreen`: `background`, `tier_<n>`, `tier_unlocked`,
`tier_in_progress`, `tier_locked`, `tier_hovered`, `node_unlocked`, `node_locked`, `node_gold`,
`node_hovered`.

To add a sprite to your own screen, call `GuiDrawer.drawOptionalSprite(graphics, SkyGUIHub.id("path"), …)`
and draw your fallback when it returns `false`.

## Best practices

* **Filter `Items.BARRIER` dynamically**, in the per-frame slot list (`isValidUtilitySlot`, or `removeIf(... is(Items.BARRIER))`).
* **Keep `matchesTitle` narrow** and register specific routes before general ones (first match wins).
* **Always draw server items with `renderContainerSlotItem`** (or `renderServerSlot` / `renderServerButton`) so pack item models work.
* **Use `clickServerButton` for menu buttons**: it restores the slot and carried stack to prevent cursor-stuck items.
* **Don't cache slots in constructors**: items arrive after the screen opens.
* **Sign search has a 40-tick window**: after a sign update, `hasPendingSearch()` stays `true` for 40 ticks so the flow survives until the result container opens.
* **Know the flow-clearing rules**: no screen + no pending search on tick; any non-`BaseScreen`, non-`NumberInputScreen` screen; a matched route that is disabled.

## Troubleshooting

| Symptom | Likely cause | Fix |
|---|---|---|
| Vanilla chest still shows | no matcher returns `true`, or option set to *Inventory GUI* | check the lower-cased title; check `/skygui` |
| The wrong SkyGUI screen opens | an earlier, broader route matched | narrow its matcher or register yours earlier |
| Screen is empty right after opening | slots cached in the constructor | read slots during render |
| Clicked button stays on the cursor | `clickContainerSlot` used for a button | use `clickServerButton` |
| Pack item textures missing | item drawn with `graphics.item` | use `renderContainerSlotItem` |
| Search result page opens as vanilla | route not sticky, or result arrived after the 40-tick window | use `stickyFlow = true` for the flow |
| Close/barrier button appears as an item | barrier not filtered | filter `Items.BARRIER` per frame |
