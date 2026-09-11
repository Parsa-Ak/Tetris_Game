package com.example.oosdtetrisgroup1.engine;

/// Outcome of a single Game.tick() call
///
/// @param moved         the current piece moved down one row this tick
/// @param locked        the current piece locked in place this tick
/// @param linesCleared  lines cleared this tick (0 if locked without clearing, or not locked)
/// @param gameOver      the game transitioned to game-over this tick
public record TickResult(boolean moved, boolean locked, int linesCleared, boolean gameOver) {

    static final TickResult NO_OP = new TickResult(false, false, 0, false);
    static final TickResult MOVED = new TickResult(true, false, 0, false);

    static TickResult locked(int linesCleared, boolean gameOver) {
        return new TickResult(false, true, linesCleared, gameOver);
    }
}
