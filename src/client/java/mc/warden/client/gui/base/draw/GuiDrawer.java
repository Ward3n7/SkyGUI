package mc.warden.client.gui.base.draw;

import mc.warden.SkyGUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * shared static helpers for drawing GUI elements, including vanilla-style
 */
public final class GuiDrawer {
	public static final int COLOR_SLOT_HOVER = 0x80FFFFFF;

	private static final int VANILLA_TEXTURE_SIZE = 256;

	private static final Identifier CONTAINER_TEXTURE =
			Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
	private static final Identifier CRAFTING_TEXTURE =
			Identifier.withDefaultNamespace("textures/gui/container/crafting_table.png");
	private static final Identifier ANVIL_TEXTURE =
			Identifier.withDefaultNamespace("textures/gui/container/anvil.png");
	private static final Identifier BREWING_STAND_SPRITE =
			Identifier.withDefaultNamespace("textures/gui/container/brewing_stand.png");
	private static final Identifier BREW_PROGRESS_SPRITE =
			Identifier.withDefaultNamespace("container/brewing_stand/brew_progress");
	private static final Identifier BUBBLES_SPRITE =
			Identifier.withDefaultNamespace("container/brewing_stand/bubbles");
	private static final Identifier RECIPE_BOOK_BTN_SPRITE =
			Identifier.withDefaultNamespace("recipe_book/button");
	private static final Identifier RECIPE_BOOK_BTN_HIGHLIGHTED_SPRITE =
			Identifier.withDefaultNamespace("recipe_book/button_highlighted");
	private static final Identifier BUTTON_SPRITE =
			Identifier.withDefaultNamespace("widget/button");
	private static final Identifier BUTTON_HIGHLIGHTED_SPRITE =
			Identifier.withDefaultNamespace("widget/button_highlighted");
	private static final Identifier TAB_SPRITE =
			Identifier.withDefaultNamespace("recipe_book/tab");
	private static final Identifier TAB_SELECTED_SPRITE =
			Identifier.withDefaultNamespace("recipe_book/tab_selected");
	private static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE =
			Identifier.withDefaultNamespace("container/slot_highlight_back");
	private static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE =
			Identifier.withDefaultNamespace("container/slot_highlight_front");
	private static final Identifier SCROLLER_SPRITE =
			Identifier.withDefaultNamespace("widget/scroller");
	private static final Identifier SCROLLER_BG_SPRITE =
			Identifier.withDefaultNamespace("widget/scroller_background");

