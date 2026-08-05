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
        TetronimoType[] types = TetronimoType.values();
        if (cellVal < 0 || cellVal >= types.length) {
            return Color.WHITE;
        }

        return switch (types[cellVal]) {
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
