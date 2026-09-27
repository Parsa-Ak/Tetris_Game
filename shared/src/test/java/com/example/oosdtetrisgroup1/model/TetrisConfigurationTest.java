package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.TickConstants;
import com.example.oosdtetrisgroup1.enums.PlayerMode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TetrisConfigurationTest {

    @Test
    void defaultHasExpectedValues() {
        TetrisConfiguration config = TetrisConfiguration.DEFAULT;

        assertEquals(10, config.fieldWidth());
        assertEquals(20, config.fieldHeight());
        assertEquals(1, config.gameLevel());
        assertTrue(config.enableMusic());
        assertTrue(config.enableSoundEffects());
        assertFalse(config.extendedMode());
        assertEquals(PlayerMode.HUMAN, config.playerOneMode());
        assertEquals(PlayerMode.AI, config.playerTwoMode());
    }

    @Test
    void canonicalConstructorStoresAllFields() {
        TetrisConfiguration config = new TetrisConfiguration(15, 25, 3, false, true, true, PlayerMode.HUMAN, PlayerMode.EXTERNAL,"localhost", 5050, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, false);

        assertEquals(15, config.fieldWidth());
        assertEquals(25, config.fieldHeight());
        assertEquals(3, config.gameLevel());
        assertFalse(config.enableMusic());
        assertTrue(config.enableSoundEffects());
        assertTrue(config.extendedMode());
        assertEquals(PlayerMode.HUMAN, config.playerOneMode());
        assertEquals(PlayerMode.EXTERNAL, config.playerTwoMode());
        assertEquals("localhost", config.aiServerHost());
        assertEquals(5050, config.aiServerPort());
    }

    @Test
    void withMusicChangesOnlyEnableMusic() {
        TetrisConfiguration original = new TetrisConfiguration(15, 25, 3, false, true, true, PlayerMode.HUMAN, PlayerMode.AI, "localhost", 5050, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, false);

        TetrisConfiguration updated = original.withMusic(true);

        assertEquals(new TetrisConfiguration(15, 25, 3, true, true, true, PlayerMode.HUMAN, PlayerMode.AI, "localhost", 5050, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, false), updated);
        assertFalse(original.enableMusic()); // original left untouched
    }

    @Test
    void withSoundEffectsChangesOnlyEnableSoundEffects() {
        TetrisConfiguration original = new TetrisConfiguration(15, 25, 3, true, false, true, PlayerMode.HUMAN, PlayerMode.AI, "localhost", 5050, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, false);

        TetrisConfiguration updated = original.withSoundEffects(true);

        assertEquals(new TetrisConfiguration(15, 25, 3, true, true, true, PlayerMode.HUMAN, PlayerMode.AI, "localhost", 5050, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, false), updated);
        assertFalse(original.enableSoundEffects()); // original left untouched
    }

    @Test
    void withMusicAndWithSoundEffectsReturnNewInstancesRatherThanMutating() {
        TetrisConfiguration original = TetrisConfiguration.DEFAULT;

        assertNotSame(original, original.withMusic(false));
        assertNotSame(original, original.withSoundEffects(false));
    }

    @Test
    void haveAiPlayerIsTrueOnlyWhenNeitherPlayerIsHuman() {
        TetrisConfiguration bothAi = new TetrisConfiguration(10, 20, 1, true, true, false, PlayerMode.AI, PlayerMode.AI, "localhost", 5050, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, false);
        TetrisConfiguration oneHuman = new TetrisConfiguration(10, 20, 1, true, true, false, PlayerMode.HUMAN, PlayerMode.AI, "localhost", 5050, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, false);

        assertTrue(bothAi.haveAiPlayer());
        assertFalse(oneHuman.haveAiPlayer());
    }

    @Test
    void otherCopiersPreserveCustomSpeeds() {
        TetrisConfiguration updated = TetrisConfiguration.DEFAULT
                .withLevelOneSpeed(300_000_000L)
                .withLevelTenSpeed(100_000_000L)
                .withFieldWidth(12)
                .withGameLevel(5);

        assertEquals(300_000_000L, updated.levelOneSpeed());
        assertEquals(100_000_000L, updated.levelTenSpeed());
    }

    @Test
    void configurationsWithTheSameValuesAreEqual() {
        TetrisConfiguration a = new TetrisConfiguration(10, 20, 1, true, true, false, PlayerMode.HUMAN, PlayerMode.AI, "localhost", 5050, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, false);
        TetrisConfiguration b = new TetrisConfiguration(10, 20, 1, true, true, false, PlayerMode.HUMAN, PlayerMode.AI, "localhost", 5050, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, false);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
