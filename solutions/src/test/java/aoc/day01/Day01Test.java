package aoc.day01;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleCases;
import aoc.testing.PuzzleOutput;
import aoc.testing.PuzzleResources;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Day01Test {

    private final Day01 solution = new Day01();

    private final PuzzleResources resources =
            PuzzleResources.forClass(getClass());

    @PuzzleCases
    void part1(PuzzleInput input, PuzzleOutput output) {
        assertThat(solution.part1(input))
                .isEqualTo(output.asLong());
    }

    @PuzzleCases
    void part2(PuzzleInput input, PuzzleOutput output) {
        assertThat(solution.part2(input))
                .isEqualTo(output.asLong());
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