package com.example.oosdtetrisgroup1.interfaces;

import com.example.oosdtetrisgroup1.enums.PieceColor;
import com.example.oosdtetrisgroup1.enums.TetronimoType;

/// The contract for a Tetronimo piece on the board
public interface TetronimoShape {

    /// Get the blocks for this tetronimo
    ///
    /// @return A 2d-array of the blocks for this piece
    int[][] getBlocks();

    /// Get the type of tetronimo this piece represents
    ///
    /// @return The tetronimotype of this piece
    TetronimoType getType();

    /// Returns the number for this piece. It's essentially the index of the TetronimoTypes
    /// The board uses this to set the row/column to this number
    ///
    /// @return The number for this piece
    int getId();

    /// Rotate this shape
    ///
    /// @return A new tetronimo copy of this piece but with the pieces changed
    TetronimoShape rotate();

    /// Get the colour of this piece
    ///
    /// @return Returns the colour of this piece
    PieceColor getColor();
}
