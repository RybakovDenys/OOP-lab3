package com.example.sudoku.model;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.Random;
import org.junit.Test;

public class SudokuSolverTest {

    @Test
    public void solvesEmptyGrid() {
        int[] solution = SudokuSolver.solve(new int[Grid.CELLS], new Random(42));
        assertNotNull(solution);
        assertEquals(0, new SudokuGame(new Puzzle(solution, solution)).conflicts().size());
    }

    @Test
    public void rejectsGridWithDuplicates() {
        int[] grid = new int[Grid.CELLS];
        grid[0] = 5;
        grid[1] = 5;
        assertNull(SudokuSolver.solve(grid, null));
        assertEquals(0, SudokuSolver.countSolutions(grid, 2));
    }

    @Test
    public void countsMultipleSolutionsUpToLimit() {
        assertEquals(2, SudokuSolver.countSolutions(new int[Grid.CELLS], 2));
    }

    @Test
    public void keepsGivenDigits() {
        int[] grid = new int[Grid.CELLS];
        grid[40] = 7;
        int[] solution = SudokuSolver.solve(grid, new Random(1));
        assertNotNull(solution);
        assertEquals(7, solution[40]);
    }

    @Test
    public void doesNotModifyInput() {
        int[] grid = new int[Grid.CELLS];
        int[] copy = grid.clone();
        SudokuSolver.solve(grid, new Random(3));
        assertArrayEquals(copy, grid);
    }
}
