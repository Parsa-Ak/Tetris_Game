package com.example.oosdtetrisgroup1.ai;

import com.example.oosdtetrisgroup1.engine.Board;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;

/**
 * Claude written AI Player
 */
public class AiPlayer {

    /// Scoring weights for the board-evaluation heuristic - how much the AI values
    /// clearing lines against keeping the stack low, flat, and free of holes. Different
    /// weights give the AI a different playing style even on an identical board/piece.
    /// Whatever profile is configured, [#getBestMove(Board,TetronimoShape)] backs off to
    /// [#DEFAULT] once its own stack climbs past halfway up the board, so a risk-tolerant
    /// profile digs itself out instead of topping out, then resumes once it's clear.
    public record Weights(double linesCleared, double bumpiness, double holes, double height) {
        // a well known heuristic for a "dumb" tetris ai, called the
        // Pierre Dellacherie / El-Tetris writeup.....
        /// Cautious play: keeps the stack low and hole-free, clears lines when convenient
        public static final Weights DEFAULT = new Weights(0.76, -0.18, -0.36, -0.51);

        /// Riskier play: chases line clears and tolerates a messier, taller stack to get them
        public static final Weights AGGRESSIVE = new Weights(1.5, -0.18, -0.05, -0.10);
    }

    private final Game game;
    private final Weights weights;

    public AiPlayer(Game game) {
        this(game, Weights.DEFAULT);
    }

    /// Create an AI player bound to a game, using the given scoring weights
    public AiPlayer(Game game, Weights weights) {
        this.game = game;
        this.weights = weights;
    }

    /// Create an AI player not bound to any local game, for use by a server that
    /// only ever computes moves from a supplied board/piece
    public AiPlayer() {
        this(Weights.DEFAULT);
    }

    /// Create an AI player not bound to any local game, using the given scoring weights
    public AiPlayer(Weights weights) {
        this.game = null;
        this.weights = weights;
    }

    /// Get the best move for this piece
    /// @return The best move
    public Move getBestMove() {
        if (game == null) {
            throw new IllegalStateException("AiPlayer has no game; use getBestMove(Board, TetronimoShape) instead");
        }
        return getBestMove(game.getBoard(), game.getCurrentPiece());
    }

    /// Calculate the best move for the current piece on the current board. If this
    /// player's own stack has climbed past halfway up the board, scores moves with the
    /// cautious [Weights#DEFAULT] profile instead of the configured one, regardless of
    /// what that is - see [Weights].
    /// @param board The current board being played
    /// @param currentPiece The current piece being dropped
    /// @return The best move that could be found
    public Move getBestMove(Board board, TetronimoShape currentPiece) {
        Weights activeWeights = stackExceedsHalfHeight(board) ? Weights.DEFAULT : weights;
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
                double score = score(simulated, linesCleared, activeWeights);

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = new Move(rotations, x);
                }
            }

            rotatePiece = rotatePiece.rotate();
        }

        return bestMove;
    }

    /// True once the tallest column has climbed past the halfway point of the board -
    /// the trigger for backing off to the cautious [Weights#DEFAULT] weights regardless
    /// of the configured profile.
    private boolean stackExceedsHalfHeight(Board board) {
        return maxColumnHeight(board) > board.getHeight() / 2;
    }

    /// The height of the tallest column
    /// @param board The current board
    /// @return The height of the tallest column, in rows
    private int maxColumnHeight(Board board) {
        int max = 0;
        for (int height : columnHeights(board)) {
            max = Math.max(max, height);
        }
        return max;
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
    /// @param weights The weights to score this move with
    /// @return A weighted value for the current move made
    private double score(Board board, int linesCleared, Weights weights) {
        return weights.height() * aggregateHeight(board)
                + weights.linesCleared() * linesCleared
                + weights.holes() * holes(board)
                + weights.bumpiness() * bumpiness(board);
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
