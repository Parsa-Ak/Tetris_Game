package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class ZShape extends Tetronimo {
    public static final Color DefaultColor = Color.RED;

    public ZShape() {
        super(TetronimoType.Z, DefaultColor, new int[][] {
                {1, 1, 0},
                {0, 1, 1},
                {0, 0, 0}
        });
    }
}
