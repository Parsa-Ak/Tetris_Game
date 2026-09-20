package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.ai.Move;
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

    // Game.spawnPiece() picks a random type and centres it, so tests that need a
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
        int gridWidth = game.getCurrentPiece().getBlocks()[0].length;
        assertEquals((10 - gridWidth) / 2, game.getPieceX());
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
        // The narrowest piece (O) is 2 wide, so a 1-wide board has no room for anything.
        Game game = new Game(1, 20);
        assertTrue(game.isGameOver());
    }

    @Test
    void everyPieceTypeFitsOnANarrowBoard() {
        // gameWithPiece() skips game-over spawns, so reroll on type alone here.
        Set<TetronimoType> seen = EnumSet.noneOf(TetronimoType.class);
        for (int i = 0; i < 500 && seen.size() < TetronimoType.values().length; i++) {
            Game game = new Game(5, 15);
            TetronimoType type = game.getCurrentPiece().getType();
            seen.add(type);
            assertFalse(game.isGameOver(), type + " should spawn inside a 5-wide board");
        }
        assertEquals(EnumSet.allOf(TetronimoType.class), seen);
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
        int lockedX = game.getPieceX();

        game.tick();

        assertEquals(lockedPieceId, game.getBoard().getCell(0, lockedX));
        assertEquals(lockedPieceId, game.getBoard().getCell(1, lockedX));
        assertEquals(0, game.getPieceY());
    }

    @Test
    void tickClearsCompletedLinesAndAwardsScore() {
        Game game = gameWithPiece(TetronimoType.O, 5, 2);
        Board board = game.getBoard();
        // Fill everything except the two columns the incoming O piece will occupy (1,2).
        TetronimoShape filler = mock(TetronimoShape.class);
        when(filler.getBlocks()).thenReturn(new int[][]{{1, 0, 0, 1, 1}});
        when(filler.getId()).thenReturn(TetronimoType.I.ordinal());
        board.lockPiece(filler, 0, 0);
        board.lockPiece(filler, 0, 1);

        game.tick();

        assertEquals(200, game.getScore());
        assertEquals(2, game.getLinesCleared());
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < 5; c++) {
                assertEquals(Board.EMPTY_CELL, board.getCell(r, c));
            }
        }
    }

    @Test
    void currentLevelStartsAtTheConfiguredStartingLevelUntilLinesAreCleared() {
        Game game = new Game(10, 20, 3, new PieceQueue().newLane());

        assertEquals(3, game.getStartingLevel());
        assertEquals(3, game.getCurrentLevel());
        assertEquals(0, game.getLinesCleared());
    }

    @Test
    void validateCannotMovePieceLeftWhenGameIsPaused() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);
        int spawnX = game.getPieceX();
        game.pause();
        game.moveLeft();
        assertEquals(spawnX, game.getPieceX());
    }

    @Test
    void validateCannotMovePieceRightWhenGameIsPaused() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);
        int spawnX = game.getPieceX();
        game.pause();
        game.moveRight();
        assertEquals(spawnX, game.getPieceX());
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
        int spawnX = game.getPieceX();

        game.moveLeft();
        assertEquals(spawnX - 1, game.getPieceX());

        game.moveRight();
        assertEquals(spawnX, game.getPieceX());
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
    void movePieceReturnsNoOpWhenGameIsOver() {
        Game game = new Game(3, 20);
        while(!game.isGameOver()) {
            game.tick();
        }
        assertTrue(game.isGameOver());
        var result = game.movePiece(new Move(1,1));
        assertEquals(TickResult.NO_OP, result);
    }

    @Test
    void movePieceReturnsNoOpWhenGameIsPaused() {
        Game game = new Game(3, 20);
        game.pause();
        assertTrue(game.isPaused());
        var result = game.movePiece(new Move(1,1));
        assertEquals(TickResult.NO_OP, result);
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
    void rotateReturnsFalseWhenGameIsPaused() {
        Game game = new Game(3, 20);
        assertFalse(game.isPaused());
        game.pause();
        assertTrue(game.isPaused());
        assertFalse(game.rotate());
    }

    @Test
    void rotateReturnsFalseWhenGameIsOver() {
        Game game = new Game(3, 20);
        while(!game.isGameOver()) {
            game.tick();
        }
        assertTrue(game.isGameOver());
        assertFalse(game.rotate());
    }

    @Test
    void movesAndRotateAndTickAreNoOpsAfterGameOver() {
        Game game = new Game(1, 20);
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
    void hardDropSendsPieceStraightToItsLandingRowAndLocksIt() {
        Game game = gameWithPiece(TetronimoType.O, 10, 20);
        int lockedPieceId = game.getCurrentPiece().getId();
        int lockedX = game.getPieceX();

        TickResult result = game.hardDrop();

        assertTrue(result.locked());
        assertFalse(result.moved());
        assertEquals(lockedPieceId, game.getBoard().getCell(18, lockedX));
        assertEquals(lockedPieceId, game.getBoard().getCell(19, lockedX));
    }

    @Test
    void hardDropClearsCompletedLinesAndAwardsScore() {
        Game game = gameWithPiece(TetronimoType.O, 5, 2);
        Board board = game.getBoard();
        TetronimoShape filler = mock(TetronimoShape.class);
        when(filler.getBlocks()).thenReturn(new int[][]{{1, 0, 0, 1, 1}});
        when(filler.getId()).thenReturn(TetronimoType.I.ordinal());
        board.lockPiece(filler, 0, 0);
        board.lockPiece(filler, 0, 1);

        TickResult result = game.hardDrop();

        assertEquals(2, result.linesCleared());
        assertEquals(200, game.getScore());
    }

    @Test
    void hardDropIsSilentNoOpWhilePaused() {
        Game game = new Game(10, 20);
        int spawnY = game.getPieceY();
        game.pause();

        TickResult result = game.hardDrop();

        assertFalse(result.moved());
        assertFalse(result.locked());
        assertEquals(spawnY, game.getPieceY());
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

    @Test
    void movePieceShiftsPieceLeftToTargetColumnAndLocksIt() {
        Game game = gameWithPiece(TetronimoType.O, 10, 2);
        int lockedPieceId = game.getCurrentPiece().getId();

        TickResult result = game.movePiece(new Move(0, 0));

        assertTrue(result.locked());
        assertEquals(lockedPieceId, game.getBoard().getCell(0, 0));
        assertEquals(lockedPieceId, game.getBoard().getCell(1, 0));
    }

    @Test
    void movePieceShiftsPieceRightToTargetColumnAndLocksIt() {
        Game game = gameWithPiece(TetronimoType.O, 10, 2);
        int lockedPieceId = game.getCurrentPiece().getId();

        TickResult result = game.movePiece(new Move(0, 7));

        assertTrue(result.locked());
        assertEquals(lockedPieceId, game.getBoard().getCell(0, 7));
        assertEquals(lockedPieceId, game.getBoard().getCell(1, 7));
    }

    @Test
    void movePieceStopsShiftingWhenAnObstacleBlocksTheTargetColumn() {
        Game game = gameWithPiece(TetronimoType.O, 10, 2);
        int lockedPieceId = game.getCurrentPiece().getId();
        Board board = game.getBoard();
        // Block column 5 at the piece's spawn height so it can't be reached.
        board.lockPiece(mockShape(new int[][]{{1}}), 5, 0);
        board.lockPiece(mockShape(new int[][]{{1}}), 5, 1);

        TickResult result = game.movePiece(new Move(0, 8));

        assertTrue(result.locked());
        // Piece stayed at its spawn column (4) instead of reaching the blocked target.
        assertEquals(lockedPieceId, board.getCell(0, 4));
        assertEquals(lockedPieceId, board.getCell(1, 4));
        assertEquals(Board.EMPTY_CELL, board.getCell(0, 8));
        assertEquals(Board.EMPTY_CELL, board.getCell(1, 8));
    }

    @Test
    void movePieceAppliesRequestedRotationsBeforeLocking() {
        // Height 3 is exactly tall enough for a rotated T (3 rows) to fit with no room to fall further,
        // so it locks immediately after rotating, letting us inspect the rotated footprint.
        Game game = gameWithPiece(TetronimoType.T, 10, 3);
        int lockedPieceId = game.getCurrentPiece().getId();
        int spawnX = game.getPieceX();

        TickResult result = game.movePiece(new Move(1, spawnX));

        assertTrue(result.locked());
        Board board = game.getBoard();
        // Rotated (clockwise once) T occupies a vertical bar in column spawnX+1 plus one
        // extra block at column spawnX+2, row 1 - distinct from the unrotated spawn footprint.
        assertEquals(lockedPieceId, board.getCell(0, spawnX + 1));
        assertEquals(lockedPieceId, board.getCell(1, spawnX + 1));
        assertEquals(lockedPieceId, board.getCell(2, spawnX + 1));
        assertEquals(lockedPieceId, board.getCell(1, spawnX + 2));
        assertEquals(Board.EMPTY_CELL, board.getCell(0, spawnX + 2));
        assertEquals(Board.EMPTY_CELL, board.getCell(2, spawnX + 2));
    }

    @Test
    void movePieceIsNoOpWhenGameIsAlreadyOver() {
        Game game = new Game(1, 20);
        assertTrue(game.isGameOver());

        TickResult result = game.movePiece(new Move(1, 5));

        assertFalse(result.moved());
        assertFalse(result.locked());
        assertEquals(0, result.linesCleared());
    }

    @Test
    public void testResumeTogglesPauseState() {
        Game game = new Game(3, 20);
        assertFalse(game.isPaused());
        game.pause();
        assertTrue(game.isPaused());
        game.resume();
        assertFalse(game.isPaused());
    }

    private static TetronimoShape mockShape(int[][] blocks) {
        TetronimoShape shape = mock(TetronimoShape.class);
        when(shape.getBlocks()).thenReturn(blocks);
        when(shape.getId()).thenReturn(0);
        return shape;
    }
}
