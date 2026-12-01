package aoc.shared.input;

public interface Solution<First, Second> {

    First part1(PuzzleInput input);

    Second part2(PuzzleInput input);
}
