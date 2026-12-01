package aoc.shared.input;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

class PuzzleInputTest {

    @Test
    void preservesRawInputExactly() {
        String raw = "  a  \r\n\tb\n\n";

        PuzzleInput input = PuzzleInput.of(raw);

        assertThat(input.raw()).isEqualTo(raw);
        assertThat(input).isEqualTo(PuzzleInput.of(raw));
        assertThat(input).isNotEqualTo(PuzzleInput.of("  a  \r\n\tb\n\n "));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "\n",
            "\r",
            "\r\n",
            "a",
            "a\n",
            "a\r\n",
            "a\n\n",
            "a\r\n\r\n",
            "a\nb",
            "a\r\nb",
            "a\rb",
            "\n\n",
            "a\n\nb",
            "a\n \nb",
            "  a  \r\n\tb\n",
            "a\n\rb",
            "a\n\r"
    })
    void linesMatchBufferedReader(String raw) throws IOException {
        assertThat(PuzzleInput.of(raw).lines()).isEqualTo(bufferedLines(raw));
    }

    @Test
    void keepsMeaningfulWhitespaceAndEmptyLines() {
        PuzzleInput input = PuzzleInput.of("  a  \n\n\tb\r\n");

        assertThat(input.lines()).containsExactly("  a  ", "", "\tb");
    }

    @Test
    void emptyInputHasNoLines() {
        assertThat(PuzzleInput.of("").lines()).isEmpty();
    }

    @Test
    void blocksSplitOnEmptyLinesAndKeepWhitespace() {
        assertThat(PuzzleInput.of("1\n2\n\n3\n\n\n4\n5\n").blocks())
                .containsExactly("1\n2", "3", "4\n5");
        assertThat(PuzzleInput.of(" a \n \nb").blocks())
                .containsExactly(" a \n \nb");
        assertThat(PuzzleInput.of("\n\nonly\n\n").blocks())
                .containsExactly("only");
        assertThat(PuzzleInput.of("").blocks()).isEmpty();
        assertThat(PuzzleInput.of("\n").blocks()).isEmpty();
    }

    @Test
    void parsesIntsAndLongs() {
        PuzzleInput input = PuzzleInput.of(" 1\r\n+2\n-3 \n");

        assertThat(input.ints()).containsExactly(1, 2, -3);
        assertThat(input.longs()).containsExactly(1L, 2L, -3L);
        assertThat(PuzzleInput.of("").ints()).isEmpty();
        assertThat(PuzzleInput.of("").longs()).isEmpty();
    }

    @Test
    void rejectsInvalidNumbers() {
        assertThatThrownBy(() -> PuzzleInput.of("1\nnope\n").ints())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("line 2")
                .hasMessageContaining("nope");
        assertThatThrownBy(() -> PuzzleInput.of("1\n   \n").longs())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("line 2")
                .hasMessageContaining("blank");

        String tooWide = Long.toString((long) Integer.MAX_VALUE + 1);
        assertThat(PuzzleInput.of(tooWide).longs()).containsExactly((long) Integer.MAX_VALUE + 1);
        assertThatThrownBy(() -> PuzzleInput.of(tooWide).ints())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("line 1");
    }

    @Test
    void derivedCollectionsAreImmutable() {
        PuzzleInput input = PuzzleInput.of("1\n\n2\n");
        PuzzleInput numbers = PuzzleInput.of("1\n2\n");

        assertThatThrownBy(() -> input.lines().add("x"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> input.blocks().add("x"))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> numbers.ints().add(1))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> numbers.longs().add(1L))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void rejectsNullContent() {
        assertThatThrownBy(() -> PuzzleInput.of(null))
                .isInstanceOf(NullPointerException.class);
    }

    private static List<String> bufferedLines(String raw) throws IOException {
        try (BufferedReader reader = new BufferedReader(new StringReader(raw))) {
            List<String> lines = new ArrayList<>();
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                lines.add(line);
            }
            return lines;
        }
    }
}
