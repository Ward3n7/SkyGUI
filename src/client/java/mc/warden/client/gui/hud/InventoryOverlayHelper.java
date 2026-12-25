package mc.warden.client.gui.hud;

import mc.warden.client.data.ProfileCache;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.gui.base.draw.SlotItemHelper;
import mc.warden.client.config.SkyGuiConfig;
import mc.warden.client.config.SkyGuiConfig.ScreenOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class InventoryOverlayHelper {
	private static final int EQUIP_X = 76;
	private static final int EQUIP_START_Y = 7;
	private static final int SLOT_SIZE = 18;

	private static final int PET_X = 151;
	private static final int PET_Y = 61;

	private static final Identifier[] EQUIPMENT_OUTLINES = SlotItemHelper.EQUIPMENT_PLACEHOLDERS;
	private static final String[] EQUIPMENT_LABELS = {"Necklace", "Cloak", "Belt", "Gloves"};
	private static final ItemStack DEFAULT_PET_ICON = new ItemStack(Items.BONE);

	public static void render(
			GuiGraphicsExtractor graphics,
			Font font,
			int leftPos,
			int topPos,
			int mouseX,
			int mouseY
	) {
		boolean showEquipment = SkyGuiConfig.isStyled(ScreenOption.INVENTORY_EQUIPMENT);
		boolean showPet = SkyGuiConfig.isStyled(ScreenOption.INVENTORY_PET);
		if (!showEquipment && !showPet) {
			return;
		}
		ItemStack hoveredStack = ItemStack.EMPTY;
		Component hoveredText = null;

		if (showEquipment) {
			for (int i = 0; i < EQUIPMENT_OUTLINES.length; i++) {
				int sx = leftPos + EQUIP_X;
				int sy = topPos + EQUIP_START_Y + i * SLOT_SIZE;
				GuiDrawer.drawRecessedBox(graphics, sx, sy, SLOT_SIZE, SLOT_SIZE);

				ItemStack eq = ProfileCache.getEquipment(i);
				boolean hovered = isInside(mouseX, mouseY, sx + 1, sy + 1, 16, 16);
				if (hovered) {
					GuiDrawer.drawSlotHighlightBack(graphics, sx + 1, sy + 1);
				}
				if (!eq.isEmpty()) {
					graphics.item(eq, sx + 1, sy + 1);
					graphics.itemDecorations(font, eq, sx + 1, sy + 1);
				} else {
					GuiDrawer.drawSlotPlaceholder(graphics, EQUIPMENT_OUTLINES[i], sx + 1, sy + 1);
				}
				if (hovered) {
					GuiDrawer.drawSlotHighlightFront(graphics, sx + 1, sy + 1);
					if (!eq.isEmpty()) {
						hoveredStack = eq;
					} else {
						hoveredText = Component.literal(EQUIPMENT_LABELS[i]);
					}
				}
			}
		}

		if (showPet) {
			int px = leftPos + PET_X;
			int py = topPos + PET_Y;
			boolean petHovered = isInside(mouseX, mouseY, px, py, SLOT_SIZE, SLOT_SIZE);
			GuiDrawer.drawRaisedButton(graphics, px, py, SLOT_SIZE, SLOT_SIZE, petHovered);
			ItemStack petStack = ProfileCache.getActivePet();
			boolean untexturedHead = !petStack.isEmpty()
					&& petStack.is(Items.PLAYER_HEAD)
					&& !petStack.has(DataComponents.PROFILE);
			ItemStack icon = (petStack.isEmpty() || untexturedHead) ? DEFAULT_PET_ICON : petStack;
			graphics.item(icon, px + 1, py + 1);
			if (petHovered) {
				if (!petStack.isEmpty()) {
					hoveredStack = petStack;
				} else {
					hoveredText = Component.literal("Pets (/pets)");
				}
			}
		}

		if (!hoveredStack.isEmpty()) {
			graphics.setTooltipForNextFrame(font, hoveredStack, mouseX, mouseY);
		} else if (hoveredText != null) {
			graphics.setTooltipForNextFrame(font, hoveredText, mouseX, mouseY);
		}
	}

	public static boolean mouseClicked(int leftPos, int topPos, MouseButtonEvent event) {
		boolean showEquipment = SkyGuiConfig.isStyled(ScreenOption.INVENTORY_EQUIPMENT);
		boolean showPet = SkyGuiConfig.isStyled(ScreenOption.INVENTORY_PET);
		if (!showEquipment && !showPet) {
			return false;
		}
		double mx = event.x();
		double my = event.y();

		if (showEquipment && event.button() == 0
				&& isInside(mx, my, leftPos + EQUIP_X, topPos + EQUIP_START_Y, SLOT_SIZE, SLOT_SIZE * 4)) {
			sendCommand("equipment");
			return true;
		}

		if (showPet && event.button() == 0 && isInside(mx, my, leftPos + PET_X, topPos + PET_Y, SLOT_SIZE, SLOT_SIZE)) {
			sendCommand("pets");
			return true;
		}

		return false;
	}

	private static void sendCommand(String command) {
		Minecraft mc = Minecraft.getInstance();
		mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
		if (mc.player != null) {
			mc.player.closeContainer();
			mc.player.connection.sendCommand(command);
		}
	}

	private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}
}
