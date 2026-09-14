package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.enums.PieceColor;
import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;

/**
 * Maps the toolkit-independent {@link PieceColor} to a JavaFX {@link Color}.
 * Client-only: shared has no javafx dependency.
 */
public final class PieceColors {

    private PieceColors() {
    }

    public static Color toFxColor(PieceColor color) {
        return switch (color) {
            case CYAN -> Color.CYAN;
            case BLUE -> Color.BLUE;
            case CORAL -> Color.CORAL;
            case YELLOW -> Color.YELLOW;
            case GREEN -> Color.GREEN;
            case PURPLE -> Color.PURPLE;
            case RED -> Color.RED;
        };
    }

    public static Color getColour(int cellVal) {
        TetronimoType[] types = TetronimoType.values();
        if (cellVal < 0 || cellVal >= types.length) {
            return Color.WHITE;
        }
        return toFxColor(TetronimoFactory.generate(types[cellVal]).getColor());
    }
}
