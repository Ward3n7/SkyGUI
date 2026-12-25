package mc.warden.client.gui.core;

import net.minecraft.client.resources.sounds.SoundInstance;

public final class SoundSuppressor {
	private static volatile long suppressClickUntilMs = 0L;

	private SoundSuppressor() {}

	public static void suppressNextClick(long durationMs) {
		suppressClickUntilMs = System.currentTimeMillis() + Math.max(0L, durationMs);
	}

	public static boolean shouldSuppress(SoundInstance sound) {
		if (sound == null || System.currentTimeMillis() >= suppressClickUntilMs) {
			return false;
		}
		String path = sound.getIdentifier().getPath();
		if (path.contains("click") || path.contains("button")) {
			suppressClickUntilMs = 0L;
			return true;
		}
		return false;
	}
}
