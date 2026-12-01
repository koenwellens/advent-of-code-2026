package aoc.day01;

import aoc.shared.input.PuzzleInput;
import aoc.shared.input.Solution;

import java.util.*;

public class Day01 implements Solution<Integer, Integer> {

    @Override
    public Integer part1(PuzzleInput input) {
        return getTopOccurring(input.ints());
    }

    @Override
    public Integer part2(PuzzleInput input) {
        return findProductOfTop3(input.ints(), true);
    }

    private int getTopOccurring(List<Integer> numbers) {
        return findProductOfTop3(numbers, false);
    }

    private Integer findProductOfTop3(final Iterable<Integer> numbers, final boolean reverse) {
        final var occurrences = new HashMap<Integer, Occurrence>();
        int maxCount = 0;

        for (final var number : numbers) {
            final var occurrence = occurrences.computeIfAbsent(
                    number, Occurrence::new
            );

            occurrence.increment();
            maxCount = Math.max(maxCount, occurrence.getValue());
        }

        final var buckets = groupPerOccurrence(occurrences, maxCount);
        return computeProductOfTop3(reverse, buckets);
    }

    private int computeProductOfTop3(boolean reverse, List<List<Occurrence>> buckets) {
        final var listToCheck = reverse ? buckets : buckets.reversed();
        final var limit = 3;
        var count = 0;
        var result = 1;

        for (var i = 0; i < listToCheck.size() && count < limit; i++) {
            final var bucket = listToCheck.get(i);
            if (bucket == null) {
                continue;
            }

            for (final var occurrence : bucket) {
                result *= occurrence.getNumber();
                count++;
            }
        }

        if (count == 0) {
            throw new NoSuchElementException();
        }

        return result;
    }

    private List<List<Occurrence>> groupPerOccurrence(Map<Integer, Occurrence> occurrences, int maxCount) {
        final var buckets = new ArrayList<List<Occurrence>>(
                Collections.nCopies(maxCount + 1, null)
        );

        for (final var occurrence : occurrences.values()) {
            final var count = occurrence.getValue();
            var bucket = buckets.get(count);

            if (bucket == null) {
                bucket = new ArrayList<>();
                buckets.set(count, bucket);
            }

            bucket.add(occurrence);
        }

        return buckets;
    }

    private static class Occurrence {
        private final int number;
        private int value;

        public Occurrence(int number) {
            this.number = number;
            this.value = 0;
        }

        public int getNumber() {
            return this.number;
        }

        public int getValue() {
            return this.value;
        }

        public void increment() {
            this.value++;
        }
    }
}
