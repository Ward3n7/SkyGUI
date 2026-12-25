package mc.warden;

import mc.warden.client.data.MathEvaluator;
import mc.warden.client.data.MenuTextParsers;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MenuTextParsersFuzzTest {
	private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789%.:+-*/()[]{}!@#$_ \t\n§";

	@Test
	void parsersSurviveEdgeAndNullInputs() {
		List<String> hostile = List.of(
				"", " ", "\n\t", "%", "%%%", ".%", "99999999999999999999999999d",
				"[Lvl ", "[Lvl ]", "[Lvl abc] ]", "IIIIIIIIIIIIIIIIIIIIII",
				"1d 9999999999999999999999h", "NaN%", "Infinity%", "-50%",
				"(((())))", "+++++", "1/0", "§6§lTest §a12.3%", "a:b:c"
		);
		for (String input : hostile) {
			assertDoesNotThrow(() -> MenuTextParsers.parseRoman(input));
			assertDoesNotThrow(() -> MenuTextParsers.extractLevel(input));
			assertDoesNotThrow(() -> MenuTextParsers.stripLevelPrefix(input));
			assertDoesNotThrow(() -> MenuTextParsers.findTimerToken(input));
			assertDoesNotThrow(() -> MenuTextParsers.parseDurationSeconds(input));
			assertDoesNotThrow(() -> MenuTextParsers.cleanLoadoutName(input));
			assertDoesNotThrow(() -> MenuTextParsers.sanitizeKey(input));
			assertDoesNotThrow(() -> MathEvaluator.evaluate(input));
			assertDoesNotThrow(() -> MathEvaluator.hasOperator(input));
			float pct = MenuTextParsers.parsePercent(List.of(input));
			assertTrue(pct == -1.0F || (pct >= 0.0F && pct <= 1.0F), "Out-of-range percent for: " + input);
		}
		assertDoesNotThrow(() -> MenuTextParsers.parsePercent(null));
		List<String> withNull = new ArrayList<>();
		withNull.add(null);
		withNull.add("50%");
		assertEquals(0.5F, MenuTextParsers.parsePercent(withNull), 0.001F);
	}

	@Test
	void parsersSurviveRandomFuzzStrings() {
		Random rng = new Random(42L);
		for (int i = 0; i < 1000; i++) {
			String s = randomString(rng, rng.nextInt(40));
			assertDoesNotThrow(() -> {
				MenuTextParsers.parseRoman(s);
				MenuTextParsers.extractLevel(s);
				MenuTextParsers.stripLevelPrefix(s);
				MenuTextParsers.findTimerToken(s);
				MenuTextParsers.parseDurationSeconds(s);
				MenuTextParsers.cleanLoadoutName(s);
				MenuTextParsers.sanitizeKey(s);
				MathEvaluator.evaluate(s);
				MathEvaluator.hasOperator(s);
				float pct = MenuTextParsers.parsePercent(List.of(s));
				if (pct != -1.0F && (pct < 0.0F || pct > 1.0F)) {
					throw new AssertionError("Invalid percent " + pct + " for " + s);
				}
			});
		}
	}

	private static String randomString(Random rng, int len) {
		StringBuilder sb = new StringBuilder(len);
		for (int i = 0; i < len; i++) {
			sb.append(ALPHABET.charAt(rng.nextInt(ALPHABET.length())));
		}
		return sb.toString();
	}
}
