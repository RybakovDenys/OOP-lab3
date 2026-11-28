package com.example.sudoku.model;

public enum Difficulty {
    EASY(40),
    MEDIUM(32),
    HARD(26);

    private final int clues;

    Difficulty(int clues) {
        this.clues = clues;
    }

    public int getClues() {
        return clues;
    }
}
