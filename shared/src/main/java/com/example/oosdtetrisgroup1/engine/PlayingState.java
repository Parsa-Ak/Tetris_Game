package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.util.WallKickTable;

/// The game is actively running: the piece moves, rotates, ticks down, and locks.
final class PlayingState implements GameState {

    @Override
    public boolean moveLeft(Game game) {
        if (game.getBoard().isValidPosition(game.getCurrentPiece(), game.getPieceX() - 1, game.getPieceY())) {
            game.setPieceX(game.getPieceX() - 1);
            return true;
        }
        return false;
    }

    @Override
    public boolean moveRight(Game game) {
        if (game.getBoard().isValidPosition(game.getCurrentPiece(), game.getPieceX() + 1, game.getPieceY())) {
            game.setPieceX(game.getPieceX() + 1);
            return true;
        }
        return false;
    }

    /// Uses the SRS wall kick tables: after rotating, it tries a short sequence
    /// of offsets (in place first, then nudged) so rotations near walls, the
    /// floor, or other blocks succeed whenever there's a legal spot for them.
    @Override
    public boolean rotate(Game game) {
        if (game.getCurrentPiece().getType() == TetronimoType.O) return false;

        TetronimoShape rotated = game.getCurrentPiece().rotate();
        int[][] kicks = WallKickTable.getKicks(game.getCurrentPiece().getType(), game.getRotationState());
        for (int[] kick : kicks) {
            int newX = game.getPieceX() + kick[0];
            int newY = game.getPieceY() + kick[1];
            if (game.getBoard().isValidPosition(rotated, newX, newY)) {
                game.setCurrentPiece(rotated);
                game.setPieceX(newX);
                game.setPieceY(newY);
                game.setRotationState((game.getRotationState() + 1) % 4);
                return true;
            }
        }
        return false;
    }

    @Override
    public TickResult tick(Game game) {
        Board board = game.getBoard();
        if (board.isValidPosition(game.getCurrentPiece(), game.getPieceX(), game.getPieceY() + 1)) {
            game.setPieceY(game.getPieceY() + 1);
            return TickResult.MOVED;
        }

        return lockCurrentPiece(game, board);
    }

    @Override
    public TickResult hardDrop(Game game) {
        Board board = game.getBoard();
        while (board.isValidPosition(game.getCurrentPiece(), game.getPieceX(), game.getPieceY() + 1)) {
            game.setPieceY(game.getPieceY() + 1);
        }
        return lockCurrentPiece(game, board);
    }

    /// Lock the current piece where it stands, clear any completed lines, and spawn
    /// the next piece. Shared by [#tick(Game)] (once gravity can't move it further)
    /// and [#hardDrop(Game)] (once it's been slammed to its landing row).
    private TickResult lockCurrentPiece(Game game, Board board) {
        board.lockPiece(game.getCurrentPiece(), game.getPieceX(), game.getPieceY());
        int cleared = board.clearFullLines();
        var delta = switch(cleared) {
            case 0 -> 0;
            case 1 -> 100;
            case 2 -> 300;
            case 3 -> 600;
            default -> 1000;
        };

        game.addScore(delta);
        game.addLinesCleared(cleared);
        game.spawnPiece(); // may transition the game to GameOverState if there's no room to spawn
        return TickResult.locked(cleared, game.isGameOver());
    }

    @Override
    public GameState pause() {
        return new PausedState();
    }

    @Override
    public GameState resume() {
        return this;
    }

    @Override
    public boolean isPaused() {
        return false;
    }

    @Override
    public boolean isGameOver() {
        return false;
    }
}
