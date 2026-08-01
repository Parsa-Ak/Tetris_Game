package com.example.oosdtetrisgroup1.ui;

import com.example.oosdtetrisgroup1.engine.Board;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.model.Tetronimo;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.TetronimoFactory;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class GameCanvas extends Canvas {

    private static final int TILE_SIZE = 30;
    private TetronimoType[] tetronimoTypes;
    private boolean isInitialised = false;

    private void initialize() {
        var config = AppContext.getConfig();
        this.setWidth(config.fieldWidth() * TILE_SIZE);
        this.setHeight(config.fieldHeight() * TILE_SIZE);
        this.tetronimoTypes = TetronimoType.values();
        this.isInitialised = true;
    }

    public void render(Game game) {
        if(!isInitialised) initialize();

        GraphicsContext gc = getGraphicsContext2D();
        Board board = game.getBoard();

        for (int r = 0; r < board.getHeight(); r++) {
            for (int c = 0; c < board.getWidth(); c++) {
                int cellVal = board.getCell(r, c);
                var colour = Color.GRAY;
                if(cellVal > 0) {
                    var type = TetronimoFactory.generate(tetronimoTypes[cellVal - 1]);
                    colour = type.getColor();
                }
                gc.setFill(colour);
                gc.fillRect(c * TILE_SIZE, r * TILE_SIZE, TILE_SIZE - 1, TILE_SIZE - 1);
            }
        }

        Tetronimo piece = game.getCurrentPiece();
        if (piece != null) {
            gc.setFill(piece.getColor());
            int[][] m = piece.getBlocks();
            for (int r = 0; r < m.length; r++) {
                for (int c = 0; c < m[r].length; c++) {
                    if (m[r][c] != 0) {
                        gc.fillRect((game.getPieceX() + c) * TILE_SIZE,
                                (game.getPieceY() + r) * TILE_SIZE,
                                TILE_SIZE - 1, TILE_SIZE - 1);
                    }
                }
            }
        }
    }

}
