package aoc.day02;

import aoc.shared.input.PuzzleInput;
import aoc.shared.input.Solution;

public class Day02 implements Solution<Integer, Integer> {

    private static final String COLORS = "roygbv";
    private static final int COLOR_COUNT = COLORS.length();

    @Override
    public Integer part1(PuzzleInput input) {
        final var program = input.lines().getFirst();

        int totalDistance = 0;
        int previousColor = 0;

        for (int i = 0; i < program.length(); i++) {
            final int currentColor = COLORS.indexOf(program.charAt(i));

            if (currentColor == -1) {
                throw new NullPointerException("Unknown color");
            }

            totalDistance += computeDistance(previousColor, currentColor);
            previousColor = currentColor;
        }

        return totalDistance;
    }

    @Override
    public Integer part2(PuzzleInput input) {
        final var program = input.lines().getFirst();
        final var colorOccurrences = countColors(program);

        int totalDistance = 0;
        int previousColor = 0;

        for (int i = 0; i < COLOR_COUNT; i++) {
            for (int distance = COLOR_COUNT; distance > 0; distance--) {
                final int nextColor = (previousColor + distance) % COLOR_COUNT;
                final int occurrences = colorOccurrences[nextColor];

                if (occurrences > 0) {
                    totalDistance += distance + (occurrences - 1) * COLOR_COUNT;
                    colorOccurrences[nextColor] = 0;
                    previousColor = nextColor;
                    break;
                }
            }
        }

        return totalDistance;
    }

    private int[] countColors(String program) {
        final var occurrences = new int[COLOR_COUNT];

        for (int i = 0; i < program.length(); i++) {
            final int color = COLORS.indexOf(program.charAt(i));

            if (color >= 0) {
                occurrences[color]++;
            }
        }

        return occurrences;
    }

    private int computeDistance(int fromColor, int toColor) {
        return Math.floorMod(toColor - fromColor - 1, COLOR_COUNT) + 1;
    }
}
