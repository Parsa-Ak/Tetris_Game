package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.ai.AiPlayer;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.engine.PieceQueue;
import com.example.oosdtetrisgroup1.enums.PlayerMode;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/// Verifies the level-based fall-speed curve: 680ms at level 1, 180ms at level 10,
/// linear in between, clamped at 180ms beyond level 10 - including when a game is
/// *started* at a level other than 1, per [Game#getStartingLevel()].
class PlayerRuntimeTest {

    @Test
    void level1TicksEvery680ms() {
        assertTicksAt(runtimeStartingAtLevel(1), 680_000_000L);
    }

    @Test
    void level5TicksAtTheInterpolatedInterval() {
        assertTicksAt(runtimeStartingAtLevel(5), 457_777_778L);
    }

    @Test
    void level10TicksEvery180ms() {
        assertTicksAt(runtimeStartingAtLevel(10), 180_000_000L);
    }

    @Test
    void levelsBeyond10ClampToTheFastestTick() {
        assertTicksAt(runtimeStartingAtLevel(15), 180_000_000L);
    }

    private PlayerRuntime runtimeStartingAtLevel(int level) {
        Game game = new Game(10, 20, level, new PieceQueue().newLane());
        return new PlayerRuntime(game, PlayerMode.HUMAN, TetrisConfiguration.DEFAULT, AiPlayer.Weights.DEFAULT, "test");
    }

    private void assertTicksAt(PlayerRuntime runtime, long expectedIntervalNanos) {
        assertNull(runtime.tick(expectedIntervalNanos - 1), "should not tick before the interval elapses");
        assertNotNull(runtime.tick(expectedIntervalNanos), "should tick once the interval elapses");
    }
}
