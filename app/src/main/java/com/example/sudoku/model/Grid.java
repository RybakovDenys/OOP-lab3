package com.example.sudoku.model;

public final class Grid {
    public static final int SIZE = 9;
    public static final int BOX = 3;
    public static final int CELLS = SIZE * SIZE;

    private Grid() {
    }

    public static int row(int index) {
        return index / SIZE;
    }

    public static int col(int index) {
        return index % SIZE;
    }

    public static int box(int index) {
        return (row(index) / BOX) * BOX + col(index) / BOX;
    }

    public static boolean sharesUnit(int a, int b) {
        return a != b && (row(a) == row(b) || col(a) == col(b) || box(a) == box(b));
    }
}
