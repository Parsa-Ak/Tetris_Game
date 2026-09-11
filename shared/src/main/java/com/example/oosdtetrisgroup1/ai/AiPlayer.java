package com.example.oosdtetrisgroup1.ai;

import com.example.oosdtetrisgroup1.engine.Board;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;

/**
 * Claude written AI Player
 */
public class AiPlayer {

    // these are a well known heuristic for a "dumb" tetris ai
    // called the Pierre Dellacherie / El-Tetris writeup.....
    private static final double LINES_CLEARED_WEIGHT = 0.76;
    private static final double BUMPINESS_WEIGHT = -0.18;
    private static final double HOLES_WEIGHT = -0.36;
    private static final double HEIGHT_WEIGHT = -0.51;

    private final Game game;

    public AiPlayer(Game game) {
        this.game = game;
    }

    /// Create an AI player not bound to any local game, for use by a server that
    /// only ever computes moves from a supplied board/piece
    public AiPlayer() {
        this.game = null;
    }

    /// Get the best move for this piece
    /// @return The best move
    public Move getBestMove() {
        if (game == null) {
            throw new IllegalStateException("AiPlayer has no game; use getBestMove(Board, TetronimoShape) instead");
        }
        return getBestMove(game.getBoard(), game.getCurrentPiece());
    }

    /// Calculate the best move for the current piece on the current board
    /// @param board The current board being played
    /// @param currentPiece The current piece being dropped
    /// @return The best move that could be found
    public Move getBestMove(Board board, TetronimoShape currentPiece) {
        Move bestMove = null;
        var bestScore = Double.NEGATIVE_INFINITY;
        var rotatePiece = currentPiece;
        for (int rotations = 0; rotations < 4; rotations++) {
            var cols = rotatePiece.getBlocks()[0].length;
            for (var x = -(cols - 1); x < board.getWidth(); x++) {
                var landingY = findLandingY(board, rotatePiece, x);
                if (landingY == null) continue;

                Board simulated = board.copy();
                simulated.lockPiece(rotatePiece, x, landingY);
                int linesCleared = simulated.clearFullLines();
                double score = score(simulated, linesCleared);

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = new Move(rotations, x);
                }
            }

            rotatePiece = rotatePiece.rotate();
        }

        return bestMove;
    }

    /// Find the final y position on the board
    /// @param board The current board
    /// @param piece The falling piece
    /// @param x The current X position
    /// @return
    private Integer findLandingY(Board board, TetronimoShape piece, int x) {
        if (!board.isValidPosition(piece, x, 0)) {
            return null;
        }
        int y = 0;
        while (board.isValidPosition(piece, x, y + 1)) {
            y++;
        }
        return y;
    }

    /// Calculate the score for the move made
    /// @param board The current board
    /// @param linesCleared Total lines cleared for the move
    /// @return A weighted value for the current move made
    private double score(Board board, int linesCleared) {
        return HEIGHT_WEIGHT * aggregateHeight(board)
                + LINES_CLEARED_WEIGHT * linesCleared
                + HOLES_WEIGHT * holes(board)
                + BUMPINESS_WEIGHT * bumpiness(board);
    }

    /// Calculate the height of every column into a single number
    /// @param board The current board
    /// @return Total amount of empty cells high
    private int aggregateHeight(Board board) {
        int total = 0;
        for (int height : columnHeights(board)) {
            total += height;
        }
        return total;
    }

    /// Return an array of x positions with the amount of empty cells in each column
    /// @param board The current game board
    /// @return An array of rows with how many empty cells per column
    private int[] columnHeights(Board board) {
        int[] heights = new int[board.getWidth()];
        for (int column = 0; column < board.getWidth(); column++) {
            int row = 0;
            while (row < board.getHeight() && board.getCell(row, column) == Board.EMPTY_CELL) {
                row++;
            }
            heights[column] = board.getHeight() - row;
        }
        return heights;
    }

    /// Calculates how jagged the top of the playing area is
    /// @param board The current board
    /// @return A number of how bumpy the skyline is - 0 means it's flat
    private int bumpiness(Board board) {
        int[] heights = columnHeights(board);
        int total = 0;
        for (int column = 0; column < heights.length - 1; column++) {
            total += Math.abs(heights[column] - heights[column + 1]);
        }
        return total;
    }

    /// Calculates empty cells that are under a shape
    /// @param board The current board
    /// @return The number of empty cells trapped
    private int holes(Board board) {
        int total = 0;
        for (int column = 0; column < board.getWidth(); column++) {
            boolean seenFilled = false;
            for (int row = 0; row < board.getHeight(); row++) {
                int cell = board.getCell(row, column);
                if (cell != Board.EMPTY_CELL) {
                    seenFilled = true;
                } else if (seenFilled) {
                    total++;
                }
            }
        }
        return total;
    }
}
