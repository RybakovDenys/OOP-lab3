package com.example.sudoku.model;

import java.util.Random;

public final class SudokuGenerator {
    private SudokuGenerator() {
    }

    public static Puzzle generate(Difficulty difficulty, Random random) {
        int[] solution = SudokuSolver.solve(new int[Grid.CELLS], random);
        int[] cells = solution.clone();

        int[] order = new int[Grid.CELLS];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
        }
        for (int i = order.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int tmp = order[i];
            order[i] = order[j];
            order[j] = tmp;
        }

        int clues = Grid.CELLS;
        for (int index : order) {
            if (clues <= difficulty.getClues()) {
                break;
            }
            int digit = cells[index];
            cells[index] = 0;
            if (SudokuSolver.countSolutions(cells, 2) == 1) {
                clues--;
            } else {
                cells[index] = digit;
            }
        }
        return new Puzzle(cells, solution);
    }
}
