package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class  JShape extends Tetronimo {
    public static final Color DefaultColor = Color.BLUE;

    public JShape() {
        super(TetronimoType.J, DefaultColor, new int[][] {
                {1, 0, 0},
                {1, 1, 1},
                {0, 0, 0}
        });
    }
}
