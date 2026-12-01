package aoc.day00;

import aoc.shared.input.PuzzleInput;

/**
 * Synthetic demonstration solution. Part 1 sums the integers and part 2 multiplies them.
 * This is not an Advent of Code puzzle.
 */
public final class Day00 {

    public long part1(PuzzleInput input) {
        return input.longs().stream().mapToLong(Long::longValue).sum();
    }

    public long part2(PuzzleInput input) {
        long product = 1L;
        for (long value : input.longs()) {
            product *= value;
        }
        return product;
    }
}
