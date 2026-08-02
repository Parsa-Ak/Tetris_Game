package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class LShape extends Tetronimo {
    public static final Color DefaultColor = Color.CORAL;

    public LShape() {
        this(new int[][] {
                {0, 0, 1},
                {1, 1, 1},
                {0, 0, 0}
        });
    }

    private LShape(int[][] blocks) {
        super(TetronimoType.L, DefaultColor, blocks);
    }

    @Override
    protected Tetronimo withBlocks(int[][] blocks) {
        return new LShape(blocks);
    }
}
