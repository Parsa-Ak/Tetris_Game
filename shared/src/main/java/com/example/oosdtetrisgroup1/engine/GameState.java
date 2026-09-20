package com.example.oosdtetrisgroup1.engine;

/// State pattern for [Game]: each phase of the game (playing, paused, game over)
/// implements its own answer to every player action, so `Game` no longer needs
/// `isPaused`/`isGameOver` guard clauses scattered through every method.
interface GameState {

    boolean moveLeft(Game game);

    boolean moveRight(Game game);

    boolean rotate(Game game);

    TickResult tick(Game game);

    /// Drop the current piece straight to its landing row and lock it immediately,
    /// instead of waiting for one [#tick(Game)] per row.
    TickResult hardDrop(Game game);

    /// @return the state to transition to when pause() is requested
    GameState pause();

    /// @return the state to transition to when resume() is requested
    GameState resume();

    boolean isPaused();

    boolean isGameOver();
}
