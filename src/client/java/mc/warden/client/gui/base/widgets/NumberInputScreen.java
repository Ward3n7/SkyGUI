package mc.warden.client.gui.base.widgets;

import com.mojang.blaze3d.platform.InputConstants;
import mc.warden.client.gui.base.draw.GuiDrawer;
import mc.warden.client.data.MathEvaluator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;


public class NumberInputScreen extends Screen {
	private static final int PANEL_W = 218;
	private static final int PANEL_H_NUMERIC = 66;
	private static final int PANEL_H_TEXT = 44;
	private static final int PADDING = 7;
	private static final int INPUT_Y_OFFSET = 18;
	private static final int INPUT_HEIGHT = 18;
	private static final int BTN_Y_OFFSET = 41;
	private static final int BTN_HEIGHT = 18;
	private static final int BTN_GAP = 2;
	private static final int MAX_VISIBLE_BUTTONS = 6;
	private static final int TITLE_COLOR = 0xFF404040;
	private static final int BTN_TEXT_COLOR = 0xFFFFFFFF;
	private static final int RESULT_PREVIEW_COLOR = 0xFFAAAAAA;
	private static final int CLIPBOARD_TINT_COLOR = 0x3800D4FF;
	private static final int CLIPBOARD_BORDER_COLOR = 0xFF00D4FF;
	private static final int CLIPBOARD_TEXT_COLOR = 0xFF55FFFF;

	private static final List<String> PRESET_AMOUNTS = List.of("1", "64", "160", "512", "1024");
	private static final Pattern NUMBER_PATTERN = Pattern.compile("^[0-9]+(\\.[0-9]+)?[kmbKMB]?$");

	private final String prompt;
	private final Consumer<String> onSubmit;
	private final boolean numeric;

	private int panelX;
	private int panelY;
	private EditBox inputBox;
	private boolean submitted = false;

	public NumberInputScreen(String prompt, Consumer<String> onSubmit) {
		this(prompt, onSubmit, true);
	}

	private NumberInputScreen(String prompt, Consumer<String> onSubmit, boolean numeric) {
		super(Component.literal(prompt == null || prompt.isBlank() ? (numeric ? "Enter Amount" : "Enter Search") : prompt));
		this.prompt = this.title.getString();
		this.onSubmit = onSubmit;
		this.numeric = numeric;
	}

	public static NumberInputScreen textSearch(String prompt, Consumer<String> onSubmit) {
		return new NumberInputScreen(prompt, onSubmit, false);
	}

	@Override
	protected void init() {
		int panelH = this.numeric ? PANEL_H_NUMERIC : PANEL_H_TEXT;
		this.panelX = (this.width - PANEL_W) / 2;
		this.panelY = (this.height - panelH) / 2;

		String prev = this.inputBox != null ? this.inputBox.getValue() : "";
		this.inputBox = new EditBox(
				this.font,
				this.panelX + PADDING,
				this.panelY + INPUT_Y_OFFSET,
				PANEL_W - PADDING * 2,
				INPUT_HEIGHT,
				Component.literal(this.numeric ? "Amount..." : "Search...")
		);
		this.inputBox.setHint(Component.literal(this.numeric ? "Enter amount or equation..." : "Enter search..."));
		this.inputBox.setMaxLength(32);
		this.inputBox.setValue(prev);
		this.inputBox.setFocused(true);
		this.addRenderableWidget(this.inputBox);
		this.setFocused(this.inputBox);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		this.extractTransparentBackground(graphics);

		GuiDrawer.drawPanelBackground(graphics, this.panelX, this.panelY, PANEL_W, this.numeric ? PANEL_H_NUMERIC : PANEL_H_TEXT);
		graphics.text(this.font, this.prompt, this.panelX + PADDING + 1, this.panelY + 6, TITLE_COLOR, false);

		if (this.inputBox != null) {
			this.inputBox.extractWidgetRenderState(graphics, mouseX, mouseY, delta);
			if (this.numeric) {
				renderEquationPreview(graphics);
			}
		}

		if (this.numeric) {
			renderAmountButtons(graphics, mouseX, mouseY);
		}
	}

	private void renderEquationPreview(GuiGraphicsExtractor graphics) {
		String raw = this.inputBox.getValue();
		if (!MathEvaluator.hasOperator(raw)) {
			return;
		}
		String result = MathEvaluator.evaluate(raw);
		if (result == null) {
			return;
		}
		String preview = "= " + result;
		int maxW = (PANEL_W - PADDING * 2) / 2;
		String clipped = this.font.plainSubstrByWidth(preview, maxW);
		int textX = this.panelX + PANEL_W - PADDING - 4 - this.font.width(clipped);
		int textY = this.panelY + INPUT_Y_OFFSET + (INPUT_HEIGHT - this.font.lineHeight) / 2;
		graphics.text(this.font, clipped, textX, textY, RESULT_PREVIEW_COLOR, true);
	}

