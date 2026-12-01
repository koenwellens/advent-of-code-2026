package aoc.day91;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleCases;
import aoc.testing.PuzzleOutput;

/**
 * Fixture with an expected output and no matching input. Run by the infrastructure tests.
 */
public class OrphanOutputFixture {

    @PuzzleCases
    void part1(PuzzleInput input, PuzzleOutput output) {
        throw new AssertionError("orphan output must fail before the invocation: " + input + output);
    }
}
