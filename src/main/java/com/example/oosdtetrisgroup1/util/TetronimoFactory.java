package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.model.Tetronimo;
import javafx.scene.paint.Color;

/**
 * A simple factory to return the default instances of Tetronimoes
 */
public class TetronimoFactory {

    /// Generate a tetronimo for the given type
    ///
    /// @param type The type of tetronimo to generate
    /// @return A tetronimo of the required type
    public static Tetronimo generate(TetronimoType type) {
        return switch (type) {
            case O -> new Tetronimo(type, Color.YELLOW, new int[][]{{1, 1}, {1, 1}});
            case L -> new Tetronimo(type, Color.CORAL, new int[][]{{0, 0, 1}, {1, 1, 1}, {0, 0, 0}});
            case J -> new Tetronimo(type, Color.BLUE, new int[][]{{1, 0, 0}, {1, 1, 1}, {0, 0, 0}});
            case T -> new Tetronimo(type, Color.PURPLE, new int[][]{{0, 1, 0}, {1, 1, 1}, {0, 0, 0}});
            case S -> new Tetronimo(type, Color.GREEN, new int[][]{{0, 1, 1}, {1, 1, 0}, {0, 0, 0}});
            case Z -> new Tetronimo(type, Color.RED, new int[][]{{1, 1, 0}, {0, 1, 1}, {0, 0, 0}});
            case I ->
                    new Tetronimo(type, Color.CYAN, new int[][]{{0, 0, 0, 0}, {1, 1, 1, 1}, {0, 0, 0, 0}, {0, 0, 0, 0}});
        };
    }
}
