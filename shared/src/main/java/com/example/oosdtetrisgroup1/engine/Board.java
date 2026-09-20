package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;

import java.util.Arrays;

/// This represents the tetris playing board
/// it is a grid of rows and columns
public class Board {

    /// The value used in the grid to represent an empty cell
    public static final int EMPTY_CELL = -1;

    private final int width;
    private final int height;
    private final int[][] grid;

    /// Create a new board for the tetris game
    ///
    /// @param totalColumns The width of the board
    /// @param totalHeight  The height of the board
    public Board(int totalColumns, int totalHeight) {
        this.width = totalColumns;
        this.height = totalHeight;
        this.grid = new int[totalHeight][totalColumns];
        for (int[] row : grid) {
            Arrays.fill(row, EMPTY_CELL);
        }
    }

    /// Reconstruct a board from a wire-transferred grid snapshot
    ///
    /// @param totalColumns The width of the board
    /// @param totalHeight The height of the board
    /// @param grid The grid state to reconstruct into this board
    public Board(int totalColumns, int totalHeight, int[][] grid) {
        this.width = totalColumns;
        this.height = totalHeight;
        this.grid = grid;
    }

    /// This method validates if the given piece can be placed at
    ///
    /// @param piece  The piece to test
    /// @param x      The x (column) position to place into
    /// @param y      The y (row) position to place into
    /// @return True if piece can be placed, false otherwise
    public boolean isValidPosition(TetronimoShape piece, int x, int y) {
        int[][] blocks = piece.getBlocks();
        for (int row = 0; row < blocks.length; row++) {
            for (int column = 0; column < blocks[row].length; column++) {
                if (blocks[row][column] != 0) {
                    int targetX = x + column;
                    int targetY = y + row;

                    if (targetX < 0 || targetX >= width || targetY >= height) {
                        return false;
                    }
                    if (targetY >= 0 && grid[targetY][targetX] != EMPTY_CELL) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /// Compute the row the piece would land on if dropped straight down from (x, y)
    ///
    /// @param piece The piece to test
    /// @param x     The x (column) position of the piece
    /// @param y     The y (row) position to start dropping from
    /// @return The y (row) position the piece would land on
    public int dropDistance(TetronimoShape piece, int x, int y) {
        while (isValidPosition(piece, x, y + 1)) {
            y++;
        }
        return y;
    }

    /// Lock the given piece at the specified position
    ///
    /// @param piece The piece to lock into the grid
    /// @param x     The x (column) position to lock into
    /// @param y     The y (row) position to lock into
    public void lockPiece(TetronimoShape piece, int x, int y) {
        int[][] blocks = piece.getBlocks();
        for (int row = 0; row < blocks.length; row++) {
            for (int column = 0; column < blocks[row].length; column++) {
                if (blocks[row][column] != 0 && (y + row) >= 0) {
                    grid[y + row][x + column] = piece.getId();
                }
            }
        }
    }

    /// Search for any lines that are full and clear them from the playing grid
    ///
    /// @return the number of lines cleared
    public int clearFullLines() {
        int linesCleared = 0;
        for (int row = height - 1; row >= 0; row -= 1) {
            if (isLineFull(row)) {
                linesCleared += 1;
                shiftDownFrom(row);
                row += 1; // Check same index again after shift
            }
        }
        return linesCleared;
    }

    /// Check if the given row is full
    ///
    /// @param row the row number to check
    /// @return True if full, false otherwise
    private boolean isLineFull(int row) {
        for (int column = 0; column < width; column++) {
            if (grid[row][column] == EMPTY_CELL) return false;
        }
        return true;
    }

    /// Shift the pieces down from the given row
    ///
    /// @param row The row to shift down
    private void shiftDownFrom(int row) {
        for (int currentRow = row; currentRow > 0; currentRow -= 1) {
            System.arraycopy(grid[currentRow - 1], 0, grid[currentRow], 0, width);
        }
        Arrays.fill(grid[0], EMPTY_CELL);
    }

    /// Get the cell at the given row and column
    ///
    /// @param row    The row to fetch
    /// @param column The column to fetch
    /// @return The value of the piece in the given row. -1 if no piece and the ordinal for the TetronimoType for non-empty
    public int getCell(int row, int column) {
        return grid[row][column];
    }

    /// Get the width of the board
    ///
    /// @return The width of the board
    public int getWidth() {
        return width;
    }

    /// Get the height of the board
    ///
    /// @return The height of the board
    public int getHeight() {
        return height;
    }

    /// Get a copy of the board
    /// @return a copy of the current board
    public Board copy() {
        var clone = new Board(this.width, this.height);
        for(int row = 0; row < height; row++) {
            System.arraycopy(grid[row], 0, clone.grid[row], 0, width);
        }
        return clone;
    }
}