	private void renderAmountButtons(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		List<ButtonEntry> buttons = buildButtons();
		int btnY = this.panelY + BTN_Y_OFFSET;
		int btnW = buttonWidth();
		String hoveredTooltip = null;

		for (int i = 0; i < buttons.size(); i++) {
			ButtonEntry entry = buttons.get(i);
			int bx = buttonX(i);
			boolean hovered = isInside(mouseX, mouseY, bx, btnY, btnW, BTN_HEIGHT);
			GuiDrawer.drawRaisedButton(graphics, bx, btnY, btnW, BTN_HEIGHT, hovered);

			if (entry.isClipboard()) {
				graphics.fill(bx + 1, btnY + 1, bx + btnW - 1, btnY + BTN_HEIGHT - 1, CLIPBOARD_TINT_COLOR);
				graphics.outline(bx, btnY, btnW, BTN_HEIGHT, CLIPBOARD_BORDER_COLOR);
			}

			String text = this.font.plainSubstrByWidth(entry.label(), btnW - 4);
			int textX = bx + (btnW - this.font.width(text)) / 2;
			int textY = btnY + (BTN_HEIGHT - this.font.lineHeight) / 2;
			int textColor = entry.isClipboard() ? CLIPBOARD_TEXT_COLOR : BTN_TEXT_COLOR;
			graphics.text(this.font, text, textX, textY, textColor, true);

			if (hovered && entry.tooltip() != null) {
				hoveredTooltip = entry.tooltip();
			}
		}

		if (hoveredTooltip != null) {
			graphics.setTooltipForNextFrame(this.font, Component.literal(hoveredTooltip), mouseX, mouseY);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();

		if (this.inputBox != null && this.inputBox.isMouseOver(mx, my)) {
			this.inputBox.setFocused(true);
			this.setFocused(this.inputBox);
			return this.inputBox.mouseClicked(event, doubleClick);
		}

		if (this.numeric && event.button() == 0) {
			List<ButtonEntry> buttons = buildButtons();
			int btnY = this.panelY + BTN_Y_OFFSET;
			int btnW = buttonWidth();
			for (int i = 0; i < buttons.size(); i++) {
				int bx = buttonX(i);
				if (isInside(mx, my, bx, btnY, btnW, BTN_HEIGHT)) {
					playClickSound();
					submit(buttons.get(i).value());
					return true;
				}
			}
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == InputConstants.KEY_ESCAPE) {
			onClose();
			return true;
		}
		if ((event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER)
				&& this.inputBox != null) {
			String raw = this.inputBox.getValue().trim();
			if (!raw.isEmpty()) {
				String evaluated = this.numeric && MathEvaluator.hasOperator(raw) ? MathEvaluator.evaluate(raw) : null;
				submit(evaluated != null ? evaluated : raw);
			}
			return true;
		}
		if (this.inputBox != null && this.inputBox.isFocused()) {
			this.inputBox.keyPressed(event);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		if (!this.submitted) {
			this.submitted = true;
			this.onSubmit.accept("");
		}
		if (this.minecraft != null) {
			this.minecraft.gui.setScreen(null);
		}
	}

	private void submit(String value) {
		if (this.submitted) {
			return;
		}
		this.submitted = true;
		this.onSubmit.accept(value);
		if (this.minecraft != null) {
			this.minecraft.gui.setScreen(null);
		}
	}

	private List<ButtonEntry> buildButtons() {
		List<ButtonEntry> list = new ArrayList<>(MAX_VISIBLE_BUTTONS);
		for (String preset : PRESET_AMOUNTS) {
			list.add(new ButtonEntry(preset, preset, null, false));
		}
		String clipboardNumber = readClipboardNumber();
		if (clipboardNumber != null) {
			list.add(new ButtonEntry(clipboardNumber, clipboardNumber, "Clipboard: " + clipboardNumber, true));
		}
		return list;
	}

	private static String readClipboardNumber() {
		Minecraft mc = Minecraft.getInstance();
		if (mc == null || mc.keyboardHandler == null) {
			return null;
		}
		String raw = mc.keyboardHandler.getClipboard();
		if (raw == null) {
			return null;
		}
		String cleaned = raw.trim().replace(",", "");
		if (cleaned.isEmpty() || cleaned.length() > 15) {
			return null;
		}
		return NUMBER_PATTERN.matcher(cleaned).matches() ? cleaned : null;
	}

	private int buttonWidth() {
		int available = PANEL_W - PADDING * 2 - BTN_GAP * (MAX_VISIBLE_BUTTONS - 1);
		return available / MAX_VISIBLE_BUTTONS;
	}

	private int buttonX(int index) {
		return this.panelX + PADDING + index * (buttonWidth() + BTN_GAP);
	}

	private void playClickSound() {
		if (this.minecraft != null) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
		}
	}

	private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private record ButtonEntry(String label, String value, String tooltip, boolean isClipboard) {}
}
