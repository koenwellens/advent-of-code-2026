package aoc.day95;

import aoc.testing.PuzzleCases;

/**
 * Fixture whose parameters cannot accept a puzzle case. Run by the infrastructure tests.
 */
public class InvalidSignatureFixture {

    @PuzzleCases
    void part1(String input) {
        throw new AssertionError(input);
    }
}
