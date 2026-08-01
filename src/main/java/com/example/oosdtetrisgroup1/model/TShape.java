package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class  TShape extends Tetronimo {
    public TShape() {
        super(TetronimoType.T, Color.PURPLE, new int[][] {
                {0, 1, 0},
                {1, 1, 1},
                {0, 0, 0}
        });
    }
}
