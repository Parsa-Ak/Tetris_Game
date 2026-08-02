package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class ZShape extends Tetronimo {
    public static final Color DefaultColor = Color.RED;

    public ZShape() {
        this(new int[][] {
                {1, 1, 0},
                {0, 1, 1},
                {0, 0, 0}
        });
    }

    private ZShape(int[][] blocks) {
        super(TetronimoType.Z, DefaultColor, blocks);
    }

    @Override
    protected Tetronimo withBlocks(int[][] blocks) {
        return new ZShape(blocks);
    }
}
