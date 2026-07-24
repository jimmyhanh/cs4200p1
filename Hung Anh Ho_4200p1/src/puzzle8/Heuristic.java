package puzzle8;

@FunctionalInterface
public interface Heuristic {
    int evaluate(PuzzleState state);
}
