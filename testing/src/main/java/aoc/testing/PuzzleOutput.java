package aoc.testing;

import java.math.BigInteger;
import java.util.Objects;

/**
 * Expected answer loaded from a test resource.
 *
 * <p>{@link #raw()} is the resource text exactly as it was read.
 * {@link #asString()} removes one trailing line ending when the text ends in {@code \r\n},
 * {@code \n}, or {@code \r}. No other characters are removed, and every remaining line ending
 * stays as it appeared in the resource. A file whose only character is a line ending therefore
 * has an empty textual answer, while {@link #raw()} still contains that ending.
 *
 * <p>Numeric conversions trim the textual answer, accept one leading {@code +}, and parse a
 * decimal integer. They reject blank text, decimals, and surrounding words.
 */
public record PuzzleOutput(String raw) {

    public PuzzleOutput {
        Objects.requireNonNull(raw, "raw");
    }

    /**
     * Returns an expected answer that preserves {@code content} exactly.
     */
    public static PuzzleOutput of(String content) {
        return new PuzzleOutput(content);
    }

    /**
     * Returns the textual answer with one trailing line ending removed.
     */
    public String asString() {
        if (raw.endsWith("\r\n")) {
            return raw.substring(0, raw.length() - 2);
        }
        if (raw.endsWith("\n") || raw.endsWith("\r")) {
            return raw.substring(0, raw.length() - 1);
        }
        return raw;
    }

    /**
     * Parses {@link #asString()} as a decimal {@code int}.
     */
    public int asInt() {
        return parse("an int", Integer::parseInt);
    }

    /**
     * Parses {@link #asString()} as a decimal {@code long}.
     */
    public long asLong() {
        return parse("a long", Long::parseLong);
    }

    /**
     * Parses {@link #asString()} as a decimal {@link BigInteger}.
     */
    public BigInteger asBigInteger() {
        return parse("a BigInteger", BigInteger::new);
    }

    private <T> T parse(String type, Parser<T> parser) {
        String text = numericText();
        try {
            return parser.parse(text);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Expected output is not " + type + ": \"" + text + "\"", exception);
        }
    }

    private String numericText() {
        String text = asString().trim();
        if (text.startsWith("+")) {
            return text.substring(1);
        }
        return text;
    }

    @FunctionalInterface
    private interface Parser<T> {
        T parse(String text);
    }
}
