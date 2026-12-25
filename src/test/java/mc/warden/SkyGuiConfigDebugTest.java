package mc.warden;

import mc.warden.client.config.SkyGuiConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkyGuiConfigDebugTest {
	@Test
	void debugModeDefaultsFalseAndTogglesCleanly() {
		boolean original = SkyGuiConfig.isDebugMode();
		try {
			assertFalse(original);
			assertTrue(SkyGuiConfig.toggleDebugMode());
			assertTrue(SkyGuiConfig.isDebugMode());
			assertFalse(SkyGuiConfig.toggleDebugMode());
			assertFalse(SkyGuiConfig.isDebugMode());
			assertTrue(SkyGuiConfig.setDebugMode(true));
			assertTrue(SkyGuiConfig.isDebugMode());
			assertFalse(SkyGuiConfig.setDebugMode(false));
		} finally {
			SkyGuiConfig.setDebugMode(original);
		}
	}
}
