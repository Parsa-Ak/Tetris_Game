package com.example.oosdtetrisgroup1.net;

import com.example.oosdtetrisgroup1.ai.AiPlayer;
import com.example.oosdtetrisgroup1.enums.PieceColor;
import com.example.oosdtetrisgroup1.enums.TetronimoType;

public record MoveRequest(
        int boardWidth,
        int boardHeight,
        int[][] grid,
        TetronimoType pieceType,
        PieceColor pieceColor,
        int[][] pieceBlocks,
        AiPlayer.Weights weights
) {
}
