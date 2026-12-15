package mc.warden.client.data;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Java does have this but this class is faster compared to the built-in features.
 * instead of sending the equation this class just gives the number back so it's done in client side instead of the server side.
 */
public final class MathEvaluator {
	private final String input;
	private int pos = 0;

	private MathEvaluator(String input) {
		this.input = input;
	}

	public static String evaluate(String raw) {
		if (raw == null || raw.isBlank()) {
			return null;
		}
		String cleaned = raw.replace(",", "").replaceAll("\\s+", "");
		if (cleaned.isEmpty()) {
			return null;
		}
		try {
			MathEvaluator parser = new MathEvaluator(cleaned);
			double value = parser.parseExpression();
			if (parser.pos != cleaned.length() || Double.isNaN(value) || Double.isInfinite(value)) {
				return null;
			}
			return formatNumber(value);
		} catch (RuntimeException e) {
			return null;
		}
	}

	public static boolean hasOperator(String raw) {
		if (raw == null) return false;
		for (int i = 0; i < raw.length(); i++) {
			char c = raw.charAt(i);
			if (c == '+' || c == '-' || c == '*' || c == '/' || c == '(' || c == ')') {
				return true;
			}
		}
		return false;
	}

	private static String formatNumber(double value) {
		BigDecimal bd = BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros();
		if (bd.compareTo(BigDecimal.ZERO) == 0) {
			return "0";
		}
		return bd.toPlainString();
	}

	private double parseExpression() {
		double x = parseTerm();
		while (this.pos < this.input.length()) {
			char op = this.input.charAt(this.pos);
			if (op == '+') {
				this.pos++;
				x += parseTerm();
			} else if (op == '-') {
				this.pos++;
				x -= parseTerm();
			} else {
				break;
			}
		}
		return x;
	}

	private double parseTerm() {
		double x = parseFactor();
		while (this.pos < this.input.length()) {
			char op = this.input.charAt(this.pos);
			if (op == '*') {
				this.pos++;
				x *= parseFactor();
			} else if (op == '/') {
				this.pos++;
				double denom = parseFactor();
				if (denom == 0.0) {
					throw new ArithmeticException("Division by zero");
				}
				x /= denom;
			} else {
				break;
			}
		}
		return x;
	}

	private double parseFactor() {
		if (this.pos < this.input.length()) {
			char c = this.input.charAt(this.pos);
			if (c == '+') {
				this.pos++;
				return parseFactor();
			}
			if (c == '-') {
				this.pos++;
				return -parseFactor();
			}
			if (c == '(') {
				this.pos++;
				double x = parseExpression();
				if (this.pos >= this.input.length() || this.input.charAt(this.pos) != ')') {
					throw new IllegalArgumentException("Missing ')'");
				}
				this.pos++;
				return applySuffix(x);
			}
		}
		return parseNumber();
	}

	private double parseNumber() {
		int start = this.pos;
		boolean seenDigit = false;
		boolean seenDot = false;
		while (this.pos < this.input.length()) {
			char c = this.input.charAt(this.pos);
			if (c >= '0' && c <= '9') {
				seenDigit = true;
				this.pos++;
			} else if (c == '.' && !seenDot) {
				seenDot = true;
				this.pos++;
			} else {
				break;
			}
		}
		if (!seenDigit) {
			throw new IllegalArgumentException("Expected number at " + start);
		}
		double value = Double.parseDouble(this.input.substring(start, this.pos));
		return applySuffix(value);
	}

	private double applySuffix(double value) {
		if (this.pos >= this.input.length()) {
			return value;
		}
		char suffix = Character.toLowerCase(this.input.charAt(this.pos));
		return switch (suffix) {
			case 'k' -> {
				this.pos++;
				yield value * 1_000.0;
			}
			case 'm' -> {
				this.pos++;
				yield value * 1_000_000.0;
			}
			case 'b' -> {
				this.pos++;
				yield value * 1_000_000_000.0;
			}
			default -> value;
		};
	}
}
