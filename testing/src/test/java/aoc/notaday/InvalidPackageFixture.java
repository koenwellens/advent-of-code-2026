package aoc.notaday;

import aoc.shared.input.PuzzleInput;
import aoc.testing.PuzzleCases;
import aoc.testing.PuzzleOutput;

/**
 * Fixture outside a {@code dayXX} package. Run by the infrastructure tests.
 */
public class InvalidPackageFixture {

    @PuzzleCases
    void part1(PuzzleInput input, PuzzleOutput output) {
        throw new AssertionError(input.raw() + output.raw());
    }
}
