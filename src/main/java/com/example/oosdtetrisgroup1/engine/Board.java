package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.model.Tetronimo;

public class Board {

    private final int width;
    private final int height;
    private final int[][] grid;

    public Board(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new int[height][width];
    }

    public boolean isValidPosition(Tetronimo piece, int x, int y) {
        int[][] m = piece.getBlocks();
        for (int r = 0; r < m.length; r++) {
            for (int c = 0; c < m[r].length; c++) {
                if (m[r][c] != 0) {
                    int targetX = x + c;
                    int targetY = y + r;

                    if (targetX < 0 || targetX >= width || targetY >= height) {
                        return false;
                    }
                    if (targetY >= 0 && grid[targetY][targetX] != 0) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public void lockPiece(Tetronimo piece, int x, int y) {
        int[][] m = piece.getBlocks();
        for (int r = 0; r < m.length; r++) {
            for (int c = 0; c < m[r].length; c++) {
                if (m[r][c] != 0 && (y + r) >= 0) {
                    grid[y + r][x + c] = piece.getId();
                }
            }
        }
    }

    public int clearFullLines() {
        int linesCleared = 0;
        for (int r = height - 1; r >= 0; r--) {
            if (isLineFull(r)) {
                linesCleared++;
                shiftDownFrom(r);
                r++; // Check same index again after shift
            }
        }
        return linesCleared;
    }

    private boolean isLineFull(int row) {
        for (int c = 0; c < width; c++) {
            if (grid[row][c] == 0) return false;
        }
        return true;
    }

    private void shiftDownFrom(int row) {
        for (int y = row; y > 0; y--) {
            System.arraycopy(grid[y - 1], 0, grid[y], 0, width);
        }
        grid[0] = new int[width];
    }

    public int getCell(int r, int c) { return grid[r][c]; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
