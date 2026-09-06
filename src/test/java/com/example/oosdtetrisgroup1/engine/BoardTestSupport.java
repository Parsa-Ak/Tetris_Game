package com.example.oosdtetrisgroup1.engine;

import java.lang.reflect.Field;

/** Test-only: pokes board state directly for test setup. Never shipped in the production build. */
public final class BoardTestSupport {
    private BoardTestSupport() {}

    public static void loadState(Board board, int[][] data) {
        if (data.length != board.getHeight()) {
            throw new IllegalArgumentException("Invalid row height");
        }
        try {
            Field gridField = Board.class.getDeclaredField("grid");
            gridField.setAccessible(true);
            int[][] grid = (int[][]) gridField.get(board);
            for (int row = 0; row < board.getHeight(); row++) {
                if (data[row].length != board.getWidth()) {
                    throw new IllegalArgumentException("Invalid column length");
                }
                System.arraycopy(data[row], 0, grid[row], 0, board.getWidth());
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to load test board state", e);
        }
    }
}
