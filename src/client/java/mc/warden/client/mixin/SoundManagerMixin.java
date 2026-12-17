package mc.warden.client.mixin;

import mc.warden.client.gui.base.screens.templates.TieredPerkTreeScreen;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundManager.class)
public class SoundManagerMixin {
	@Inject(method = "play", at = @At("HEAD"), cancellable = true)
	private void skygui$suppressScrollButtonClick(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		if (TieredPerkTreeScreen.shouldSuppressButtonClick(sound)) {
			cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
		}
	}
}
