package aoc.day94;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleCases;
import aoc.testing.PuzzleOutput;

/**
 * Fixture whose method name is not a puzzle part. Run by the infrastructure tests.
 */
public class InvalidMethodFixture {

    @PuzzleCases
    void solve(PuzzleInput input, PuzzleOutput output) {
        throw new AssertionError(input.raw() + output.raw());
    }
}
