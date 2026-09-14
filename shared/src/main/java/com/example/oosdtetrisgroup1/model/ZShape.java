package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.PieceColor;
import com.example.oosdtetrisgroup1.enums.TetronimoType;

public class ZShape extends Tetronimo {
    public static final PieceColor DefaultColor = PieceColor.RED;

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
