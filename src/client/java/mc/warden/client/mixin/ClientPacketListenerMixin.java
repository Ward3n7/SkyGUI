package mc.warden.client.mixin;

import mc.warden.client.data.ProfileSyncManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin extends ClientCommonPacketListenerImpl {
	protected ClientPacketListenerMixin(Minecraft minecraft, Connection connection, CommonListenerCookie cookie) {
		super(minecraft, connection, cookie);
	}

	@Inject(method = "handleOpenScreen", at = @At("HEAD"), cancellable = true)
	private void skygui$interceptSilentOpenScreen(ClientboundOpenScreenPacket packet, CallbackInfo ci) {
		if (ProfileSyncManager.onOpenScreen(packet)) {
			ci.cancel();
		}
	}

	@Inject(method = "handleContainerContent", at = @At("HEAD"), cancellable = true)
	private void skygui$interceptSilentContainerContent(ClientboundContainerSetContentPacket packet, CallbackInfo ci) {
		if (ProfileSyncManager.onContainerContent(this.minecraft, packet)) {
			ci.cancel();
		}
	}
}