	private static int containerTextureSize() {
//		Minecraft mc = Minecraft.getInstance();
//		if (mc == null) return VANILLA_TEXTURE_SIZE;
//		TextureManager tm = mc.getTextureManager();
//		if (tm == null) return VANILLA_TEXTURE_SIZE;
//		AbstractTexture tex = tm.getTexture(CONTAINER_TEXTURE);
//		if (tex == null) return VANILLA_TEXTURE_SIZE;
//		GpuTexture gpu = tex.getTexture();
//		if (gpu == null) return VANILLA_TEXTURE_SIZE;
//		int w = gpu.getWidth(0);
//		return w > 0 ? w : VANILLA_TEXTURE_SIZE;
		return VANILLA_TEXTURE_SIZE;
	}
	public static void drawPanelBackground(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
		int ts = containerTextureSize();
		float s = ts / (float) VANILLA_TEXTURE_SIZE;
		drawHorizontalPanelBand(graphics, x, y, w, 0.0F, 17, ts, s);

		int midTop = y + 17;
		int midBottom = y + h - 7;
		for (int curY = midTop; curY < midBottom; curY += 18) {
			int sliceH = Math.min(18, midBottom - curY);
			graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
					x, curY, 0.0F, scaleV(17.0F, s), 7, sliceH, ts, ts);
			graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
					x + w - 7, curY, scaleU(169.0F, s), scaleV(17.0F, s), 7, sliceH, ts, ts);
			for (int fillY = curY; fillY < curY + sliceH; fillY += 10) {
				int fh = Math.min(10, curY + sliceH - fillY);
				tileHorizontal(graphics, x + 7, fillY, w - 14, fh, 7.0F, 4.0F, 162, ts, s);
			}
		}

		drawHorizontalPanelBand(graphics, x, y + h - 7, w, 215.0F, 7, ts, s);
	}

	private static void drawHorizontalPanelBand(
			GuiGraphicsExtractor graphics, int x, int y, int w, float v, int h, int ts, float s) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
				x, y, 0.0F, scaleV(v, s), 7, h, ts, ts);
		tileHorizontal(graphics, x + 7, y, w - 14, h, 7.0F, v, 162, ts, s);
		graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
				x + w - 7, y, scaleU(169.0F, s), scaleV(v, s), 7, h, ts, ts);
	}

	private static void tileHorizontal(
			GuiGraphicsExtractor graphics,
			int x, int y, int totalW, int h,
			float u, float v, int chunkMax,
			int ts, float s
	) {
		for (int cx = 0; cx < totalW; cx += chunkMax) {
			int cw = Math.min(chunkMax, totalW - cx);
			graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
					x + cx, y, scaleU(u, s), scaleV(v, s), cw, h, ts, ts);
		}
	}

	public static void drawPlayerInventoryBackground(GuiGraphicsExtractor graphics, int panelX, int invTopY) {
		int ts = containerTextureSize();
		float s = ts / (float) VANILLA_TEXTURE_SIZE;
		graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
				panelX, invTopY - 1, 0.0F, scaleV(139.0F, s), 176, 83, ts, ts);
	}

	public static void drawCraftingTableTop(GuiGraphicsExtractor graphics, int panelX, int panelY) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, CRAFTING_TEXTURE,
				panelX, panelY, 0.0F, 0.0F, 176, 83, VANILLA_TEXTURE_SIZE, VANILLA_TEXTURE_SIZE);
	}

	public static void drawAnvilTop(GuiGraphicsExtractor graphics, int panelX, int panelY) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, ANVIL_TEXTURE,
				panelX, panelY, 0.0F, 0.0F, 176, 70, VANILLA_TEXTURE_SIZE, VANILLA_TEXTURE_SIZE);
		graphics.blit(RenderPipelines.GUI_TEXTURED, ANVIL_TEXTURE,
				panelX + 58, panelY + 19, 58.0F, 4.0F, 112, 13, VANILLA_TEXTURE_SIZE, VANILLA_TEXTURE_SIZE);
		graphics.blit(RenderPipelines.GUI_TEXTURED, ANVIL_TEXTURE,
				panelX + 58, panelY + 31, 58.0F, 4.0F, 112, 7, VANILLA_TEXTURE_SIZE, VANILLA_TEXTURE_SIZE);
		graphics.blit(RenderPipelines.GUI_TEXTURED, ANVIL_TEXTURE,
				panelX + 99, panelY + 45, 58.0F, 4.0F, 24, 13, VANILLA_TEXTURE_SIZE, VANILLA_TEXTURE_SIZE);
		graphics.blit(RenderPipelines.GUI_TEXTURED, ANVIL_TEXTURE,
				panelX + 99, panelY + 57, 58.0F, 4.0F, 24, 5, VANILLA_TEXTURE_SIZE, VANILLA_TEXTURE_SIZE);
	}

	public static void drawBrewingTop(GuiGraphicsExtractor graphics, int panelX, int panelY) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, BREWING_STAND_SPRITE,
				panelX, panelY, 0.0F, 0.0F, 176, 80, VANILLA_TEXTURE_SIZE, VANILLA_TEXTURE_SIZE);
		cover(graphics, panelX + 16, panelY + 16, 18, 18);
		cover(graphics, panelX + 34, panelY + 22, 26, 26);
		cover(graphics, panelX + 59, panelY + 43, 20, 6);
	}

	public static void drawBrewingProgress(GuiGraphicsExtractor graphics, int panelX, int panelY,
	                                       int arrowHeight, int bubbleHeight) {
		if (arrowHeight > 0) {
			int ax = panelX + 97;
			int ay = panelY + 16;
			int h = Math.min(28, arrowHeight);
			graphics.enableScissor(ax, ay, ax + 9, ay + h);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BREW_PROGRESS_SPRITE, ax, ay, 9, 28);
			graphics.disableScissor();
		}
		if (bubbleHeight > 0) {
			int bx = panelX + 63;
			int by = panelY + 14;
			int h = Math.min(29, bubbleHeight);
			graphics.enableScissor(bx, by + 29 - h, bx + 12, by + 29);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BUBBLES_SPRITE, bx, by, 12, 29);
			graphics.disableScissor();
		}
	}

	private static void cover(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
		int PATCH_U = 58, PATCH_V = 4, PATCH_W = 112, PATCH_H = 10;
		for (int dy = 0; dy < h; dy += PATCH_H) {
			for (int dx = 0; dx < w; dx += PATCH_W) {
				int cw = Math.min(PATCH_W, w - dx);
				int ch = Math.min(PATCH_H, h - dy);
				graphics.blit(RenderPipelines.GUI_TEXTURED, BREWING_STAND_SPRITE,
						x + dx, y + dy, (float) PATCH_U, (float) PATCH_V,
						cw, ch, VANILLA_TEXTURE_SIZE, VANILLA_TEXTURE_SIZE);
			}
		}
	}

	public static void drawRecipeBookButton(GuiGraphicsExtractor graphics, int x, int y, boolean hovered) {
		Identifier sprite = hovered ? RECIPE_BOOK_BTN_HIGHLIGHTED_SPRITE : RECIPE_BOOK_BTN_SPRITE;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, 20, 18);
	}

	public static void drawRecessedBox(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
		int ts = containerTextureSize();
		float s = ts / (float) VANILLA_TEXTURE_SIZE;

		if (w == 18 && h == 18) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
					x, y, scaleU(7.0F, s), scaleV(17.0F, s), 18, 18, ts, ts);
			return;
		}

		int innerW = Math.max(0, w - 2);
		int innerH = Math.max(0, h - 2);

		graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
				x,         y,         scaleU(7.0F,  s), scaleV(17.0F, s), 1, 1, ts, ts);
		graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
				x + w - 1, y,         scaleU(24.0F, s), scaleV(17.0F, s), 1, 1, ts, ts);
		graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
				x,         y + h - 1, scaleU(7.0F,  s), scaleV(34.0F, s), 1, 1, ts, ts);
		graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
				x + w - 1, y + h - 1, scaleU(24.0F, s), scaleV(34.0F, s), 1, 1, ts, ts);

		for (int cx = 0; cx < innerW; cx += 16) {
			int cw = Math.min(16, innerW - cx);
			graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
					x + 1 + cx, y,         scaleU(8.0F, s), scaleV(17.0F, s), cw, 1, ts, ts);
			graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
					x + 1 + cx, y + h - 1, scaleU(8.0F, s), scaleV(34.0F, s), cw, 1, ts, ts);
		}

		for (int cy = 0; cy < innerH; cy += 16) {
			int ch = Math.min(16, innerH - cy);
			graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
					x,         y + 1 + cy, scaleU(7.0F,  s), scaleV(18.0F, s), 1, ch, ts, ts);
			graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
					x + w - 1, y + 1 + cy, scaleU(24.0F, s), scaleV(18.0F, s), 1, ch, ts, ts);
			for (int cx = 0; cx < innerW; cx += 16) {
				int cw = Math.min(16, innerW - cx);
				graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_TEXTURE,
						x + 1 + cx, y + 1 + cy, scaleU(8.0F, s), scaleV(18.0F, s), cw, ch, ts, ts);
			}
		}
	}

	public static void drawRaisedButton(GuiGraphicsExtractor graphics, int x, int y, int w, int h, boolean hovered) {
		Identifier sprite = hovered ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h);
	}

	public static void drawToggleSwitch(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int w,
			int h,
			boolean on,
			boolean locked,
			boolean hovered
	) {
		int border = hovered ? 0xFFFFFFFF : 0xFF373737;
		int track = locked ? 0xFF5C2B2B : (on ? 0xFF3B8C3E : 0xFF555555);
		int knob = locked ? 0xFFAAAAAA : 0xFFF0F0F0;

		graphics.fill(x, y, x + w, y + h, border);
		graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, track);

		int knobSize = Math.max(2, h - 4);
		int knobX = locked ? (x + (w - knobSize) / 2) : (on ? x + w - knobSize - 2 : x + 2);
		graphics.fill(knobX, y + 2, knobX + knobSize, y + h - 2, knob);
	}

	public static void drawSlotHighlightBack(GuiGraphicsExtractor graphics, int itemX, int itemY) {graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_BACK_SPRITE, itemX - 4, itemY - 4, 24, 24);}
	public static void drawSlotHighlightFront(GuiGraphicsExtractor graphics, int itemX, int itemY) {graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_FRONT_SPRITE, itemX - 4, itemY - 4, 24, 24);}

	public static void drawSlotPlaceholder(GuiGraphicsExtractor graphics, Identifier sprite, int itemX, int itemY) {
		if (sprite != null)
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, itemX, itemY, 16, 16);
	}

	public static void drawSlotPlaceholderItem(GuiGraphicsExtractor graphics, ItemStack stack, int itemX, int itemY) {
		if (stack != null && !stack.isEmpty()) {
			graphics.item(stack, itemX, itemY);
			graphics.fill(itemX, itemY, itemX + 16, itemY + 16, 0x808B8B8B);
		}
	}

	public static void drawSlimScrollbar(
			GuiGraphicsExtractor graphics, int x, int y, int w, int h,
			int scrollOffset, int maxScroll, int visibleCount, int totalCount
	) {
		drawScrollbar(graphics, x, y, w, h, scrollOffset, maxScroll, visibleCount, totalCount, false);
	}

	public static void drawHorizontalSlimScrollbar(
			GuiGraphicsExtractor graphics, int x, int y, int w, int h,
			int scrollOffset, int maxScroll, int visibleWidth, int totalWidth
	) {
		drawScrollbar(graphics, x, y, w, h, scrollOffset, maxScroll, visibleWidth, totalWidth, true);
	}

	private static void drawScrollbar(
			GuiGraphicsExtractor graphics, int x, int y, int w, int h,
			int scrollOffset, int maxScroll, int visible, int total, boolean horizontal
	) {
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_BG_SPRITE, x, y, w, h);
		int length = horizontal ? w : h;
		int minThumb = horizontal ? 16 : 14;
		int thumbLen = maxScroll <= 0 ? length : Math.max(minThumb, length * visible / Math.max(1, total));
		int thumbOffset = maxScroll <= 0 ? 0 : (int) Math.round((double) (length - thumbLen) * scrollOffset / maxScroll);
		int tx = horizontal ? x + thumbOffset : x;
		int ty = horizontal ? y : y + thumbOffset;
		int tw = horizontal ? thumbLen : w;
		int th = horizontal ? h : thumbLen;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SCROLLER_SPRITE, tx, ty, tw, th);
	}

	public static void drawScaledText(
			GuiGraphicsExtractor graphics, Font font, String text,
			float x, float y, float scale, int color, boolean shadow
	) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		graphics.text(font, text, 0, 0, color, shadow);
		graphics.pose().popMatrix();
	}

	public static void drawScaledText(
			GuiGraphicsExtractor graphics, Font font, FormattedCharSequence text,
			float x, float y, float scale, int color, boolean shadow
	) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		graphics.text(font, text, 0, 0, color, shadow);
		graphics.pose().popMatrix();
	}

	public static void drawCenteredScaledText(
			GuiGraphicsExtractor graphics, Font font, String text,
			int cx, float y, float scale, int color, boolean shadow
	) {
		float x = cx - (font.width(text) * scale) / 2.0F;
		drawScaledText(graphics, font, text, x, y, scale, color, shadow);
	}

	public static void drawScaledItem(GuiGraphicsExtractor graphics, ItemStack stack, float x, float y, float scale) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(x, y);
		graphics.pose().scale(scale, scale);
		graphics.item(stack, 0, 0);
		graphics.pose().popMatrix();
	}

	private static final Identifier NODE_UNLOCKED_SPRITE = SkyGUI.id("node/unlocked");
	private static final Identifier NODE_IN_PROGRESS_SPRITE = SkyGUI.id("node/in_progress");
	private static final Identifier NODE_LOCKED_SPRITE = SkyGUI.id("node/locked");
	private static final Identifier NODE_HOVERED_SPRITE = SkyGUI.id("node/hovered");

	public static boolean hasGuiSprite(Identifier spriteId) {
		Minecraft mc = Minecraft.getInstance();
		if (mc == null) {
			return false;
		}
		Identifier texturePath = Identifier.fromNamespaceAndPath(
				spriteId.getNamespace(),
				"textures/gui/sprites/" + spriteId.getPath() + ".png"
		);
		return mc.getResourceManager().getResource(texturePath).isPresent();
	}

	public static boolean drawOptionalSprite(GuiGraphicsExtractor graphics, Identifier spriteId, int x, int y, int w, int h) {
		if (!hasGuiSprite(spriteId)) {
			return false;
		}
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, spriteId, x, y, w, h);
		return true;
	}

	public static void drawColoredNode(GuiGraphicsExtractor graphics, int bx, int by, int size, int state, boolean hovered) {
		Identifier sprite = switch (state) {
			case 0 -> NODE_UNLOCKED_SPRITE;
			case 1 -> NODE_IN_PROGRESS_SPRITE;
			default -> NODE_LOCKED_SPRITE;
		};
		if (drawOptionalSprite(graphics, sprite, bx, by, size, size)) {
			if (hovered && !drawOptionalSprite(graphics, NODE_HOVERED_SPRITE, bx, by, size, size)) {
				graphics.outline(bx, by, size, size, 0xFFFFFFFF);
			}
			return;
		}
		int border = hovered ? 0xFFFFFFFF : 0xFF1A1A1A;
		int fill;
		int highlight;
		switch (state) {
			case 0 -> {
				fill = 0xFF3B8C3E;
				highlight = 0xFF59B85C;
			}
			case 1 -> {
				fill = 0xFFD49B1A;
				highlight = 0xFFFFD147;
			}
			default -> {
				fill = 0xFF5C2B2B;
				highlight = 0xFF7A3B3B;
			}
		}
		graphics.fill(bx, by, bx + size, by + size, border);
		graphics.fill(bx + 1, by + 1, bx + size - 1, by + size - 1, fill);
		graphics.fill(bx + 1, by + 1, bx + size - 1, by + 2, highlight);
	}

	public static void drawSideTab(
			GuiGraphicsExtractor graphics,
			int x, int y, int w, int h,
			boolean leftSide,
			boolean selected,
			ItemStack icon
	) {
		Identifier sprite;
		if (leftSide) {
			sprite = selected ? TAB_SELECTED_SPRITE : TAB_SPRITE;
		} else {
			sprite = selected ? BUTTON_HIGHLIGHTED_SPRITE : BUTTON_SPRITE;
		}
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h);
		int iconX = x + (w - 16) / 2;
		int iconY = y + (h - 16) / 2;
		graphics.item(icon, iconX, iconY);
	}

	private static float scaleU(float vanillaU, float scale) {return vanillaU * scale;}
	private static float scaleV(float vanillaV, float scale) {return vanillaV * scale;}
}
