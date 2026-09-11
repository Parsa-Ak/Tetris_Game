package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.PieceColor;
import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;

/***
 * This represents a Tetronimo piece on the board
 */
public abstract class Tetronimo implements TetronimoShape {

    private final TetronimoType tetronimoType;
    private final PieceColor color;
    private final int[][] blocks;

    /// Initialise a new tetronimo
    ///
    /// @param tetronimoType The type of tetronimo this is
    /// @param color         The colour for this tetronimo
    /// @param blocks        The blocks that make up this tetronimo. This is a 4x4 grid where a 0 means no block and a 1 means there is a block
    protected Tetronimo(TetronimoType tetronimoType, PieceColor color, int[][] blocks) {
        this.tetronimoType = tetronimoType;
        this.color = color;
        this.blocks = blocks;
    }

    /// Get the blocks for this tetronimo
    ///
    /// @return A 2d-array of the blocks for this piece
    @Override
    public int[][] getBlocks() {
        return this.blocks;
    }

    /// Get the type of tetronimo this piece represents
    ///
    /// @return The tetronimotype of this piece
    @Override
    public TetronimoType getType() {
        return this.tetronimoType;
    }

    /// Returns the number for this piece. It's essentially the index of the TetronimoTypes
    /// The board uses this to set the row/column to this number
    ///
    /// @return The number for this piece
    @Override
    public int getId() {
        return this.tetronimoType.ordinal();
    }

    /// Rotate this shape
    ///
    /// @return A new tetronimo copy of this piece but with the pieces changed
    /// It returns a new piece so this piece is not tainted with. That way the board
    /// can rotate a piece and confirm it will fit. If not it does not have to swap out
    /// the current piece with the new cloned copy
    @Override
    public Tetronimo rotate() {
        int rows = blocks.length;
        int cols = blocks[0].length;
        int[][] rotated = new int[cols][rows];

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < cols; column++) {
                rotated[column][rows - 1 - row] = blocks[row][column];
            }
        }

        return withBlocks(rotated);
    }

    /// Create a new instance of this same shape with different blocks
    ///
    /// @param blocks The blocks for the new instance
    /// @return A new instance of the concrete shape subclass
    protected abstract Tetronimo withBlocks(int[][] blocks);

    /// Get the colour of this piece
    ///
    /// @return Returns the colour of this piece
    @Override
    public PieceColor getColor() {
        return this.color;
    }
}
