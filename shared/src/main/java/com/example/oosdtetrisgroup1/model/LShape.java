package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.PieceColor;
import com.example.oosdtetrisgroup1.enums.TetronimoType;

public class LShape extends Tetronimo {
    public static final PieceColor DefaultColor = PieceColor.CORAL;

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
