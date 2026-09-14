package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.PieceColor;
import com.example.oosdtetrisgroup1.enums.TetronimoType;

public class  TShape extends Tetronimo {
    public static final PieceColor DefaultColor = PieceColor.PURPLE;

    public TShape() {
        this(new int[][] {
                {0, 1, 0},
                {1, 1, 1},
                {0, 0, 0}
        });
    }

    private TShape(int[][] blocks) {
        super(TetronimoType.T, DefaultColor, blocks);
    }

    @Override
    protected Tetronimo withBlocks(int[][] blocks) {
        return new TShape(blocks);
    }
}
