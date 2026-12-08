package aoc.day06;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleCases;
import aoc.testing.PuzzleOutput;
import aoc.testing.PuzzleResources;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day06Test {

    private final Day06 solution = new Day06();

    private final PuzzleResources resources =
            PuzzleResources.forClass(getClass());

    @PuzzleCases
    void part1(PuzzleInput input, PuzzleOutput output) {
        assertThat(solution.part1(input))
                .isEqualTo(output.asInt());
    }

    @PuzzleCases
    void part2(PuzzleInput input, PuzzleOutput output) {
        assertThat(solution.part2(input))
                .isEqualTo(output.asString());
    }

    @Test
    @Tag("puzzle-run")
    void runPart1() {
        System.out.println(
                solution.part1(resources.input("puzzle")));
    }

    @Test
    @Tag("puzzle-run")
    void runPart2() {
        System.out.println(
                solution.part2(resources.input("puzzle")));
    }
}