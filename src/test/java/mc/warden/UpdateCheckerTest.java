package mc.warden;

import mc.warden.client.data.UpdateChecker;
import mc.warden.client.data.UpdateChecker.ReleaseInfo;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UpdateCheckerTest {
	@Test
	void detectsNewerVersionsAcrossFormatsAndPrereleases() {
		assertTrue(UpdateChecker.isNewerVersion("0.0.4", "0.0.5"));
		assertTrue(UpdateChecker.isNewerVersion("0.0.4", "v0.0.5"));
		assertTrue(UpdateChecker.isNewerVersion("0.0.4", "SkyGUI-v0.1.0"));
		assertTrue(UpdateChecker.isNewerVersion("0.0.9", "0.0.10"));
		assertTrue(UpdateChecker.isNewerVersion("0.0.5-beta.1", "0.0.5"));

		assertFalse(UpdateChecker.isNewerVersion("0.0.4", "0.0.4"));
		assertFalse(UpdateChecker.isNewerVersion("0.0.4", "v0.0.4"));
		assertFalse(UpdateChecker.isNewerVersion("0.0.5", "0.0.4"));
		assertFalse(UpdateChecker.isNewerVersion("0.0.5", "0.0.5-rc1"));
		assertFalse(UpdateChecker.isNewerVersion("0.0.4", ""));
	}

	@Test
	void parsesLatestGithubReleaseAndSkipsDraftOrPrerelease() {
		String valid = """
				{
				  "tag_name": "v0.0.5",
				  "draft": false,
				  "prerelease": false,
				  "html_url": "https://github.com/Ward3n7/SkyGUI/releases/tag/v0.0.5"
				}
				""";
		Optional<ReleaseInfo> parsed = UpdateChecker.parseLatestRelease(valid);
		assertTrue(parsed.isPresent());
		assertEquals("0.0.5", parsed.get().version());
		assertEquals("https://github.com/Ward3n7/SkyGUI/releases/tag/v0.0.5", parsed.get().htmlUrl());

		String prerelease = """
				{
				  "tag_name": "v0.0.6-rc1",
				  "draft": false,
				  "prerelease": true,
				  "html_url": "https://github.com/Ward3n7/SkyGUI/releases/tag/v0.0.6-rc1"
				}
				""";
		assertTrue(UpdateChecker.parseLatestRelease(prerelease).isEmpty());
		assertTrue(UpdateChecker.parseLatestRelease("{}").isEmpty());
		assertTrue(UpdateChecker.parseLatestRelease("not json").isEmpty());
	}

	@Test
	void identifiesHypixelServerAddressesSafely() {
		assertTrue(UpdateChecker.isHypixelAddress("mc.hypixel.net"));
		assertTrue(UpdateChecker.isHypixelAddress("MC.HYPIXEL.NET:25565"));
		assertTrue(UpdateChecker.isHypixelAddress("hypixel.net"));
		assertTrue(UpdateChecker.isHypixelAddress("alpha.hypixel.net."));

		assertFalse(UpdateChecker.isHypixelAddress("not-hypixel.net"));
		assertFalse(UpdateChecker.isHypixelAddress("localhost:25565"));
		assertFalse(UpdateChecker.isHypixelAddress(""));
		assertFalse(UpdateChecker.isHypixelAddress(null));
	}
}
