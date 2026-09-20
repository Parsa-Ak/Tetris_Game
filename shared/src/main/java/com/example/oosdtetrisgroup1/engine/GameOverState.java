package com.example.oosdtetrisgroup1.engine;

/// The game has ended: every piece action is permanently a no-op.
///
/// `paused` and `gameOver` are independent in this game (pause() still flips
/// `isPaused()` even after the game has ended), so pausing here hands off to
/// [PausedGameOverState] rather than swallowing the request.
final class GameOverState implements GameState {

    @Override
    public boolean moveLeft(Game game) {
        return false;
    }

    @Override
    public boolean moveRight(Game game) {
        return false;
    }

    @Override
    public boolean rotate(Game game) {
        return false;
    }

    @Override
    public TickResult tick(Game game) {
        return TickResult.NO_OP;
    }

    @Override
    public TickResult hardDrop(Game game) {
        return TickResult.NO_OP;
    }

    @Override
    public GameState pause() {
        return new PausedGameOverState();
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
        return true;
    }
}
