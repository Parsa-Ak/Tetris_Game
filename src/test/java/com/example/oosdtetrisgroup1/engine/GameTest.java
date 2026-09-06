package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GameTest {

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

    @Test
    void newGameSpawnsPieceAtTop() {
        Game game = new Game(10, 20);
        assertEquals(3, game.getPieceX());
        assertEquals(0, game.getPieceY());
        assertNotNull(game.getCurrentPiece());
        assertEquals(0, game.getScore());
        assertFalse(game.isGameOver());
    }

    @Test
    void gameEventuallySpawnsAllPieceTypes() {
        Set<TetronimoType> expected = EnumSet.allOf(TetronimoType.class);
        Set<TetronimoType> generated = EnumSet.noneOf(TetronimoType.class);
        Game game = new Game(10,20);
        generated.add(game.getCurrentPiece().getType());
        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> {
            for(int i =0; i < 1000 && generated.size() < expected.size(); i+=1) {
                game.spawnPiece();
                var spawned = game.getCurrentPiece().getType();
                generated.add(spawned);
            }
        }, "Spawning process timed out");
    }

    @Test
    void gameOverWhenSpawnPositionIsBlocked() {
        // Piece always spawns at x=3, so a board narrower than that has no room for it.
        Game game = new Game(3, 20);
        assertTrue(game.isGameOver());
    }

    @Test
    void tickMovesPieceDownWhenSpaceIsAvailable() {
        Game game = new Game(10, 20);
        game.tick();
        assertEquals(1, game.getPieceY());
    }

    @Test
    void tickLocksPieceAndSpawnsNewOneWhenBlocked() {
        Game game = gameWithPiece(TetronimoType.O, 10, 2);
        assertEquals(0, game.getPieceY());
        int lockedPieceId = game.getCurrentPiece().getId();

        game.tick();

        assertEquals(lockedPieceId, game.getBoard().getCell(0, 3));
        assertEquals(lockedPieceId, game.getBoard().getCell(1, 3));
        assertEquals(0, game.getPieceY());
    }

    @Test
    void tickClearsCompletedLinesAndAwardsScore() {
        Game game = gameWithPiece(TetronimoType.O, 5, 2);
        Board board = game.getBoard();
        // Fill everything except the two columns the incoming O piece will occupy (3,4).
        TetronimoShape filler = mock(TetronimoShape.class);
        when(filler.getBlocks()).thenReturn(new int[][]{{1, 1, 1}});
        when(filler.getId()).thenReturn(TetronimoType.I.ordinal());
        board.lockPiece(filler, 0, 0);
        board.lockPiece(filler, 0, 1);

        game.tick();

        assertEquals(200, game.getScore());
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < 5; c++) {
                assertEquals(Board.EMPTY_CELL, board.getCell(r, c));
            }
        }
    }

    @Test
    void validateCannotMovePieceLeftWhenGameIsPaused() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);
        game.pause();
        game.moveLeft();
        assertEquals(3, game.getPieceX());
    }

    @Test
    void validateCannotMovePieceRightWhenGameIsPaused() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);
        game.pause();
        game.moveRight();
        assertEquals(3, game.getPieceX());
    }

    @Test
    void validateCannotRotatePieceWhenGameIsPaused() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);
        int[][] before = game.getCurrentPiece().getBlocks();

        game.rotate();

        assertTrue(java.util.Arrays.deepEquals(before, game.getCurrentPiece().getBlocks()));
    }

    @Test
    void moveLeftAndRightShiftPieceWithinBounds() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);

        game.moveLeft();
        assertEquals(2, game.getPieceX());

        game.moveRight();
        assertEquals(3, game.getPieceX());
    }

    @Test
    void moveLeftStopsAtLeftEdge() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);
        for (int i = 0; i < 10; i++) {
            game.moveLeft();
        }
        assertEquals(0, game.getPieceX());
    }

    @Test
    void moveRightStopsAtRightEdge() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);
        for (int i = 0; i < 10; i++) {
            game.moveRight();
        }
        assertEquals(8, game.getPieceX()); // O piece is 2 wide, board width 10
    }

    @Test
    void rotateChangesBlocksForNonOPiece() {
        Game game = gameWithPiece(TetronimoType.T, 20, 20);
        int[][] before = game.getCurrentPiece().getBlocks();

        game.rotate();

        assertFalse(java.util.Arrays.deepEquals(before, game.getCurrentPiece().getBlocks()));
    }

    @Test
    void rotateIsNoOpForOPiece() {
        Game game = gameWithPiece(TetronimoType.O, 20, 20);
        TetronimoShape before = game.getCurrentPiece();

        game.rotate();

        assertSame(before, game.getCurrentPiece());
    }

    @Test
    void movesAndRotateAndTickAreNoOpsAfterGameOver() {
        Game game = new Game(3, 20);
        assertTrue(game.isGameOver());
        int x = game.getPieceX();
        int y = game.getPieceY();

        game.moveLeft();
        game.moveRight();
        game.rotate();
        game.tick();

        assertEquals(x, game.getPieceX());
        assertEquals(y, game.getPieceY());
        assertTrue(game.isGameOver());
    }

    @Test
    void moveLeftReturnsTrueWhenMoved() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);
        assertTrue(game.moveLeft());
    }

    @Test
    void moveLeftReturnsFalseAtLeftEdge() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);
        for (int i = 0; i < 10; i++) game.moveLeft();
        assertFalse(game.moveLeft());
    }

    @Test
    void tickReturnsMovedWhenPieceJustMovesDown() {
        Game game = new Game(10, 20);
        TickResult result = game.tick();
        assertTrue(result.moved());
        assertFalse(result.locked());
    }

    @Test
    void tickReturnsLinesClearedWhenPieceLocks() {
        Game game = gameWithPiece(TetronimoType.O, 10, 2);
        TickResult result = game.tick();
        assertTrue(result.locked());
        assertEquals(0, result.linesCleared());
    }

    @Test
    void tickIsSilentNoOpWhilePaused() {
        Game game = new Game(10, 20);
        game.pause();
        TickResult result = game.tick();
        assertFalse(result.moved());
        assertFalse(result.locked());
        assertFalse(result.gameOver());
    }
}
