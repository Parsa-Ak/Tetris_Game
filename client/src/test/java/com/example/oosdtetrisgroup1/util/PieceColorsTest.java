package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.model.Tetronimo;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PieceColorsTest {

    @Test
    void validateReturnsWhiteWhenInvalidId() {
        assertEquals(Color.WHITE, PieceColors.getColour(-1));
        assertEquals(Color.WHITE, PieceColors.getColour(10));
    }

    @Test
    void getColourMatchesThePiecesOwnColorForEveryType() {
        for (TetronimoType type : TetronimoType.values()) {
            Tetronimo piece = TetronimoFactory.generate(type);
            assertEquals(PieceColors.toFxColor(piece.getColor()), PieceColors.getColour(piece.getId()));
        }
    }
}
