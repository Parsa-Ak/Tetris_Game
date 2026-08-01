package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class  JShape extends Tetronimo {
    public JShape() {
        super(TetronimoType.J, Color.BLUE, new int[][] {
                {1, 0, 0},
                {1, 1, 1},
                {0, 0, 0}
        });
    }
}
