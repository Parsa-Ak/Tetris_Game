package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class SShape extends Tetronimo {
    public SShape() {
        super(TetronimoType.S, Color.GREEN, new int[][] {
                {0, 1, 1},
                {1, 1, 0},
                {0, 0, 0}
        });
    }
}
