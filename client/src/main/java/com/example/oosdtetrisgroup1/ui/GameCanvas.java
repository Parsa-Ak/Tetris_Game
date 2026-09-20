package com.example.oosdtetrisgroup1.ui;

import com.example.oosdtetrisgroup1.engine.Board;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.PieceColors;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/**
 * This is our custom canvas that we use to render the game
 * It allows us to abstract some of the complexity away from our controller
 *
 */
public class GameCanvas extends Canvas {

    private static final int TILE_SIZE = 30;
    private boolean isInitialised = false;

    /// Setup the heigh/width of the playing field
    private void initialize() {
        var config = AppContext.getConfig();
        this.setWidth(config.fieldWidth() * TILE_SIZE);
        this.setHeight(config.fieldHeight() * TILE_SIZE);
        this.isInitialised = true;
    }

    /// Render the current frame of the game
    ///
    /// @param game The game instance to render
    public void render(Game game) {
        if (!isInitialised) initialize();

        GraphicsContext gc = getGraphicsContext2D();
        gc.setFill(Color.rgb(27, 27, 47));
        gc.fillRect(0, 0, getWidth(), getHeight());
        gc.setStroke(Color.rgb(255, 255, 255, 0.05));

        Board board = game.getBoard();

        drawGridLines(board, gc);
        drawGameFrame(board, gc);

        if(AppContext.getConfig().showGhostPiece()) {
            drawGhostPieceFrame(game, gc);
        }

        drawCurrentPieceFrame(game, gc);
    }

    /// Draw a translucent preview of where the current piece would land if hard-dropped
    ///
    /// @param game The current game object for which to draw
    /// @param gc   The brush to use for drawing the blocks
    private void drawGhostPieceFrame(Game game, GraphicsContext gc) {
        TetronimoShape piece = game.getCurrentPiece();
        if (piece == null) return;

        Board board = game.getBoard();
        int ghostY = board.dropDistance(piece, game.getPieceX(), game.getPieceY());
        int[][] blocks = piece.getBlocks();
        for (int row = 0; row < blocks.length; row++) {
            for (int column = 0; column < blocks[row].length; column++) {
                if (blocks[row][column] != 0) {
                    drawGhostBlock(gc, ghostY + row, game.getPieceX() + column, PieceColors.toFxColor(piece.getColor()));
                }
            }
        }
    }

    /// Draw the current playing piece for this frame of the game
    ///
    /// @param game The current game object for which to draw
    /// @param gc   The brush to use for drawing the blocks
    private void drawCurrentPieceFrame(Game game, GraphicsContext gc) {
        TetronimoShape piece = game.getCurrentPiece();
        if (piece != null) {
            int[][] blocks = piece.getBlocks();
            for (int row = 0; row < blocks.length; row++) {
                for (int column = 0; column < blocks[row].length; column++) {
                    if (blocks[row][column] != 0) {
                        drawBlock(gc, game.getPieceY() + row, game.getPieceX() + column, PieceColors.toFxColor(piece.getColor()));
                    }
                }
            }
        }
    }

    /// Draw the board of all the locked pieces for this frame
    ///
    /// @param board The current board for which to draw
    /// @param gc    The brush to use for drawing the blocks
    private void drawGameFrame(Board board, GraphicsContext gc) {
        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                int cellVal = board.getCell(row, column);
                if (cellVal != Board.EMPTY_CELL) {
                    drawBlock(gc, row, column, PieceColors.getColour(cellVal));
                }
            }
        }
    }

    /// Draw grid lines in the playing field to assist the user when playing the game
    ///
    /// @param board The current board for which to draw
    /// @param gc    The brush to use for drawing the blocks
    private void drawGridLines(Board board, GraphicsContext gc) {
        for (int row = 0; row <= board.getHeight(); row++) {
            gc.strokeLine(0, row * TILE_SIZE, getWidth(), row * TILE_SIZE);
        }
        for (int column = 0; column <= board.getWidth(); column++) {
            gc.strokeLine(column * TILE_SIZE, 0, column * TILE_SIZE, getHeight());
        }
    }

    /// Draw a block into the given row and column with the nominate colour
    ///
    /// @param gc    The brush to use for drawing the block
    /// @param row   The row to place the blocko
    /// @param col   The column to place the block
    /// @param color The colour to draw the block
    private void drawBlock(GraphicsContext gc, int row, int col, Color color) {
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

    /// Draw a translucent ghost block into the given row and column with the nominated colour
    ///
    /// @param gc    The brush to use for drawing the block
    /// @param row   The row to place the block
    /// @param col   The column to place the block
    /// @param color The colour to draw the block
    private void drawGhostBlock(GraphicsContext gc, int row, int col, Color color) {
        double x = col * TILE_SIZE;
        double y = row * TILE_SIZE;
        double size = TILE_SIZE - 2;

        gc.setFill(color.deriveColor(0, 1, 1, 0.25));
        gc.fillRoundRect(x + 1, y + 1, size, size, 6, 6);

        gc.setStroke(color);
        gc.setLineWidth(1);
        gc.strokeRoundRect(x + 1, y + 1, size, size, 6, 6);
    }

}
