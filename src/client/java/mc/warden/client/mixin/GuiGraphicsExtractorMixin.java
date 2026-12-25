package mc.warden.client.mixin;

import mc.warden.client.gui.core.SkyGuiScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = GuiGraphicsExtractor.class, priority = 2000)
public abstract class GuiGraphicsExtractorMixin {
	@ModifyVariable(
			method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",
			at = @At("HEAD"),
			argsOnly = true,
			ordinal = 0
	)
	private int skygui$pinItemX(int x) {
		return SkyGuiScreen.adjustSlotRenderX((GuiGraphicsExtractor) (Object) this, x);
	}

	@ModifyVariable(
			method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",
			at = @At("HEAD"),
			argsOnly = true,
			ordinal = 1
	)
	private int skygui$pinItemY(int y) {
		return SkyGuiScreen.adjustSlotRenderY((GuiGraphicsExtractor) (Object) this, y);
	}

	@ModifyVariable(
			method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
			at = @At("HEAD"),
			argsOnly = true,
			ordinal = 0
	)
	private int skygui$pinDecorationsX(int x) {
		return SkyGuiScreen.adjustSlotRenderX((GuiGraphicsExtractor) (Object) this, x);
	}

	@ModifyVariable(
			method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
			at = @At("HEAD"),
			argsOnly = true,
			ordinal = 1
	)
	private int skygui$pinDecorationsY(int y) {
		return SkyGuiScreen.adjustSlotRenderY((GuiGraphicsExtractor) (Object) this, y);
	}
}
