package aoc.day06;

import aoc.shared.input.PuzzleInput;
import aoc.shared.input.Solution;

import java.util.*;

public class Day06 implements Solution<Integer, Integer> {
    @Override
    public Integer part2(PuzzleInput input) {
        return 0;
    }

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

        while(frontier.size() > 1) {
            Set<Integer> nextFrontier = new HashSet<>();
            for(var id : frontier) {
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

    private Map<Integer, Set<Integer>> computeConnections(List<String> input) {
        final var result = new HashMap<Integer, Set<Integer>>();
        for (var str : input) {
            var nodeAndConnections = str.split("-");
            var node = Integer.parseInt(nodeAndConnections[0]);
            var connections = nodeAndConnections[1].split(",");
            for(var conn: connections) {
                var otherNode = Integer.parseInt(conn);
                result.putIfAbsent(node, new HashSet<>());
                result.get(node).add(otherNode);
                result.putIfAbsent(otherNode, new HashSet<>());
                result.get(otherNode).add(node);
            }
        }
        return result;
    }
}
