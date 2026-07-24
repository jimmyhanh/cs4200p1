# yourname_4200p1

## Overview
This project implements an 8-puzzle solver in Java using the A* search algorithm with two heuristics:
- `h1`: number of misplaced tiles
- `h2`: Manhattan distance

The solver can read a puzzle from standard input, from a formatted file, or generate random solvable puzzles. It prints each step from the initial puzzle to the goal state, and reports search cost, depth, and elapsed time.

## Eclipse Setup
1. Open Eclipse.
2. Choose `File > Import...`.
3. Select `Existing Projects into Workspace`.
4. Browse to `project1/yourname_4200p1` and finish.
5. Run `puzzle8.Main` as a Java application.

## Compile and Run (Command Line)
From `project1/yourname_4200p1`:

Compile:
```bash
javac -d bin src/puzzle8/*.java
```
Run from the project folder:
```bash
java -cp bin puzzle8.Main -file Length20.txt
```

## Usage
- `-file <path>` : solve one or more puzzles from a file
- `-random [moves]` : generate a random solvable puzzle from the goal using the given number of random moves (default 20)
- `-sample` : generate and solve three sample puzzles with depths <6, 6-12, and >12
- `-test [count]` : run a collection of random puzzles and report averages (default 100)
- no args : read a single puzzle from standard input

### Example commands
```bash
java -cp bin puzzle8.Main -file Length12.txt
java -cp bin puzzle8.Main -random 22
java -cp bin puzzle8.Main -sample
java -cp bin puzzle8.Main -test 100
```

## Input Format
The solver accepts a puzzle as 9 integers `0` through `8`, where `0` is the blank tile. Input may be provided as one line, multiple lines, or in a file containing multiple puzzles separated by non-numeric text.

Example:
```
1 2 3
4 5 6
7 8 0
```

## Notes
- The program verifies solvability before searching.
- The goal state is `0 1 2 / 3 4 5 / 6 7 8`.
- If a puzzle is unsolvable, the program reports it and skips the search.
