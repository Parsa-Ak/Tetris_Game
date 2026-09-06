package com.example.oosdtetrisgroup1.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TetrisConfigurationTest {

    @Test
    void defaultHasExpectedValues() {
        TetrisConfiguration config = TetrisConfiguration.DEFAULT;

        assertEquals(10, config.fieldWidth());
        assertEquals(20, config.fieldHeight());
        assertEquals(1, config.gameLevel());
        assertTrue(config.enableMusic());
        assertTrue(config.enableSoundEffects());
        assertFalse(config.aiPlay());
        assertFalse(config.extendedMode());
    }

    @Test
    void canonicalConstructorStoresAllFields() {
        TetrisConfiguration config = new TetrisConfiguration(15, 25, 3, false, true, true, false);

        assertEquals(15, config.fieldWidth());
        assertEquals(25, config.fieldHeight());
        assertEquals(3, config.gameLevel());
        assertFalse(config.enableMusic());
        assertTrue(config.enableSoundEffects());
        assertTrue(config.aiPlay());
        assertFalse(config.extendedMode());
    }

    @Test
    void withMusicChangesOnlyEnableMusic() {
        TetrisConfiguration original = new TetrisConfiguration(15, 25, 3, false, true, true, true);

        TetrisConfiguration updated = original.withMusic(true);

        assertEquals(new TetrisConfiguration(15, 25, 3, true, true, true, true), updated);
        assertFalse(original.enableMusic()); // original left untouched
    }

    @Test
    void withSoundEffectsChangesOnlyEnableSoundEffects() {
        TetrisConfiguration original = new TetrisConfiguration(15, 25, 3, true, false, true, true);

        TetrisConfiguration updated = original.withSoundEffects(true);

        assertEquals(new TetrisConfiguration(15, 25, 3, true, true, true, true), updated);
        assertFalse(original.enableSoundEffects()); // original left untouched
    }

    @Test
    void withMusicAndWithSoundEffectsReturnNewInstancesRatherThanMutating() {
        TetrisConfiguration original = TetrisConfiguration.DEFAULT;

        assertNotSame(original, original.withMusic(false));
        assertNotSame(original, original.withSoundEffects(false));
    }

    @Test
    void configurationsWithTheSameValuesAreEqual() {
        TetrisConfiguration a = new TetrisConfiguration(10, 20, 1, true, true, false, false);
        TetrisConfiguration b = new TetrisConfiguration(10, 20, 1, true, true, false, false);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
