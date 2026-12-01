package aoc.day92;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleCases;
import aoc.testing.PuzzleOutput;

/**
 * Fixture whose output directory contains no cases. Run by the infrastructure tests.
 */
public class EmptyOutputFixture {

    @PuzzleCases
    void part1(PuzzleInput input, PuzzleOutput output) {
        throw new AssertionError("empty output directory must fail before the invocation: " + input + output);
    }
}
