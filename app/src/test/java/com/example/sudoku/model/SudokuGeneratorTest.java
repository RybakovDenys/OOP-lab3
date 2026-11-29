package com.example.sudoku.model;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Random;
import org.junit.Test;

public class SudokuGeneratorTest {

    @Test
    public void generatedPuzzleHasUniqueSolution() {
        Random random = new Random(7);
        for (Difficulty difficulty : Difficulty.values()) {
            Puzzle puzzle = SudokuGenerator.generate(difficulty, random);
            assertEquals(1, SudokuSolver.countSolutions(puzzle.getCells(), 2));
            assertArrayEquals(puzzle.getSolution(), SudokuSolver.solve(puzzle.getCells(), null));
        }
    }

    @Test
    public void clueCountFollowsDifficulty() {
        Random random = new Random(11);
        int easy = clues(SudokuGenerator.generate(Difficulty.EASY, random));
        int hard = clues(SudokuGenerator.generate(Difficulty.HARD, random));
        assertTrue(easy >= Difficulty.EASY.getClues());
        assertTrue(hard >= Difficulty.HARD.getClues());
        assertTrue(easy > hard);
    }

    @Test
    public void sameSeedGivesSamePuzzle() {
        Puzzle a = SudokuGenerator.generate(Difficulty.MEDIUM, new Random(5));
        Puzzle b = SudokuGenerator.generate(Difficulty.MEDIUM, new Random(5));
        assertArrayEquals(a.getCells(), b.getCells());
    }

    private static int clues(Puzzle puzzle) {
        int count = 0;
        for (int value : puzzle.getCells()) {
            if (value != 0) {
                count++;
            }
        }
        return count;
    }
}
