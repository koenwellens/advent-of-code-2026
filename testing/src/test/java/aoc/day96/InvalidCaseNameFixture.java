package aoc.day96;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleCases;
import aoc.testing.PuzzleOutput;

/**
 * Fixture whose expected output file name breaks the case-name rule. Run by the infrastructure tests.
 */
public class InvalidCaseNameFixture {

    @PuzzleCases
    void part1(PuzzleInput input, PuzzleOutput output) {
        throw new AssertionError(input.raw() + output.raw());
    }
}
