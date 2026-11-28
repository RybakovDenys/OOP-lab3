package com.example.sudoku.model;

public final class Puzzle {
    private final int[] cells;
    private final int[] solution;

    public Puzzle(int[] cells, int[] solution) {
        this.cells = cells.clone();
        this.solution = solution.clone();
    }

    public int[] getCells() {
        return cells.clone();
    }

    public int[] getSolution() {
        return solution.clone();
    }
}
