package aoc.day04;

import aoc.shared.input.PuzzleInput;
import aoc.shared.input.Solution;

import java.util.HashSet;

public class Day04 implements Solution<Integer, Integer> {
    private static final char WILDCARD = '?';

    @Override
    public Integer part1(PuzzleInput input) {
        return input.lines().stream()
                .mapToInt(this::computePatternLength)
                .sum();
    }

    @Override
    public Integer part2(PuzzleInput input) {
        final var totalInputLine = String.join("", input.lines());
        return computePatternLength(totalInputLine);
    }

    private int computePatternLength(String str) {
        final var line = str.toCharArray();
        final var maxLength = line.length;
        final var minLength = computeMinimumPatternLength(line);
        for (int possiblePatternLength = minLength; possiblePatternLength < maxLength; possiblePatternLength++) {
            if (patternLengthMatches(line, possiblePatternLength)) {
                return possiblePatternLength;
            }
        }

        return maxLength;
    }

    private boolean patternLengthMatches(char[] line, int patternLength) {
        for (int j = 0; j < patternLength; j++) {
            var currentChar = line[j];
            for (int index = j + patternLength; index < line.length; index += patternLength) {
                final var nextChar = line[index];
                if (currentChar != nextChar) {
                    if (currentChar == WILDCARD) {
                        currentChar = nextChar;
                    } else if (nextChar != WILDCARD) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private int computeMinimumPatternLength(char[] line) {
        var result = 0;
        final var foundChars = new HashSet<Character>();
        for (char c : line) {
            if (c != WILDCARD && !foundChars.contains(c)) {
                foundChars.add(c);
                result++;
            }
        }

        return result == 0 ? 1 : result;
    }
}
