package com.example.sudoku.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Random;
import org.junit.Before;
import org.junit.Test;

public class SudokuGameTest {
    private Puzzle puzzle;
    private SudokuGame game;
    private int givenCell;
    private int emptyCell;

    @Before
    public void setUp() {
        puzzle = SudokuGenerator.generate(Difficulty.EASY, new Random(21));
        game = new SudokuGame(puzzle);
        int[] cells = puzzle.getCells();
        givenCell = -1;
        emptyCell = -1;
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] != 0 && givenCell < 0) {
                givenCell = i;
            }
            if (cells[i] == 0 && emptyCell < 0) {
                emptyCell = i;
            }
        }
    }

    @Test
    public void givenCellsAreImmutable() {
        assertTrue(game.isGiven(givenCell));
        assertFalse(game.setDigit(givenCell, 1));
        assertFalse(game.clear(givenCell));
        assertFalse(game.applyHint(givenCell));
    }

    @Test
    public void correctDigitIsNotMistake() {
        int correct = puzzle.getSolution()[emptyCell];
        assertTrue(game.setDigit(emptyCell, correct));
        assertTrue(game.mistakes().isEmpty());
    }

    @Test
    public void wrongDigitIsReportedAsMistake() {
        int wrong = puzzle.getSolution()[emptyCell] % Grid.SIZE + 1;
        game.setDigit(emptyCell, wrong);
        assertEquals(1, game.mistakes().size());
        assertTrue(game.mistakes().contains(emptyCell));
    }

    @Test
    public void duplicateInUnitIsConflict() {
        int[] cells = puzzle.getCells();
        int target = -1;
        for (int i = 0; i < cells.length && target < 0; i++) {
            if (cells[i] == 0 && Grid.sharesUnit(i, givenCell)) {
                target = i;
            }
        }
        game.setDigit(target, cells[givenCell]);
        assertTrue(game.conflicts().contains(target));
        assertTrue(game.conflicts().contains(givenCell));
    }

    @Test
    public void solvedWhenAllHintsApplied() {
        assertFalse(game.isSolved());
        for (int i = 0; i < Grid.CELLS; i++) {
            game.applyHint(i);
        }
        assertTrue(game.isSolved());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsInvalidDigit() {
        game.setDigit(emptyCell, 10);
    }
}
