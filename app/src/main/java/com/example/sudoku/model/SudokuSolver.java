package com.example.sudoku.model;

import java.util.Random;

public final class SudokuSolver {
    private static final int ALL_DIGITS = 0x1FF;

    private SudokuSolver() {
    }

    /** Returns one solution of the grid (0 marks an empty cell) or null if there is none. */
    public static int[] solve(int[] grid, Random random) {
        Search search = new Search(grid, random, 1);
        search.run();
        return search.first;
    }

    /** Counts solutions, stopping as soon as {@code limit} is reached. */
    public static int countSolutions(int[] grid, int limit) {
        Search search = new Search(grid, null, limit);
        search.run();
        return search.found;
    }

    private static final class Search {
        private final int[] grid;
        private final int[] rows = new int[Grid.SIZE];
        private final int[] cols = new int[Grid.SIZE];
        private final int[] boxes = new int[Grid.SIZE];
        private final Random random;
        private final int limit;
        private boolean valid = true;
        int found;
        int[] first;

        Search(int[] source, Random random, int limit) {
            if (source.length != Grid.CELLS) {
                throw new IllegalArgumentException("Grid must have " + Grid.CELLS + " cells");
            }
            this.grid = source.clone();
            this.random = random;
            this.limit = limit;
            for (int i = 0; i < Grid.CELLS; i++) {
                int digit = grid[i];
                if (digit == 0) {
                    continue;
                }
                if (digit < 0 || digit > Grid.SIZE || (candidates(i) & bit(digit)) == 0) {
                    valid = false;
                    return;
                }
                place(i, digit);
            }
        }

        void run() {
            if (valid) {
                step();
            }
        }

        private void step() {
            int best = -1;
            int bestMask = 0;
            int bestCount = Grid.SIZE + 1;
            for (int i = 0; i < Grid.CELLS; i++) {
                if (grid[i] != 0) {
                    continue;
                }
                int mask = candidates(i);
                int count = Integer.bitCount(mask);
                if (count == 0) {
                    return;
                }
                if (count < bestCount) {
                    best = i;
                    bestMask = mask;
                    bestCount = count;
                    if (count == 1) {
                        break;
                    }
                }
            }
            if (best == -1) {
                found++;
                if (first == null) {
                    first = grid.clone();
                }
                return;
            }
            int[] digits = digitsOf(bestMask);
            if (random != null) {
                shuffle(digits);
            }
            for (int digit : digits) {
                place(best, digit);
                step();
                remove(best, digit);
                if (found >= limit) {
                    return;
                }
            }
        }

        private int candidates(int index) {
            int used = rows[Grid.row(index)] | cols[Grid.col(index)] | boxes[Grid.box(index)];
            return ~used & ALL_DIGITS;
        }

        private void place(int index, int digit) {
            int b = bit(digit);
            grid[index] = digit;
            rows[Grid.row(index)] |= b;
            cols[Grid.col(index)] |= b;
            boxes[Grid.box(index)] |= b;
        }

        private void remove(int index, int digit) {
            int b = ~bit(digit);
            grid[index] = 0;
            rows[Grid.row(index)] &= b;
            cols[Grid.col(index)] &= b;
            boxes[Grid.box(index)] &= b;
        }

        private void shuffle(int[] values) {
            for (int i = values.length - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                int tmp = values[i];
                values[i] = values[j];
                values[j] = tmp;
            }
        }
    }

    private static int bit(int digit) {
        return 1 << (digit - 1);
    }

    private static int[] digitsOf(int mask) {
        int[] digits = new int[Integer.bitCount(mask)];
        int n = 0;
        for (int d = 1; d <= Grid.SIZE; d++) {
            if ((mask & bit(d)) != 0) {
                digits[n++] = d;
            }
        }
        return digits;
    }
}
