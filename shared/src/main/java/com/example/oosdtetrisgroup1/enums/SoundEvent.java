package com.example.oosdtetrisgroup1.enums;

public enum SoundEvent {
    MOVE,
    DOWN,
    ROTATE,
    LOCK,
    LINE_CLEAR,
    TETRIS,
    GAME_OVER;

    /// Decide which lock-related sound corresponds to a completed lock
    ///
    /// @param linesCleared The number of lines cleared by the lock (0 if none)
    /// @return The sound event to play
    public static SoundEvent forLinesCleared(int linesCleared) {
        if (linesCleared >= 4) return TETRIS;
        if (linesCleared > 0) return LINE_CLEAR;
        return LOCK;
    }
}
