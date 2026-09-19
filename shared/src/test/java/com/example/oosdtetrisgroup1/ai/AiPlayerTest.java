package com.example.oosdtetrisgroup1.ai;

import com.example.oosdtetrisgroup1.engine.Board;
import com.example.oosdtetrisgroup1.engine.BoardTestSupport;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.engine.TickResult;
import com.example.oosdtetrisgroup1.enums.TetronimoType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class AiPlayerTest {

    // Game.spawnPiece() always spawns at x=3 with a random type, so tests that need a
    // specific shape just reroll until they get it. ~1/7 chance per attempt.
    private static Game gameWithPiece(TetronimoType type, int width, int height) {
        for (int i = 0; i < 500; i++) {
            Game game = new Game(width, height);
            if (game.getCurrentPiece().getType() == type && !game.isGameOver()) {
                return game;
            }
        }
        throw new IllegalStateException("Could not spawn a " + type + " piece after 500 tries");
    }

    private static int[][] emptyBoard(int height, int width) {
        int[][] data = new int[height][width];
        for (int[] row : data) {
            Arrays.fill(row, Board.EMPTY_CELL);
        }
        return data;
    }

    @Test
    void getBestMoveReturnsAValidPlacementOnAnEmptyBoard() {
        Game game = new Game(10, 20);

        Move move = new AiPlayer(game).getBestMove();

        assertNotNull(move);
        assertTrue(move.rotations() >= 0 && move.rotations() < 4);
        assertTrue(move.targetx() > -4 && move.targetx() < 10);
    }

    @Test
    void getBestMoveReturnsNullWhenNoPlacementFitsAnywhere() {
        Game game = new Game(4, 4);
        int[][] data = new int[4][4];
        for (int[] row : data) {
            Arrays.fill(row, 1); // completely packed, no empty cell anywhere
        }
        BoardTestSupport.loadState(game.getBoard(), data);

        Move move = new AiPlayer(game).getBestMove();

        assertNull(move);
    }

    @Test
    void getBestMoveFillsAndClearsAnAvailableGap() {
        // Width must be >= 5: the O piece spawns at x=3 and is 2 wide, so a width-4 board
        // would make every O spawn an instant game-over, and gameWithPiece would never find one.
        Game game = gameWithPiece(TetronimoType.O, 5, 4);
        int[][] data = emptyBoard(4, 5);
        // Bottom two rows are full except a 2-wide gap in columns 3,4 - exactly O-shaped.
        data[2][0] = 1; data[2][1] = 1; data[2][2] = 1;
        data[3][0] = 1; data[3][1] = 1; data[3][2] = 1;
        BoardTestSupport.loadState(game.getBoard(), data);

        Move move = new AiPlayer(game).getBestMove();
        assertEquals(0, move.rotations());
        assertEquals(3, move.targetx());

        TickResult result = game.movePiece(move);

        assertTrue(result.locked());
        assertEquals(2, result.linesCleared());
        assertEquals(200, game.getScore());
    }

    @Test
    void getBestMoveAvoidsBuryingCellsUnderAHighPlacement() {
        Game game = gameWithPiece(TetronimoType.O, 5, 6);
        Board board = game.getBoard();
        int[][] data = emptyBoard(6, 5);
        // A single elevated ledge in the last column. Landing there would rest high on the
        // ledge and bury empty cells underneath; columns 0-3 are flat, so a hole-free landing
        // spot is always available and the AI should never pick the ledge.
        data[2][4] = 1;
        BoardTestSupport.loadState(board, data);
        int holesBefore = countHoles(board);

        Move move = new AiPlayer(game).getBestMove();
        assertNotNull(move);
        game.movePiece(move);

        assertEquals(holesBefore, countHoles(board));
    }

    @Test
    void differentWeightsChooseDifferentMovesOnTheSameBoardAndPiece() {
        // A board with a genuine trade-off for the O piece: x=1 lands low and clean,
        // x=4 lands higher on a ledge and buries a cell. DEFAULT (holes/height-averse)
        // picks the safe spot; AGGRESSIVE (much less holes/height-averse) risks the ledge.
        int E = Board.EMPTY_CELL;
        int[][] data = {
                {E, E, E, E, E, E},
                {E, E, E, E, E, E},
                {E, E, E, E, E, E},
                {E, E, E, E, E, E},
                {E, E, E, E, E, E},
                {1, E, E, 1, E, E},
                {1, 1, 1, 1, E, E},
                {1, 1, E, E, E, E},
                {1, 1, E, 1, E, E},
                {E, 1, 1, 1, 1, E},
        };
        Game game = gameWithPiece(TetronimoType.O, 6, 10);
        BoardTestSupport.loadState(game.getBoard(), data);

        Move defaultMove = new AiPlayer(game, AiPlayer.Weights.DEFAULT).getBestMove();
        Move aggressiveMove = new AiPlayer(game, AiPlayer.Weights.AGGRESSIVE).getBestMove();

        assertEquals(1, defaultMove.targetx());
        assertEquals(4, aggressiveMove.targetx());
    }

    @Test
    void aggressiveBacksOffToDefaultOnceItsStackExceedsHalfTheBoard() {
        // Same trade-off as above (safe x=1 vs risky/hole-burying x=4), but stacked one
        // row higher so the tallest column (6, at column 3) exceeds half of this 10-row
        // board. AGGRESSIVE should back off and match DEFAULT's safe choice instead of
        // picking the ledge.
        int E = Board.EMPTY_CELL;
        int[][] data = {
                {E, E, E, E, E, E},
                {E, E, E, E, E, E},
                {E, E, E, E, E, E},
                {E, E, E, E, E, E},
                {1, E, E, 1, E, E},
                {1, 1, 1, 1, E, E},
                {1, 1, E, E, E, E},
                {1, 1, E, 1, E, E},
                {E, 1, 1, 1, 1, E},
                {E, 1, 1, 1, 1, E},
        };
        Game game = gameWithPiece(TetronimoType.O, 6, 10);
        BoardTestSupport.loadState(game.getBoard(), data);

        Move defaultMove = new AiPlayer(game, AiPlayer.Weights.DEFAULT).getBestMove();
        Move aggressiveMove = new AiPlayer(game, AiPlayer.Weights.AGGRESSIVE).getBestMove();

        assertEquals(defaultMove.targetx(), aggressiveMove.targetx());
    }

    // Mirrors AiPlayer's private holes() heuristic, using only Board's public API.
    private static int countHoles(Board board) {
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
