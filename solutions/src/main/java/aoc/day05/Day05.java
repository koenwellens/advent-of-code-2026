package aoc.day05;

import aoc.shared.input.PuzzleInput;
import aoc.shared.input.Solution;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

public class Day05 implements Solution<Integer, Integer> {
    @Override
    public Integer part1(PuzzleInput input) {
        final var commands = Arrays.stream(input.lines().getFirst().split(" ")).map(Command::new).toList();
        final var limit = 3;

        final var visited = new HashSet<Integer>();
        Set<Integer> toVisit = new HashSet<>(Set.of(0));

        for (int timesPressed = 0; timesPressed <= limit; timesPressed++) {
            toVisit = computeNextToVisit(toVisit, visited, commands, i -> true);
        }

        return visited.stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    public Integer part2(PuzzleInput input) {
        final var commands = Arrays.stream(input.lines().getFirst().split(" ")).map(Command::new).toList();

        final var visited = new HashSet<Integer>();
        Set<Integer> toVisit = new HashSet<>(Set.of(0));

        while (!toVisit.isEmpty()) {
            toVisit = computeNextToVisit(toVisit, visited, commands, i -> i < 10000);
        }

        return visited.stream().mapToInt(Integer::intValue).sum();
    }

    private Set<Integer> computeNextToVisit(Set<Integer> toVisit, Set<Integer> visited, List<Command> commands, Predicate<Integer> filter) {
        var nextToVisit = new HashSet<Integer>();
        for (final var value : toVisit) {
            if (!visited.contains(value) && filter.test(value)) {
                visited.add(value);
                for (final var command : commands) {
                    final var next = command.transform(value);
                    nextToVisit.add(next);
                }
            }
        }
        return nextToVisit;
    }

    private record Command(Function<Integer, Integer> transformer) {
        public Command(String button) {
            this(Command.computeTransformer(button));
        }

        private static Function<Integer, Integer> computeTransformer(String button) {
            if (button.equals("[bksp]")) {
                return (integer -> integer / 10);
            } else if (button.equals("[oct]")) {
                return integer -> {
                    var asString = Integer.toString(integer, 8);
                    return Integer.parseInt(asString, 10);
                };
            } else if (button.contains("->")) {
                var bothParts = button.split("->");
                var from = bothParts[0].substring(1);
                var to = bothParts[1].substring(0, bothParts[1].length() - 1);
                return integer -> {
                    var asString = Integer.toString(integer);
                    return Integer.parseInt(asString.replaceAll(from, to));
                };
            } else if (button.contains("/")) {
                var number = Integer.parseInt(button.substring(2, button.length() - 1));
                return integer -> integer / number;
            } else if (button.contains("*")) {
                var number = Integer.parseInt(button.substring(2, button.length() - 1));
                return integer -> integer * number;
            } else {
                var number = button.substring(1, button.length() - 1);
                return integer -> {
                    if (integer == 0) {
                        return Integer.parseInt(number);
                    }
                    var asString = Integer.toString(integer);
                    return Integer.parseInt(asString + number);
                };
            }
        }

        public int transform(int value) {
            return this.transformer.apply(value);
        }
    }
}
