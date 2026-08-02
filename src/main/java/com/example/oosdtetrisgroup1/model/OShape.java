package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class OShape extends Tetronimo {
    public static final Color DefaultColor = Color.YELLOW;

    public OShape() {
        this(new int[][] {
                {1, 1},
                {1, 1}
        });
    }

    private OShape(int[][] blocks) {
        super(TetronimoType.O, DefaultColor, blocks);
    }

    @Override
    protected Tetronimo withBlocks(int[][] blocks) {
        return new OShape(blocks);
    }
}




