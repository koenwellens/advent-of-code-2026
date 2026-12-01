package aoc.testing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class PuzzleOutputTest {

    @Test
    void preservesRawOutputExactly() {
        String raw = "  hello  \r\nworld\r\n";

        PuzzleOutput output = PuzzleOutput.of(raw);

        assertThat(output.raw()).isEqualTo(raw);
        assertThat(output).isEqualTo(PuzzleOutput.of(raw));
    }

    @Test
    void removesOneTrailingLineEndingOnly() {
        assertThat(PuzzleOutput.of("42").asString()).isEqualTo("42");
        assertThat(PuzzleOutput.of("42\n").asString()).isEqualTo("42");
        assertThat(PuzzleOutput.of("42\r\n").asString()).isEqualTo("42");
        assertThat(PuzzleOutput.of("42\r").asString()).isEqualTo("42");
        assertThat(PuzzleOutput.of("hello\nworld\n").asString()).isEqualTo("hello\nworld");
        assertThat(PuzzleOutput.of("hello\r\nworld\r\n").asString()).isEqualTo("hello\r\nworld");
        assertThat(PuzzleOutput.of("hello\n\n").asString()).isEqualTo("hello\n");
        assertThat(PuzzleOutput.of("  hello  \n").asString()).isEqualTo("  hello  ");
        assertThat(PuzzleOutput.of("\n").asString()).isEmpty();
        assertThat(PuzzleOutput.of("").asString()).isEmpty();
        assertThat(PuzzleOutput.of("")).isNotEqualTo(PuzzleOutput.of("\n"));
    }

    @Test
    void parsesNumbers() {
        assertThat(PuzzleOutput.of("42\n").asInt()).isEqualTo(42);
        assertThat(PuzzleOutput.of("  -7\r\n").asLong()).isEqualTo(-7L);
        assertThat(PuzzleOutput.of("+8\n").asLong()).isEqualTo(8L);
        assertThat(PuzzleOutput.of("  +42\n").asInt()).isEqualTo(42);
        assertThat(PuzzleOutput.of("999999999999999999999\n").asBigInteger())
                .isEqualTo(new BigInteger("999999999999999999999"));
        assertThat(PuzzleOutput.of("+999999999999999999999").asBigInteger())
                .isEqualTo(new BigInteger("999999999999999999999"));
    }

    @Test
    void rejectsInvalidNumbers() {
        assertThatThrownBy(() -> PuzzleOutput.of("12abc\n").asInt())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("12abc");
        assertThatThrownBy(() -> PuzzleOutput.of("1\n2\n").asLong())
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PuzzleOutput.of("\n").asLong())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("\"\"");
        assertThatThrownBy(() -> PuzzleOutput.of("").asBigInteger())
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PuzzleOutput.of(Long.toString((long) Integer.MAX_VALUE + 1) + "\n").asInt())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullContent() {
        assertThatThrownBy(() -> PuzzleOutput.of(null))
                .isInstanceOf(NullPointerException.class);
    }
}
