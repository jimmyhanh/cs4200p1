package puzzle8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static final int DEFAULT_RANDOM_MOVES = 20;
    private static final int DEFAULT_TEST_CASES = 100;

    public static void main(String[] args) throws IOException {
        if (args.length == 0 && System.console() == null && !hasInput()) {
            printUsage();
            return;
        }

        if (args.length >= 1) {
            String command = args[0].toLowerCase();
            switch (command) {
                case "-file":
                    if (args.length < 2) {
                        System.out.println("Missing path for -file");
                        printUsage();
                        return;
                    }
                    solveFile(Paths.get(args[1]));
                    return;
                case "-random":
                    int moves = args.length >= 2 ? parsePositiveInt(args[1], DEFAULT_RANDOM_MOVES) : DEFAULT_RANDOM_MOVES;
                    solveRandom(moves);
                    return;
                case "-sample":
                    runSampleSolutions();
                    return;
                case "-test":
                    int count = args.length >= 2 ? parsePositiveInt(args[1], DEFAULT_TEST_CASES) : DEFAULT_TEST_CASES;
                    runTestBatch(count);
                    return;
                case "-help":
                case "--help":
                    printUsage();
                    return;
                default:
                    if (command.startsWith("-")) {
                        System.out.println("Unknown option: " + command);
                        printUsage();
                        return;
                    }
            }
        }

        List<PuzzleState> states = readStatesFromInput(new Scanner(System.in));
        if (states.isEmpty()) {
            printUsage();
            return;
        }
        for (PuzzleState state : states) {
            solveAndReport(state, "input");
            System.out.println("----------------------------------------");
        }
    }

    private static boolean hasInput() {
        try {
            return System.in.available() > 0;
        } catch (IOException e) {
            return false;
        }
    }

    private static int parsePositiveInt(String token, int fallback) {
        try {
            int value = Integer.parseInt(token);
            return value > 0 ? value : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static void solveFile(Path path) throws IOException {
        if (!Files.exists(path)) {
            System.out.println("File not found: " + path);
            return;
        }
        List<PuzzleState> states = readStatesFromFile(path);
        if (states.isEmpty()) {
            System.out.println("No valid 8-puzzle states found in " + path);
            return;
        }
        int index = 1;
        for (PuzzleState state : states) {
            System.out.printf("Puzzle %d from %s:%n", index++, path.getFileName());
            solveAndReport(state, path.toString());
            System.out.println("----------------------------------------");
        }
    }

    private static void solveRandom(int moves) {
        PuzzleState state = PuzzleState.generateRandomState(moves);
        System.out.printf("Generated random solvable puzzle with %d random moves:%n", moves);
        solveAndReport(state, "random");
    }

    private static void runSampleSolutions() {
        System.out.println("Generating sample puzzles for depth categories...");
        runSampleCategory("<6 steps", 0, 5);
        runSampleCategory("6 to 12 steps", 6, 12);
        runSampleCategory(">12 steps", 13, 30);
    }

    private static void runSampleCategory(String label, int minDepth, int maxDepth) {
        System.out.println();
        System.out.printf("Finding sample puzzle with solution depth %s...%n", label);
        PuzzleState sample = findSamplePuzzle(minDepth, maxDepth);
        if (sample == null) {
            System.out.printf("Unable to find a sample puzzle for %s.%n", label);
            return;
        }
        solveAndReport(sample, "sample " + label);
    }

    private static PuzzleState findSamplePuzzle(int minDepth, int maxDepth) {
        Random random = new Random();
        for (int attempt = 1; attempt <= 200; attempt++) {
            int moves = 5 + random.nextInt(26);
            PuzzleState candidate = PuzzleState.generateRandomState(moves);
            Solution solution = AStarSolver.solve(candidate, PuzzleState::manhattanDistance);
            if (!solution.isSolved()) {
                continue;
            }
            int depth = solution.getDepth();
            if (depth >= minDepth && depth <= maxDepth) {
                return candidate;
            }
        }
        return null;
    }

    private static void runTestBatch(int count) {
        System.out.printf("Running %d random test cases...%n", count);
        System.out.println("Depth  | h1 nodes | h2 nodes | h1 ms | h2 ms");
        System.out.println("------+----------+----------+-------+------");
        Random random = new Random();
        for (int i = 0; i < count; i++) {
            PuzzleState state = PuzzleState.generateRandomState(20 + random.nextInt(11));
            Solution s1 = AStarSolver.solve(state, PuzzleState::misplacedTiles);
            Solution s2 = AStarSolver.solve(state, PuzzleState::manhattanDistance);
            System.out.printf("%2d     | %8d | %8d | %5d | %4d%n",
                    s1.getDepth(), s1.getGeneratedNodeCount(), s2.getGeneratedNodeCount(), s1.getDurationMs(), s2.getDurationMs());
        }
    }

    private static void solveAndReport(PuzzleState state, String source) {
        System.out.printf("Source: %s%n", source);
        System.out.println("Initial state:");
        System.out.println(state.formatGrid());

        if (!state.isSolvable()) {
            System.out.println("This puzzle is not solvable.");
            return;
        }

        solveByHeuristic("h1 (misplaced tiles)", state, PuzzleState::misplacedTiles);
        System.out.println();
        solveByHeuristic("h2 (Manhattan distance)", state, PuzzleState::manhattanDistance);
    }

    private static void solveByHeuristic(String label, PuzzleState state, Heuristic heuristic) {
        System.out.printf("Solving with %s...%n", label);
        Solution solution = AStarSolver.solve(state, heuristic);
        if (!solution.isSolved()) {
            System.out.println("No solution found.");
            return;
        }
        System.out.printf("Solution depth: %d%n", solution.getDepth());
        System.out.printf("Nodes generated: %d%n", solution.getGeneratedNodeCount());
        System.out.printf("Elapsed time: %d ms%n", solution.getDurationMs());
        System.out.println("Path:");
        for (PuzzleState step : solution.getPath()) {
            System.out.println(step.formatGrid());
        }
    }

    private static List<PuzzleState> readStatesFromFile(Path path) throws IOException {
        String text = Files.readString(path);
        return parseStates(text);
    }

    private static List<PuzzleState> readStatesFromInput(Scanner scanner) {
        StringBuilder builder = new StringBuilder();
        while (scanner.hasNextLine()) {
            builder.append(scanner.nextLine()).append('\n');
        }
        return parseStates(builder.toString());
    }

    private static List<PuzzleState> parseStates(String text) {
        List<PuzzleState> states = new ArrayList<>();
        List<Integer> tiles = new ArrayList<>();
        Scanner scanner = new Scanner(text);
        while (scanner.hasNext()) {
            if (!scanner.hasNextInt()) {
                scanner.next();
                continue;
            }
            tiles.add(scanner.nextInt());
            if (tiles.size() == 9) {
                try {
                    states.add(new PuzzleState(tiles.stream().mapToInt(Integer::intValue).toArray()));
                } catch (IllegalArgumentException e) {
                    // ignore invalid puzzle state
                }
                tiles.clear();
            }
        }
        return states;
    }

    private static void printUsage() {
        System.out.println("Usage: java -cp bin puzzle8.Main [options]");
        System.out.println("Options:");
        System.out.println("  -file <path>      Solve puzzles from a file containing one or more 8-puzzle states");
        System.out.println("  -random [moves]   Generate a random solvable puzzle (default 20 random moves)");
        System.out.println("  -sample           Generate and solve sample puzzles with different solution depths");
        System.out.println("  -test [count]     Solve random puzzles and print heuristic comparison stats (default 100)");
        System.out.println("  -help             Show this usage message");
        System.out.println("If no option is provided, the program reads one puzzle from standard input.");
    }
}
