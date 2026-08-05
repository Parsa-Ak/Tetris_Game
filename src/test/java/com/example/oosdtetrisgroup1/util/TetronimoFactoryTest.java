package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.model.Tetronimo;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TetronimoFactoryTest {

    @Test
    void validateReturnsWhiteWhenInvalidId() {
        assertEquals(Color.WHITE, TetronimoFactory.getColour(-1));
        assertEquals(Color.WHITE, TetronimoFactory.getColour(10));
    }
    
    @Test
    void generatesCorrectShapeAndIdForEveryType() {
        for (TetronimoType type : TetronimoType.values()) {
            Tetronimo piece = TetronimoFactory.generate(type);
            assertEquals(type, piece.getType());
            assertEquals(type.ordinal(), piece.getId());
            assertNotNull(piece.getColor());
            assertNotNull(piece.getBlocks());
        }
    }

    @Test
    void oPieceIsTwoByTwoSquare() {
        Tetronimo o = TetronimoFactory.generate(TetronimoType.O);
        assertArrayEquals(new int[][]{{1, 1}, {1, 1}}, o.getBlocks());
    }

    @Test
    void iPieceIsHorizontalFourLong() {
        Tetronimo i = TetronimoFactory.generate(TetronimoType.I);
        assertArrayEquals(new int[][]{{0, 0, 0, 0}, {1, 1, 1, 1}, {0, 0, 0, 0}, {0, 0, 0, 0}}, i.getBlocks());
    }

    @Test
    void getColourMatchesThePiecesOwnColorForEveryType() {
        for (TetronimoType type : TetronimoType.values()) {
            Tetronimo piece = TetronimoFactory.generate(type);
            assertEquals(piece.getColor(), TetronimoFactory.getColour(piece.getId()));
        }
    }
}
