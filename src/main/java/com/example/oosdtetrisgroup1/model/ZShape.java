package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class ZShape extends Tetronimo {
    public ZShape() {
        super(TetronimoType.Z, Color.RED, new int[][] {
                {1, 1, 0},
                {0, 1, 1},
                {0, 0, 0}
        });
    }
}
