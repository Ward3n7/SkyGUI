package mc.warden.client.gui.skyblockmenu.utility;

import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.gui.base.screens.ServerScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BrewingStandScreen extends ServerScreen {

    private static final int[] VANILLA_SLOT_IDS = { 3, 0, 1, 2 };
    private static final int[] HYPIXEL_SLOT_IDS = { 13, 38, 40, 42 };
    private static final int[] HYPIXEL_PIPE_SLOTS = { 20, 21, 22, 23, 24, 29, 31, 33 };
    private static final int[] HYPIXEL_TIMER_SLOTS = { 22, 20, 21, 23, 24, 29, 31, 33, 30, 32, 4 };
    private static final int HYPIXEL_STATUS_SLOT = 22;
    private static final int[] BUBBLE_LENGTHS = { 29, 24, 20, 16, 11, 6, 0 };
    private static final Pattern TIMER_PATTERN =
            Pattern.compile("\\d+m \\d+s|\\d+(\\.\\d+)?s|\\d+:\\d{2}", Pattern.CASE_INSENSITIVE);

    private static final int[] SLOT_X = { 78, 55, 78, 101 };
    private static final int[] SLOT_Y = { 16, 50, 57, 50 };

    public BrewingStandScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 3, 10);
    }

    public static boolean matchesTitle(String lowerTitle) {return lowerTitle.equals("brewing stand");}
    private boolean isVanillaMenu() {return getContainerSlotCount() <= 5;}
    private int[] slotIds() {return isVanillaMenu() ? VANILLA_SLOT_IDS : HYPIXEL_SLOT_IDS;}
    @Override
    protected boolean isHiddenSlot(ItemStack stack) {return isGlassPane(stack) || stack.is(Items.BARRIER);}

    @Override
    protected void syncContainerSlotPositions() {
        int total = getContainerSlotCount();
        int[] ids = slotIds();
        for (int i = 0; i < ids.length; i++) {
            if (ids[i] >= total) continue;
            Slot slot = this.menu.getSlot(ids[i]);
            slot.x = this.panelX + SLOT_X[i] + SLOT_PADDING - this.leftPos;
            slot.y = this.panelY + SLOT_Y[i] + SLOT_PADDING - this.topPos;
        }
    }

    @Override
    protected void renderContentHeader(GuiGraphicsExtractor graphics, int contentX, int contentY) {
        GuiDrawer.drawBrewingTop(graphics, this.panelX, this.panelY);
        renderBrewingProgress(graphics);
        String text = "Brewing Stand";
        int x = this.panelX + (176 - this.font.width(text)) / 2;
        graphics.text(this.font, text, x, this.panelY + 6, HEADER_TEXT_COLOR, false);
    }

    private void renderBrewingProgress(GuiGraphicsExtractor graphics) {
        int arrowHeight = 0;
        int bubbleHeight = 0;
        String timerText = null;

        if (getActiveMenu() instanceof BrewingStandMenu bsm) {
            int ticks = bsm.getBrewingTicks();
            if (ticks > 0) {
                arrowHeight = (int) (28.0F * (1.0F - ticks / 400.0F));
                bubbleHeight = BUBBLE_LENGTHS[(ticks / 2) % BUBBLE_LENGTHS.length];
                timerText = ((ticks + 19) / 20) + "s";
            }
        } else {
            int total = getContainerSlotCount();
            int activePipes = 0;
            for (int slot : HYPIXEL_PIPE_SLOTS) {
                if (slot >= total) continue;
                ItemStack pane = this.menu.getSlot(slot).getItem();
                if (isActiveBrewPane(pane)) {
                    activePipes++;
                }
            }
            if (activePipes > 0) {
                arrowHeight = Math.max(1, (activePipes * 28) / HYPIXEL_PIPE_SLOTS.length);
                bubbleHeight = BUBBLE_LENGTHS[(int) ((System.currentTimeMillis() / 100L) % BUBBLE_LENGTHS.length)];
            }
            timerText = extractServerTimer(total);
        }

        GuiDrawer.drawBrewingProgress(graphics, this.panelX, this.panelY, arrowHeight, bubbleHeight);
        if (timerText != null && !timerText.isEmpty()) {
            graphics.text(this.font, timerText, this.panelX + 110, this.panelY + 26, HEADER_TEXT_COLOR, false);
        }
    }

    private String extractServerTimer(int totalSlots) {
        for (int slot : HYPIXEL_TIMER_SLOTS) {
            if (slot >= totalSlots) continue;
            ItemStack stack = this.menu.getSlot(slot).getItem();
            if (stack.isEmpty()) continue;

            String match = findTimerToken(stack.getHoverName().getString());
            if (match != null) return match;

            ItemLore lore = stack.get(DataComponents.LORE);
            if (lore != null) {
                for (Component line : lore.lines()) {
                    match = findTimerToken(line.getString());
                    if (match != null) return match;
                }
            }
        }
        return null;
    }

    private static String findTimerToken(String text) {
        if (text == null || text.isEmpty()) return null;
        Matcher matcher = TIMER_PATTERN.matcher(text);
        return matcher.find() ? matcher.group() : null;
    }

    private static boolean isActiveBrewPane(ItemStack stack) {
        if (stack.isEmpty() || !isGlassPane(stack)) return false;
        String path = SlotItemHelper.itemPath(stack);
        return !path.equals("light_blue_stained_glass_pane")
                && !path.equals("gray_stained_glass_pane")
                && !path.equals("black_stained_glass_pane")
                && !path.equals("red_stained_glass_pane");
    }

    @Override
    protected ItemStack renderContentSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        ItemStack hovered = ItemStack.EMPTY;
        int total = getContainerSlotCount();
        int[] ids = slotIds();

        for (int i = 0; i < ids.length; i++) {
            if (ids[i] >= total) continue;
            ItemStack h = renderBrewingSlot(graphics, ids[i],
                    this.panelX + SLOT_X[i], this.panelY + SLOT_Y[i], mouseX, mouseY);
            if (!h.isEmpty()) hovered = h;
        }
        if (hovered.isEmpty() && !isVanillaMenu() && HYPIXEL_STATUS_SLOT < total
                && isInside(mouseX, mouseY, this.panelX + 97, this.panelY + 16, 9, 28)) {
            ItemStack status = this.menu.getSlot(HYPIXEL_STATUS_SLOT).getItem();
            if (!status.isEmpty()) hovered = status;
        }
        return hovered;
    }

    @Override
    protected boolean handleContentSlotClick(double mx, double my, int button, boolean shiftDown) {
        ContainerInput inputType = shiftDown ? ContainerInput.QUICK_MOVE : ContainerInput.PICKUP;
        int total = getContainerSlotCount();
        int[] ids = slotIds();

        for (int i = 0; i < ids.length; i++) {
            if (ids[i] >= total) continue;
            if (isInside(mx, my,
                    this.panelX + SLOT_X[i] + SLOT_PADDING,
                    this.panelY + SLOT_Y[i] + SLOT_PADDING,
                    SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
                if (isVanillaMenu()) {
                    clickContainerSlot(ids[i], button, inputType);
                } else {
                    clickServerButton(ids[i], button, inputType);
                }
                return true;
            }
        }
        return false;
    }

    private ItemStack renderBrewingSlot(GuiGraphicsExtractor graphics, int slotIndex,
                                        int sx, int sy, int mouseX, int mouseY) {
        int itemX = sx + SLOT_PADDING;
        int itemY = sy + SLOT_PADDING;
        boolean isHovered = isInside(mouseX, mouseY, itemX, itemY, SLOT_INNER_SIZE, SLOT_INNER_SIZE);

        if (isHovered) {
            GuiDrawer.drawSlotHighlightBack(graphics, itemX, itemY);
        }
        ItemStack stack = this.menu.getSlot(slotIndex).getItem();
        boolean showItem = !stack.isEmpty() && !isGlassPane(stack) && !stack.is(Items.BARRIER);
        if (showItem) {
            renderContainerSlotItem(graphics, this.menu.getSlot(slotIndex), itemX, itemY, mouseX, mouseY);
        }
        if (isHovered) {
            GuiDrawer.drawSlotHighlightFront(graphics, itemX, itemY);
            return showItem ? stack : ItemStack.EMPTY;
        }
        return ItemStack.EMPTY;
    }

}
