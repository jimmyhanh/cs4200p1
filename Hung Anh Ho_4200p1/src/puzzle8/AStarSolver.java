package puzzle8;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class AStarSolver {
    public static Solution solve(PuzzleState start, Heuristic heuristic) {
        long startTime = System.currentTimeMillis();
        PriorityQueue<SearchNode> open = new PriorityQueue<>();
        Map<PuzzleState, Integer> gScore = new HashMap<>();
        Set<PuzzleState> closed = new HashSet<>();

        gScore.put(start, 0);
        open.add(new SearchNode(start, null, 0, heuristic.evaluate(start)));

        int generated = 0;
        while (!open.isEmpty()) {
            SearchNode current = open.poll();
            PuzzleState state = current.state;

            if (state.isGoal()) {
                long endTime = System.currentTimeMillis();
                return new Solution(buildPath(current), generated, endTime - startTime);
            }

            if (closed.contains(state)) {
                continue;
            }
            closed.add(state);

            for (PuzzleState neighbor : state.neighbors()) {
                if (closed.contains(neighbor)) {
                    continue;
                }
                int tentativeG = current.g + 1;
                int bestG = gScore.getOrDefault(neighbor, Integer.MAX_VALUE);
                if (tentativeG < bestG) {
                    gScore.put(neighbor, tentativeG);
                    int f = tentativeG + heuristic.evaluate(neighbor);
                    open.add(new SearchNode(neighbor, current, tentativeG, f));
                    generated++;
                }
            }
        }
        long endTime = System.currentTimeMillis();
        return new Solution(new ArrayList<>(), generated, endTime - startTime);
    }

    private static List<PuzzleState> buildPath(SearchNode node) {
        List<PuzzleState> path = new ArrayList<>();
        while (node != null) {
            path.add(node.state);
            node = node.parent;
        }
        Collections.reverse(path);
        return path;
    }

    private static class SearchNode implements Comparable<SearchNode> {
        private final PuzzleState state;
        private final SearchNode parent;
        private final int g;
        private final int f;

        private SearchNode(PuzzleState state, SearchNode parent, int g, int f) {
            this.state = state;
            this.parent = parent;
            this.g = g;
            this.f = f;
        }

        @Override
        public int compareTo(SearchNode other) {
            int diff = Integer.compare(this.f, other.f);
            if (diff != 0) {
                return diff;
            }
            return Integer.compare(this.g, other.g);
        }
    }
}
