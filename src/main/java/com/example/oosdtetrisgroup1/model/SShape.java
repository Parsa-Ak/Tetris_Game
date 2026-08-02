package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class SShape extends Tetronimo {
    public static final Color DefaultColor = Color.GREEN;

    public SShape() {
        this(new int[][] {
                {0, 1, 1},
                {1, 1, 0},
                {0, 0, 0}
        });
    }

    private SShape(int[][] blocks) {
        super(TetronimoType.S, DefaultColor, blocks);
    }

    @Override
    protected Tetronimo withBlocks(int[][] blocks) {
        return new SShape(blocks);
    }
}
