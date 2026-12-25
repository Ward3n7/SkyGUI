package mc.warden.client.mixin;

import mc.warden.client.gui.core.SignSearchBridge;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
public class AbstractSignEditScreenMixin {
	@Inject(method = "removed", at = @At("HEAD"), cancellable = true)
	private void skygui$suppressRemovedPacket(CallbackInfo ci) {
		if (SignSearchBridge.consumeSuppressRemoved()) {
			ci.cancel();
		}
	}
}
