package puzzle8;

import java.util.Collections;
import java.util.List;

public class Solution {
    private final List<PuzzleState> path;
    private final int generatedNodeCount;
    private final long durationMs;

    public Solution(List<PuzzleState> path, int generatedNodeCount, long durationMs) {
        this.path = Collections.unmodifiableList(path);
        this.generatedNodeCount = generatedNodeCount;
        this.durationMs = durationMs;
    }

    public List<PuzzleState> getPath() {
        return path;
    }

    public int getDepth() {
        return Math.max(0, path.size() - 1);
    }

    public int getGeneratedNodeCount() {
        return generatedNodeCount;
    }

    public long getDurationMs() {
        return durationMs;
    }

    public boolean isSolved() {
        return !path.isEmpty() && path.get(path.size() - 1).isGoal();
    }
}
