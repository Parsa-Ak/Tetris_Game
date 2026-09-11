package com.example.oosdtetrisgroup1.net;

import com.example.oosdtetrisgroup1.enums.PieceColor;
import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.model.Tetronimo;

/// A concrete TetronimoShape reconstructed from wire data, so the server can hand
/// AiPlayer a real piece without depending on any of the client-side shape subclasses.
public class PieceSnapshot extends Tetronimo {

    public PieceSnapshot(TetronimoType type, PieceColor color, int[][] blocks) {
        super(type, color, blocks);
    }

    @Override
    protected Tetronimo withBlocks(int[][] blocks) {
        return new PieceSnapshot(getType(), getColor(), blocks);
    }
}
