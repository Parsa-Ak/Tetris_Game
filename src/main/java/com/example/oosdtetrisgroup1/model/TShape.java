package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class  TShape extends Tetronimo {
    public static final Color DefaultColor = Color.PURPLE;

    public TShape() {
        super(TetronimoType.T, DefaultColor, new int[][] {
                {0, 1, 0},
                {1, 1, 1},
                {0, 0, 0}
        });
    }
}
