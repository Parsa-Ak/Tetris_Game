package com.example.oosdtetrisgroup1.engine;

/// The game has ended and pause() was also called: every piece action is
/// permanently a no-op, same as [GameOverState], but `isPaused()` reports true.
/// Exists because `paused` and `gameOver` are independent flags in this game,
/// so game-over doesn't erase a pending pause the way [GameState#pause()]
/// otherwise would if the two were collapsed into one enum value.
final class PausedGameOverState implements GameState {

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
        return this;
    }

    @Override
    public GameState resume() {
        return new GameOverState();
    }

    @Override
    public boolean isPaused() {
        return true;
    }

    @Override
    public boolean isGameOver() {
        return true;
    }
}
