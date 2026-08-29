package com.example.oosdtetrisgroup1.ai;

import com.example.oosdtetrisgroup1.engine.Board;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;

/**
 * Claude written AI Player
 */
public class AiPlayer {

    private static final double LINES_CLEARED_WEIGHT = 0.76;
    private static final double BUMPINESS_WEIGHT = -0.18;
    private static final double HOLES_WEIGHT = -0.36;
    private static final double HEIGHT_WEIGHT = -0.51;

    private final Game game;

    public AiPlayer(Game game) {
        this.game = game;
    }

    public Move getBestMove() {
        return getBestMove(game.getBoard(), game.getCurrentPiece());
    }

    private Move getBestMove(Board board, TetronimoShape currentPiece) {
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

    private double score(Board board, int linesCleared) {
        return HEIGHT_WEIGHT * aggregateHeight(board)
                + LINES_CLEARED_WEIGHT * linesCleared
                + HOLES_WEIGHT * holes(board)
                + BUMPINESS_WEIGHT * bumpiness(board);
    }

    private int aggregateHeight(Board board) {
        int total = 0;
        for (int height : columnHeights(board)) {
            total += height;
        }
        return total;
    }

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

    private int bumpiness(Board board) {
        int[] heights = columnHeights(board);
        int total = 0;
        for (int column = 0; column < heights.length - 1; column++) {
            total += Math.abs(heights[column] - heights[column + 1]);
        }
        return total;
    }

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
