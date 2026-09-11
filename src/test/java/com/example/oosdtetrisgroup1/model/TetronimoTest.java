package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TetronimoTest {

    // Tetronimo is abstract; this is the minimal concrete subclass needed to exercise
    // the real rotate() implementation under test, so it stays a fake rather than a mock.
    private static class TestTetronimo extends Tetronimo {
        TestTetronimo(TetronimoType type, Color color, int[][] blocks) {
            super(type, color, blocks);
        }

        @Override
        protected Tetronimo withBlocks(int[][] blocks) {
            return new TestTetronimo(getType(), getColor(), blocks);
        }
    }

    @Test
    void idIsOrdinal() {
        assertEquals(0, new TestTetronimo(TetronimoType.I, Color.CYAN, new int[][]{{1}}).getId());
        assertEquals(1, new TestTetronimo(TetronimoType.J, Color.CYAN, new int[][]{{1}}).getId());
        assertEquals(2, new TestTetronimo(TetronimoType.L, Color.CYAN, new int[][]{{1}}).getId());
        assertEquals(3, new TestTetronimo(TetronimoType.O, Color.YELLOW, new int[][]{{1}}).getId());
        assertEquals(4, new TestTetronimo(TetronimoType.S, Color.CYAN, new int[][]{{1}}).getId());
        assertEquals(5, new TestTetronimo(TetronimoType.T, Color.CYAN, new int[][]{{1}}).getId());
        assertEquals(6, new TestTetronimo(TetronimoType.Z, Color.RED, new int[][]{{1}}).getId());
    }

    @Test
    void rotateProducesClockwiseRotationOfBlocks() {
        int[][] j = {{1, 0, 0}, {1, 1, 1}, {0, 0, 0}};
        Tetronimo piece = new TestTetronimo(TetronimoType.J, Color.BLUE, j);

        Tetronimo rotated = piece.rotate();

        int[][] expected = {{0, 1, 1}, {0, 1, 0}, {0, 1, 0}};
        assertArrayEquals(expected, rotated.getBlocks());
    }

    @Test
    void rotateDoesNotMutateOriginalPiece() {
        int[][] j = {{1, 0, 0}, {1, 1, 1}, {0, 0, 0}};
        Tetronimo piece = new TestTetronimo(TetronimoType.J, Color.BLUE, j);

        piece.rotate();

        assertArrayEquals(j, piece.getBlocks());
    }

    @Test
    void rotatePreservesTypeAndColor() {
        Tetronimo piece = new TestTetronimo(TetronimoType.T, Color.PURPLE,
                new int[][]{{0, 1, 0}, {1, 1, 1}, {0, 0, 0}});

        Tetronimo rotated = piece.rotate();

        assertEquals(TetronimoType.T, rotated.getType());
        assertEquals(Color.PURPLE, rotated.getColor());
    }

    @Test
    void fourRotationsReturnToOriginalShape() {
        int[][] t = {{0, 1, 0}, {1, 1, 1}, {0, 0, 0}};
        Tetronimo piece = new TestTetronimo(TetronimoType.T, Color.PURPLE, t);

        Tetronimo fourTimesRotated = piece.rotate().rotate().rotate().rotate();

        assertArrayEquals(t, fourTimesRotated.getBlocks());
    }
}
