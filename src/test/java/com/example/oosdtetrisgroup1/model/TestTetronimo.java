package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

/**
 * A minimal concrete Tetronimo for tests that need arbitrary type/color/blocks
 * combinations not tied to a real shape.
 */
public class TestTetronimo extends Tetronimo {

    public TestTetronimo(TetronimoType type, Color color, int[][] blocks) {
        super(type, color, blocks);
    }

    @Override
    protected Tetronimo withBlocks(int[][] blocks) {
        return new TestTetronimo(getType(), getColor(), blocks);
    }
}
