package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class LShape extends Tetronimo {
    public LShape() {
        super(TetronimoType.L, Color.CORAL, new int[][] {
                {0, 0, 1},
                {1, 1, 1},
                {0, 0, 0}
        });
    }
}
