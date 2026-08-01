package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

public class OShape extends Tetronimo {
    public OShape() {
        super(TetronimoType.O, Color.YELLOW, new int[][] {
                {1, 1},
                {1, 1}
        });
    }
}




