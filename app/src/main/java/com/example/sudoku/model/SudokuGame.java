package com.example.sudoku.model;

import java.util.HashSet;
import java.util.Set;

public final class SudokuGame {
    private final int[] given;
    private final int[] solution;
    private final int[] current;

    public SudokuGame(Puzzle puzzle) {
        this.given = puzzle.getCells();
        this.solution = puzzle.getSolution();
        this.current = puzzle.getCells();
    }

    public boolean isGiven(int index) {
        return given[index] != 0;
    }

    public int get(int index) {
        return current[index];
    }

    public boolean setDigit(int index, int digit) {
        if (digit < 1 || digit > Grid.SIZE) {
            throw new IllegalArgumentException("Digit out of range: " + digit);
        }
        if (isGiven(index)) {
            return false;
        }
        current[index] = digit;
        return true;
    }

    public boolean clear(int index) {
        if (isGiven(index)) {
            return false;
        }
        current[index] = 0;
        return true;
    }

    public boolean applyHint(int index) {
        if (isGiven(index)) {
            return false;
        }
        current[index] = solution[index];
        return true;
    }

    /** Cells whose value is repeated in the same row, column or box. */
    public Set<Integer> conflicts() {
        Set<Integer> result = new HashSet<>();
        for (int i = 0; i < Grid.CELLS; i++) {
            if (current[i] == 0) {
                continue;
            }
            for (int j = i + 1; j < Grid.CELLS; j++) {
                if (current[j] == current[i] && Grid.sharesUnit(i, j)) {
                    result.add(i);
                    result.add(j);
                }
            }
        }
        return result;
    }

    /** Filled cells that differ from the stored solution. */
    public Set<Integer> mistakes() {
        Set<Integer> result = new HashSet<>();
        for (int i = 0; i < Grid.CELLS; i++) {
            if (current[i] != 0 && current[i] != solution[i]) {
                result.add(i);
            }
        }
        return result;
    }

    public boolean isFilled() {
        for (int value : current) {
            if (value == 0) {
                return false;
            }
        }
        return true;
    }

    public boolean isSolved() {
        return isFilled() && conflicts().isEmpty();
    }
}
