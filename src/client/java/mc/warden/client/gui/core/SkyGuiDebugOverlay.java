package mc.warden.client.gui.core;

import mc.warden.client.config.SkyGuiConfig;
import mc.warden.client.debug.MenuFixtureDumper;
import mc.warden.client.gui.base.draw.GuiDrawer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class SkyGuiDebugOverlay {
	public static final int BUTTON_SIZE = 10;
	private static final int RIGHT_MARGIN = 22;

	private SkyGuiDebugOverlay() {}

	public static int buttonX(int upperPanelX, int upperPanelWidth) {
		return upperPanelX + upperPanelWidth - BUTTON_SIZE - RIGHT_MARGIN;
	}

	public static int buttonY(int topPos) {
		return topPos + 3;
	}

	public static void draw(
			GuiGraphicsExtractor graphics,
			Font font,
			int upperPanelX,
			int upperPanelWidth,
			int topPos,
			int mouseX,
			int mouseY
	) {
		if (!SkyGuiConfig.isDebugMode()) {
			return;
		}
		int bx = buttonX(upperPanelX, upperPanelWidth);
		int by = buttonY(topPos);
		boolean hovered = isHovered(mouseX, mouseY, upperPanelX, upperPanelWidth, topPos);
		graphics.fill(bx, by, bx + BUTTON_SIZE, by + BUTTON_SIZE, hovered ? 0xFF707078 : 0xFF45454C);
		graphics.outline(bx, by, BUTTON_SIZE, BUTTON_SIZE, hovered ? 0xFFFFFFFF : 0xFF2B2B30);
		GuiDrawer.drawCenteredScaledText(graphics, font, "D", bx + 5, by + 2, 0.72F, hovered ? 0xFFFFFFFF : 0xFFD0D0D0, false);
		if (hovered) {
			graphics.setTooltipForNextFrame(font, Component.literal("Copy Debug Info"), mouseX, mouseY);
		}
	}

	public static boolean handleClick(
			Minecraft minecraft,
			AbstractContainerMenu menu,
			Component title,
			double mouseX,
			double mouseY,
			int button,
			int upperPanelX,
			int upperPanelWidth,
			int topPos,
			Runnable playClick
	) {
		if (!SkyGuiConfig.isDebugMode() || button != 0) {
			return false;
		}
		if (!isHovered(mouseX, mouseY, upperPanelX, upperPanelWidth, topPos)) {
			return false;
		}
		playClick.run();
		MenuFixtureDumper.copyToClipboard(minecraft, menu, title);
		return true;
	}

	private static boolean isHovered(double mouseX, double mouseY, int upperPanelX, int upperPanelWidth, int topPos) {
		int bx = buttonX(upperPanelX, upperPanelWidth);
		int by = buttonY(topPos);
		return mouseX >= bx && mouseX < bx + BUTTON_SIZE && mouseY >= by && mouseY < by + BUTTON_SIZE;
	}
}
