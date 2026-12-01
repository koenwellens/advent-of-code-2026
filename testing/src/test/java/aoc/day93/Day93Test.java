package aoc.day93;

import static org.assertj.core.api.Assertions.assertThat;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleCases;
import aoc.testing.PuzzleOutput;
import aoc.testing.support.JupiterTests;
import org.junit.jupiter.api.Test;

class Day93Test {

    private final Day93 solution = new Day93();

    @PuzzleCases
    void part1(PuzzleInput input, PuzzleOutput output) {
        assertThat(solution.part1(input)).isEqualTo(output.asString());
    }

    @Test
    void discoversMultilineCasesInOrder() {
        assertThat(JupiterTests.invocationNames(Day93Test.class, "part1"))
                .containsExactly("blank", "blankline", "poem", "spaced", "unicode");
    }
}
