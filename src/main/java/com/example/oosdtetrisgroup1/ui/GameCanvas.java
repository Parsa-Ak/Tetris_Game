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

        gc.setFill(Color.rgb(27, 27, 47));
        gc.fillRect(0, 0, getWidth(), getHeight());

        gc.setStroke(Color.rgb(255, 255, 255, 0.05));
        for (int r = 0; r <= board.getHeight(); r++) {
            gc.strokeLine(0, r * TILE_SIZE, getWidth(), r * TILE_SIZE);
        }
        for (int c = 0; c <= board.getWidth(); c++) {
            gc.strokeLine(c * TILE_SIZE, 0, c * TILE_SIZE, getHeight());
        }

        for (int r = 0; r < board.getHeight(); r++) {
            for (int c = 0; c < board.getWidth(); c++) {
                int cellVal = board.getCell(r, c);
                if (cellVal > 0) {
                    var type = TetronimoFactory.generate(tetronimoTypes[cellVal - 1]);
                    drawBlock(gc, c, r, type.getColor());
                }
            }
        }

        Tetronimo piece = game.getCurrentPiece();
        if (piece != null) {
            int[][] m = piece.getBlocks();
            for (int r = 0; r < m.length; r++) {
                for (int c = 0; c < m[r].length; c++) {
                    if (m[r][c] != 0) {
                        drawBlock(gc, game.getPieceX() + c, game.getPieceY() + r, piece.getColor());
                    }
                }
            }
        }
    }

    private void drawBlock(GraphicsContext gc, int col, int row, Color color) {
        double x = col * TILE_SIZE;
        double y = row * TILE_SIZE;
        double size = TILE_SIZE - 2;

        gc.setFill(color);
        gc.fillRoundRect(x + 1, y + 1, size, size, 6, 6);

        gc.setFill(Color.rgb(255, 255, 255, 0.35));
        gc.fillRoundRect(x + 1, y + 1, size, size * 0.4, 6, 6);

        gc.setStroke(color.darker());
        gc.setLineWidth(1);
        gc.strokeRoundRect(x + 1, y + 1, size, size, 6, 6);
    }

}
