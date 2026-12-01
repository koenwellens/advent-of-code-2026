package aoc.shared.input;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Immutable text of one puzzle input.
 *
 * <p>The value passed to {@link #of(String)} is preserved exactly by {@link #raw()}.
 * Derived views do not trim lines and do not drop blank lines that {@link #lines()} reports.
 */
public record PuzzleInput(String raw) {

    public PuzzleInput {
        Objects.requireNonNull(raw, "raw");
    }

    /**
     * Returns an input that preserves {@code content} exactly.
     */
    public static PuzzleInput of(String content) {
        return new PuzzleInput(content);
    }

    /**
     * Splits the input into lines using {@link BufferedReader#readLine()} rules.
     *
     * <p>{@code \n}, {@code \r}, and {@code \r\n} are terminators and are not part of the
     * returned lines. A terminator at the end of the input does not create an extra line.
     * A blank line between terminators is preserved as an empty string. Leading and trailing
     * spaces stay on the line. The empty input has no lines.
     */
    public List<String> lines() {
        try (BufferedReader reader = new BufferedReader(new StringReader(raw))) {
            List<String> lines = new ArrayList<>();
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                lines.add(line);
            }
            return List.copyOf(lines);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read puzzle input lines", exception);
        }
    }

    /**
     * Returns paragraph blocks separated by empty lines.
     *
     * <p>An empty line has length zero. A line that contains spaces or tabs is content, not a
     * separator. Consecutive empty lines are one separator. Leading and trailing empty lines do
     * not produce blocks. Each block is its lines joined with {@code \n}. The empty input has no
     * blocks.
     */
    public List<String> blocks() {
        List<String> blocks = new ArrayList<>();
        List<String> current = new ArrayList<>();
        for (String line : lines()) {
            if (line.isEmpty()) {
                if (!current.isEmpty()) {
                    blocks.add(String.join("\n", current));
                    current = new ArrayList<>();
                }
            } else {
                current.add(line);
            }
        }
        if (!current.isEmpty()) {
            blocks.add(String.join("\n", current));
        }
        return List.copyOf(blocks);
    }

    /**
     * Parses one decimal {@code int} per line.
     *
     * <p>Each line is trimmed, then parsed with {@link Integer#valueOf(String)}. A blank line,
     * a non-numeric token, or a value outside the {@code int} range throws
     * {@link IllegalArgumentException}. A leading {@code +} or {@code -} is accepted. Grouping
     * separators and radix prefixes are not. The empty input parses as an empty list.
     */
    public List<Integer> ints() {
        return parseNumbers("integer", Integer::valueOf);
    }

    /**
     * Parses one decimal {@code long} per line.
     *
     * <p>The rules match {@link #ints()}, using {@link Long#valueOf(String)} and the {@code long}
     * range.
     */
    public List<Long> longs() {
        return parseNumbers("long", Long::valueOf);
    }

    private <T> List<T> parseNumbers(String type, Parser<T> parser) {
        List<String> lines = lines();
        List<T> values = new ArrayList<>(lines.size());
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            String text = line.trim();
            if (text.isEmpty()) {
                throw new IllegalArgumentException(
                        "Cannot parse " + type + "s: line " + (index + 1) + " is blank");
            }
            try {
                values.add(parser.parse(text));
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException(
                        "Cannot parse " + type + "s: line " + (index + 1) + " is not a " + type + ": \"" + line + "\"",
                        exception);
            }
        }
        return List.copyOf(values);
    }

    @FunctionalInterface
    private interface Parser<T> {
        T parse(String text);
    }
}
