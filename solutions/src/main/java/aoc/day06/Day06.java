package aoc.day06;

import aoc.shared.input.PuzzleInput;
import aoc.shared.input.Solution;

import java.util.*;
import java.util.stream.Collectors;

public class Day06 implements Solution<Integer, String> {
    @Override
    public Integer part1(PuzzleInput input) {
        final var connections = computeConnections(input.lines());
        final var visited = new HashSet<Integer>();
        Set<Integer> frontier = new HashSet<>();
        for (var entry : connections.entrySet()) {
            if (entry.getValue().size() <= 3) {
                visited.add(entry.getKey());
                frontier.addAll(entry.getValue());
            }
        }
        frontier.removeAll(visited);

        while (frontier.size() > 1) {
            Set<Integer> nextFrontier = new HashSet<>();
            for (var id : frontier) {
                if (!visited.contains(id)) {
                    nextFrontier.addAll(connections.get(id));
                }
            }
            visited.addAll(frontier);
            frontier = nextFrontier;
            frontier.removeAll(visited);
        }

        return frontier.stream().toList().getFirst();
    }

    @Override
    public String part2(PuzzleInput input) {
        final var connections = computeConnections(input.lines());
        final var gridSize = (int) Math.sqrt(connections.size());
        final var sideLength = gridSize - 1;
        final var coordinate1 = new Coordinate(47, 30);
        final var coordinate2 = new Coordinate(29, 59);
        final var coordinate3 = new Coordinate(56, 35);
        final Map<Integer, Coordinate> knownCoordinates = Map.of(
                1, coordinate1,
                2, coordinate2,
                3, coordinate3
        );
        final var knownIds = knownCoordinates.keySet();
        final var targetIds = new HashSet<>(knownIds);
        targetIds.add(2026);

        final var corners = computeCorners(connections);
        final var cornersTo2026 = new HashMap<Integer, Integer>();
        final var possibleCornerCoordinates = new HashMap<Integer, Set<Coordinate>>();
        for (var corner : corners) {
            final var distances = computeDistances(corner, connections, targetIds);
            cornersTo2026.put(corner, distances.get(2026));

            possibleCornerCoordinates.put(corner, knownCoordinates.entrySet().stream()
                    .map(e -> createCoordinates(e.getValue(), distances.get(e.getKey())))
                    .reduce(this::intersection)
                    .orElseGet(Set::of));
        }

        final var actualCorners = computeActualCorners(possibleCornerCoordinates, sideLength);

        final var intersection = new ArrayList<>(actualCorners.entrySet().stream()
                .map(e -> createCoordinates(e.getValue(), cornersTo2026.get(e.getKey())))
                .reduce(this::intersection)
                .orElseGet(Set::of));

        throwErrorIfSizeIsNot1(intersection, "coordinate");
        return intersection.getFirst().toString();
    }

    private Map<Integer, Coordinate> computeActualCorners(
            Map<Integer, Set<Coordinate>> possibleCorners,
            int sideLength) {
        final var result = new HashMap<Integer, Coordinate>();

        final var squaresPerCorner = new HashMap<Integer, Set<Set<Coordinate>>>();
        for (var entry : possibleCorners.entrySet()) {
            final var squares = entry.getValue().stream()
                    .map(coordinate -> createPossibleSquares(coordinate, sideLength))
                    .flatMap(Collection::stream)
                    .collect(Collectors.toSet());
            squaresPerCorner.put(entry.getKey(), squares);
        }

        final var possibleSquares = squaresPerCorner.values().stream()
                .reduce(this::intersection)
                .orElseGet(Set::of);

        throwErrorIfSizeIsNot1(possibleSquares, "square");

        final var square = possibleSquares.iterator().next();

        for (var entry : possibleCorners.entrySet()) {
            final var possiblePositions = intersection(entry.getValue(), square);

            throwErrorIfSizeIsNot1(possiblePositions, "position");
            result.put(entry.getKey(), possiblePositions.iterator().next());
        }

        return result;
    }

    private Set<Set<Coordinate>> createPossibleSquares(Coordinate corner, int sideLength) {
        final var result = new HashSet<Set<Coordinate>>();

        result.add(Set.of(corner, corner.offset(sideLength, 0), corner.offset(sideLength, sideLength), corner.offset(0, sideLength)));
        result.add(Set.of(corner, corner.offset(-sideLength, 0), corner.offset(-sideLength, sideLength), corner.offset(0, sideLength)));
        result.add(Set.of(corner, corner.offset(sideLength, 0), corner.offset(sideLength, -sideLength), corner.offset(0, -sideLength)));
        result.add(Set.of(corner, corner.offset(-sideLength, 0), corner.offset(-sideLength, -sideLength), corner.offset(0, -sideLength)));

        return result;
    }

    private <T> Set<T> intersection(Set<T> a, Set<T> b) {
        final var result = new HashSet<>(a);
        result.retainAll(b);
        return result;
    }

    private Map<Integer, Integer> computeDistances(int startId, Map<Integer, Set<Integer>> connections, Set<Integer> targetIds) {
        final var visited = new HashSet<Integer>();
        final var distances = new HashMap<Integer, Integer>();
        var frontier = Set.of(startId);

        var distanceTravelled = 0;
        while (distances.size() < targetIds.size() && !frontier.isEmpty()) {
            var nextFrontier = new HashSet<Integer>();
            for (var id : frontier) {
                if (!visited.contains(id)) {
                    nextFrontier.addAll(connections.get(id));

                    if (targetIds.contains(id)) {
                        distances.put(id, distanceTravelled);
                    }
                }
            }
            visited.addAll(frontier);
            frontier = nextFrontier;
            frontier.removeAll(visited);
            distanceTravelled++;
        }

        return distances;
    }

    private Set<Coordinate> createCoordinates(Coordinate coordinate, int distance) {
        final var result = new HashSet<Coordinate>();
        for (var deltaX = -distance; deltaX <= distance; deltaX++) {
            final var deltaY = distance - Math.abs(deltaX);
            result.add(coordinate.offset(deltaX, deltaY));
            result.add(coordinate.offset(deltaX, -deltaY));
        }
        return result;
    }

    private Set<Integer> computeCorners(Map<Integer, Set<Integer>> connections) {
        final var result = new HashSet<Integer>();

        for (var entry : connections.entrySet()) {
            if (entry.getValue().size() == 2) {
                result.add(entry.getKey());
            }
        }

        return result;
    }

    private Map<Integer, Set<Integer>> computeConnections(List<String> input) {
        final var result = new HashMap<Integer, Set<Integer>>();
        for (var str : input) {
            var nodeAndConnections = str.split("-");
            var node = Integer.parseInt(nodeAndConnections[0]);
            var connections = nodeAndConnections[1].split(",");
            for (var conn : connections) {
                var otherNode = Integer.parseInt(conn);
                result.putIfAbsent(node, new HashSet<>());
                result.get(node).add(otherNode);
                result.putIfAbsent(otherNode, new HashSet<>());
                result.get(otherNode).add(node);
            }
        }
        return result;
    }

    private <T> void throwErrorIfSizeIsNot1(Collection<T> c, String kind) {
        if (c.size() != 1) {
            throw new IllegalStateException(
                    "Expected exactly one %s, but found %d: %s"
                            .formatted(kind, c.size(), c)
            );
        }
    }

    private record Coordinate(int x, int y) {

        public Coordinate offset(int x, int y) {
            return new Coordinate(this.x + x, this.y + y);
        }

        @SuppressWarnings("NullableProblems")
        @Override
        public String toString() {
            return "%d,%d".formatted(x, y);
        }
    }
}
