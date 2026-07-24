package puzzle8;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class PuzzleState {
    private static final int SIZE = 3;
    private static final int LENGTH = SIZE * SIZE;
    private static final int[] GOAL_TILES = {0, 1, 2, 3, 4, 5, 6, 7, 8};

    private final int[] tiles;
    private final int zeroIndex;

    public PuzzleState(int[] tiles) {
        if (tiles == null || tiles.length != LENGTH) {
            throw new IllegalArgumentException("Puzzle must contain exactly 9 tiles");
        }
        this.tiles = Arrays.copyOf(tiles, LENGTH);
        this.zeroIndex = findZeroIndex(this.tiles);
        validateContents(this.tiles);
    }

    private static int findZeroIndex(int[] tiles) {
        for (int i = 0; i < LENGTH; i++) {
            if (tiles[i] == 0) {
                return i;
            }
        }
        throw new IllegalArgumentException("Puzzle must contain a zero tile");
    }

    private static void validateContents(int[] tiles) {
        boolean[] seen = new boolean[LENGTH];
        for (int value : tiles) {
            if (value < 0 || value >= LENGTH) {
                throw new IllegalArgumentException("Tile values must be between 0 and 8");
            }
            if (seen[value]) {
                throw new IllegalArgumentException("Puzzle contains duplicate tile values");
            }
            seen[value] = true;
        }
    }

    public boolean isGoal() {
        return Arrays.equals(tiles, GOAL_TILES);
    }

    public boolean isSolvable() {
        int inversions = 0;
        for (int i = 0; i < LENGTH; i++) {
            if (tiles[i] == 0) {
                continue;
            }
            for (int j = i + 1; j < LENGTH; j++) {
                if (tiles[j] == 0) {
                    continue;
                }
                if (tiles[i] > tiles[j]) {
                    inversions++;
                }
            }
        }
        return inversions % 2 == 0;
    }

    public int misplacedTiles() {
        int count = 0;
        for (int i = 0; i < LENGTH; i++) {
            if (tiles[i] != 0 && tiles[i] != GOAL_TILES[i]) {
                count++;
            }
        }
        return count;
    }

    public int manhattanDistance() {
        int sum = 0;
        for (int i = 0; i < LENGTH; i++) {
            if (tiles[i] == 0) {
                continue;
            }
            int value = tiles[i];
            int goalRow = value / SIZE;
            int goalCol = value % SIZE;
            int row = i / SIZE;
            int col = i % SIZE;
            sum += Math.abs(goalRow - row) + Math.abs(goalCol - col);
        }
        return sum;
    }

    public List<PuzzleState> neighbors() {
        int row = zeroIndex / SIZE;
        int col = zeroIndex % SIZE;
        List<PuzzleState> successors = new ArrayList<>();

        if (row > 0) {
            successors.add(move(zeroIndex, zeroIndex - SIZE));
        }
        if (row < SIZE - 1) {
            successors.add(move(zeroIndex, zeroIndex + SIZE));
        }
        if (col > 0) {
            successors.add(move(zeroIndex, zeroIndex - 1));
        }
        if (col < SIZE - 1) {
            successors.add(move(zeroIndex, zeroIndex + 1));
        }
        return successors;
    }

    private PuzzleState move(int fromIndex, int toIndex) {
        int[] next = Arrays.copyOf(tiles, LENGTH);
        next[fromIndex] = next[toIndex];
        next[toIndex] = 0;
        return new PuzzleState(next);
    }

    public String formatGrid() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            builder.append(tiles[i]);
            if ((i + 1) % SIZE == 0) {
                builder.append(System.lineSeparator());
            } else {
                builder.append(' ');
            }
        }
        return builder.toString();
    }

    public static PuzzleState generateRandomState(int moveCount) {
        PuzzleState current = new PuzzleState(GOAL_TILES);
        Random random = new Random();
        PuzzleState previous = null;

        for (int move = 0; move < moveCount; move++) {
            List<PuzzleState> neighbors = current.neighbors();
            if (previous != null) {
                PuzzleState prev = previous;
                neighbors = new ArrayList<>(neighbors);
                neighbors.removeIf(neighbor -> neighbor.equals(prev));
            }
            if (neighbors.isEmpty()) {
                neighbors = current.neighbors();
            }
            current = neighbors.get(random.nextInt(neighbors.size()));
            previous = current;
        }
        return current;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof PuzzleState)) {
            return false;
        }
        PuzzleState other = (PuzzleState) obj;
        return Arrays.equals(tiles, other.tiles);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(tiles);
    }

    public int[] getTiles() {
        return Arrays.copyOf(tiles, LENGTH);
    }
}
