package mc.warden;

import mc.warden.client.data.MathEvaluator;
import mc.warden.client.data.MenuTextParsers;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MenuTextParsersTest {
	@Test
	void parsesRomanNumerals() {
		assertEquals(1, MenuTextParsers.parseRoman("I"));
		assertEquals(4, MenuTextParsers.parseRoman("IV"));
		assertEquals(9, MenuTextParsers.parseRoman("IX"));
		assertEquals(12, MenuTextParsers.parseRoman("XII"));
		assertEquals(50, MenuTextParsers.parseRoman("L"));
		assertEquals(60, MenuTextParsers.parseRoman("LX"));
		assertEquals(0, MenuTextParsers.parseRoman("INVALID"));
		assertEquals(0, MenuTextParsers.parseRoman(""));
		assertEquals(0, MenuTextParsers.parseRoman(null));
	}

	@Test
	void extractsSkillAndCollectionLevels() {
		assertEquals(12, MenuTextParsers.extractLevel("Combat XII"));
		assertEquals(60, MenuTextParsers.extractLevel("Mining 60"));
		assertEquals(1, MenuTextParsers.extractLevel("Diamond Collection I"));
		assertEquals(0, MenuTextParsers.extractLevel("No Level Here"));
		assertEquals(0, MenuTextParsers.extractLevel(""));
		assertEquals(0, MenuTextParsers.extractLevel(null));
	}

	@Test
	void stripsPetLevelPrefix() {
		assertEquals("Golden Dragon", MenuTextParsers.stripLevelPrefix("[Lvl 200] Golden Dragon"));
		assertEquals("Ender Dragon", MenuTextParsers.stripLevelPrefix("  [Lvl 100] Ender Dragon  "));
		assertEquals("Wolf", MenuTextParsers.stripLevelPrefix("Wolf"));
		assertEquals("", MenuTextParsers.stripLevelPrefix(null));
	}

	@Test
	void parsesLorePercentages() {
		assertEquals(0.425F, MenuTextParsers.parsePercent(List.of("Progress: 42.5%")), 0.001F);
		assertEquals(1.0F, MenuTextParsers.parsePercent(List.of("Maxed out!", "100% complete")), 0.001F);
		assertEquals(1.0F, MenuTextParsers.parsePercent(List.of("150%")), 0.001F);
		assertEquals(-1.0F, MenuTextParsers.parsePercent(List.of("No percent here")), 0.001F);
		assertEquals(-1.0F, MenuTextParsers.parsePercent(List.of()), 0.001F);
		assertEquals(-1.0F, MenuTextParsers.parsePercent(null), 0.001F);
	}

	@Test
	void parsesBrewingTimersAndForgeDurations() {
		assertEquals("14s", MenuTextParsers.findTimerToken("Time left: 14s"));
		assertEquals("12.5s", MenuTextParsers.findTimerToken("Brewing 12.5s"));
		assertEquals("2m 30s", MenuTextParsers.findTimerToken("Remaining: 2m 30s"));
		assertEquals("03:45", MenuTextParsers.findTimerToken("ETA 03:45"));
		assertNull(MenuTextParsers.findTimerToken("Idle"));

		assertEquals(90061L, MenuTextParsers.parseDurationSeconds("1d 1h 1m 1s"));
		assertEquals(3600L, MenuTextParsers.parseDurationSeconds("60m"));
		assertEquals(45L, MenuTextParsers.parseDurationSeconds("45s"));
		assertEquals(-1L, MenuTextParsers.parseDurationSeconds("Ready!"));
	}

	@Test
	void cleansLoadoutNamesAndKeys() {
		assertEquals("Mining Setup", MenuTextParsers.cleanLoadoutName("Loadout: Mining Setup (Equipped)"));
		assertEquals("Dungeon Tank", MenuTextParsers.cleanLoadoutName("Dungeon Tank (Selected)"));
		assertEquals("mining_setup", MenuTextParsers.sanitizeKey("Loadout: Mining Setup (Active)"));
		assertEquals("loadout", MenuTextParsers.sanitizeKey("!!!"));
	}

	@Test
	void evaluatesMathExpressions() {
		assertEquals("128", MathEvaluator.evaluate("64 * 2"));
		assertEquals("1500000", MathEvaluator.evaluate("1m + 500k"));
		assertEquals("12.5", MathEvaluator.evaluate("25 / 2"));
		assertNull(MathEvaluator.evaluate("10 / 0"));
		assertNull(MathEvaluator.evaluate("not math"));
		assertTrue(MathEvaluator.hasOperator("10+5"));
		assertFalse(MathEvaluator.hasOperator("64"));
	}
}
