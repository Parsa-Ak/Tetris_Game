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
        int index = cellVal - 1;
        TetronimoType[] types = TetronimoType.values();
        if (index < 0 || index >= types.length) {
            return Color.WHITE;
        }

        return switch (types[index]) {
            case O -> OShape.DefaultColor;
            case L -> LShape.DefaultColor;
            case J -> JShape.DefaultColor;
            case T -> TShape.DefaultColor;
            case S -> SShape.DefaultColor;
            case Z -> ZShape.DefaultColor;
            case I -> IShape.DefaultColor;
        };
    }
}
