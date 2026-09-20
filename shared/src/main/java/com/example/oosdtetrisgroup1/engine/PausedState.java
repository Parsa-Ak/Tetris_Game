package com.example.oosdtetrisgroup1.engine;

/// The game is paused: every piece action is a no-op until resumed.
final class PausedState implements GameState {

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
        return new PlayingState();
    }

    @Override
    public boolean isPaused() {
        return true;
    }

    @Override
    public boolean isGameOver() {
        return false;
    }
}
