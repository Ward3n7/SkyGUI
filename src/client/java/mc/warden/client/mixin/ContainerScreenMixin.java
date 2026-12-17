package mc.warden.client.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import mc.warden.client.gui.base.screens.BaseScreen;
import mc.warden.client.gui.base.screens.ChestGridScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ContainerScreen.class)
public abstract class ContainerScreenMixin {
	@Redirect(
			method = "extractBackground",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"
			)
	)
	private void skygui$skipVanillaChestBackground(
			GuiGraphicsExtractor graphics,
			RenderPipeline pipeline,
			Identifier sprite,
			int x,
			int y,
			float u,
			float v,
			int width,
			int height,
			int textureWidth,
			int textureHeight
	) {
		if ((Object) this instanceof BaseScreen || (Object) this instanceof ChestGridScreen) {
			return;
		}
		graphics.blit(pipeline, sprite, x, y, u, v, width, height, textureWidth, textureHeight);
	}
}
