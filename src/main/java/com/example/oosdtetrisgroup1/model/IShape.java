package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class IShape extends Tetronimo {
    public static final Color DefaultColor = Color.CYAN;

    public IShape() {
        this(new int[][] {
                {0, 0, 0, 0},
                {1, 1, 1, 1},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });
    }

    private IShape(int[][] blocks) {
        super(TetronimoType.I, DefaultColor, blocks);
    }

    @Override
    protected Tetronimo withBlocks(int[][] blocks) {
        return new IShape(blocks);
    }
}