package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.PieceColor;
import com.example.oosdtetrisgroup1.enums.TetronimoType;

public class  JShape extends Tetronimo {
    public static final PieceColor DefaultColor = PieceColor.BLUE;

    public JShape() {
        this(new int[][] {
                {1, 0, 0},
                {1, 1, 1},
                {0, 0, 0}
        });
    }

    private JShape(int[][] blocks) {
        super(TetronimoType.J, DefaultColor, blocks);
    }

    @Override
    protected Tetronimo withBlocks(int[][] blocks) {
        return new JShape(blocks);
    }
}
