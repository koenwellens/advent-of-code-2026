package aoc.day03;

import aoc.shared.input.PuzzleInput;
import aoc.shared.input.Solution;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day03 implements Solution<Integer, Integer> {
    @Override
    public Integer part1(PuzzleInput input) {
        final var forest = new Forest(input.lines());
        var numberOfSquares = 0;

        for (var row : forest.getRows()) {
            for (int i = 0; i < row.size(); i++) {
                for (int j = i + 1; j < row.size(); j++) {
                    final var first = row.get(i);
                    final var second = row.get(j);

                    final var distance = first.horizontalDistanceTo(second);

                    final var bottomFirst = first.offset(0, distance);
                    final var bottomSecond = second.offset(0, distance);

                    if (forest.hasTrees(bottomFirst, bottomSecond)) {
                        numberOfSquares++;
                    }
                }
            }
        }

        return numberOfSquares;
    }

    @Override
    public Integer part2(PuzzleInput input) {
        final var forest = new Forest(input.lines());
        var numberOfSquares = 0;

        final var rows = forest.getRows();
        for (int y = 0; y < rows.size(); y++) {
            final var row = rows.get(y);
            for (final var foundTree : row) {
                for (int nextY = y; nextY < rows.size(); nextY++) {
                    final var nextRow = rows.get(nextY);
                    for (var tree : nextRow) {
                        if (tree.isRightOf(foundTree)) {
                            final var horizontalDistance = foundTree.horizontalDistanceTo(tree);
                            final var verticalDistance = foundTree.verticalDistanceTo(tree);
                            if (horizontalDistance % 2 == verticalDistance % 2) {
                                final var offset1 = foundTree.offset(
                                        (horizontalDistance + verticalDistance) / 2,
                                        (verticalDistance - horizontalDistance) / 2
                                );

                                final var offset2 = foundTree.offset(
                                        (horizontalDistance - verticalDistance) / 2,
                                        (verticalDistance + horizontalDistance) / 2
                                );

                                if (forest.hasTrees(offset1, offset2)) {
                                    numberOfSquares++;
                                }
                            }

                        }
                    }
                }
            }
        }

        return numberOfSquares;
    }

    private static class Forest {
        private final Set<Position> trees;
        private final List<List<Position>> treesByRow;

        public Forest(List<String> input) {
            this.trees = new HashSet<>();
            this.treesByRow = new ArrayList<>();
            for (int y = 0; y < input.size(); y++) {
                final var treeListPerRow = new ArrayList<Position>();
                final var row = input.get(y);
                for (int x = 0; x < row.length(); x++) {
                    if (row.charAt(x) == '#') {
                        final var tree = new Position(x, y);
                        this.trees.add(tree);
                        treeListPerRow.add(tree);
                    }
                }
                this.treesByRow.add(treeListPerRow);
            }
        }

        public List<List<Position>> getRows() {
            return treesByRow;
        }

        public boolean hasTrees(Position possibleTree1, Position possibleTree2) {
            return this.hasTree(possibleTree1) && this.hasTree(possibleTree2);
        }

        public boolean hasTree(Position position) {
            return this.trees.contains(position);
        }
    }

    record Position(int x, int y) {
        public int horizontalDistanceTo(Position o) {
            return Math.abs(o.x - this.x);
        }

        public int verticalDistanceTo(Position o) {
            return Math.abs(o.y - this.y);
        }

        public boolean isRightOf(Position o) {
            return this.x > o.x;
        }

        public Position offset(int x, int y) {
            return new Position(this.x + x, this.y + y);
        }
    }
}
