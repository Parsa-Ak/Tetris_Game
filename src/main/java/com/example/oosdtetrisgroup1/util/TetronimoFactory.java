package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.model.*;
import javafx.scene.paint.Color;

/**
 * A simple factory to return the default instances of Tetronimoes
 */
public class TetronimoFactory {

    public static Tetronimo generate(TetronimoType type) {
        return switch (type) {
            case O -> new OShape();
            case L -> new LShape();
            case J -> new JShape();
            case T -> new TShape();
            case S -> new SShape();
            case Z -> new ZShape();
            case I -> new IShape();
        };
    }

    public static Color getColour(int cellVal) {
        return switch(cellVal -1) {
            case 0 -> OShape.DefaultColor;
            case 1 -> LShape.DefaultColor;
            case 2 -> JShape.DefaultColor;
            case 3 -> TShape.DefaultColor;
            case 4 -> SShape.DefaultColor;
            case 5 -> ZShape.DefaultColor;
            case 6 -> IShape.DefaultColor;
            default -> Color.WHITE;
        };
    }
}
