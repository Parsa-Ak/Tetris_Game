package com.example.oosdtetrisgroup1.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SoundEventTest {
    @Test
    void zeroLinesClearedMeansLock() {
        assertEquals(SoundEvent.LOCK, SoundEvent.forLinesCleared(0));
    }

    @Test
    void oneToThreeLinesMeansLineClear() {
        assertEquals(SoundEvent.LINE_CLEAR, SoundEvent.forLinesCleared(1));
        assertEquals(SoundEvent.LINE_CLEAR, SoundEvent.forLinesCleared(3));
    }

    @Test
    void fourLinesMeansTetris() {
        assertEquals(SoundEvent.TETRIS, SoundEvent.forLinesCleared(4));
    }
}
