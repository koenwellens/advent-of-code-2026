package aoc.testing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PuzzleConventionsTest {

    @Test
    void readsTheFinalPackageSegment() {
        assertThat(PuzzleConventions.requireDay("aoc.day01")).isEqualTo("day01");
        assertThat(PuzzleConventions.requireDay("aoc.day12")).isEqualTo("day12");
        assertThat(PuzzleConventions.requireDay("day00")).isEqualTo("day00");
    }

    @Test
    void rejectsPackagesThatDoNotEndInDayXX() {
        assertThatThrownBy(() -> PuzzleConventions.requireDay(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("dayXX");
        assertThatThrownBy(() -> PuzzleConventions.requireDay(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PuzzleConventions.requireDay("aoc.testing"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("aoc.testing");
        assertThatThrownBy(() -> PuzzleConventions.requireDay("aoc.day00.nested"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nested");
        assertThatThrownBy(() -> PuzzleConventions.requireDay("aoc.day1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PuzzleConventions.requireDay("aoc.Day01"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PuzzleConventions.requireDay("aoc.day001"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsInputNamesThatAreNotASingleFileStem() {
        assertThat(PuzzleConventions.requireInputName("edge-case")).isEqualTo("edge-case");
        assertThatThrownBy(() -> PuzzleConventions.requireInputName("puzzle.txt"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(".txt");
        assertThatThrownBy(() -> PuzzleConventions.requireInputName("../secret"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PuzzleConventions.requireInputName("bad name"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PuzzleConventions.requireInputName(null))
                .isInstanceOf(NullPointerException.class);
    }
}
