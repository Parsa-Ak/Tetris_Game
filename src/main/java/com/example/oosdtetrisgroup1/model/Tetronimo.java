package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

public class Tetronimo {

    private final TetronimoType tetronimoType;
    private final Color color;
    private final int[][] blocks;

    public Tetronimo(TetronimoType tetronimoType, Color color, int[][] blocks) {
        this.tetronimoType = tetronimoType;
        this.color = color;
        this.blocks = blocks;
    }

    public int[][] getBlocks() {
        return this.blocks;
    }

    public TetronimoType getType() {
        return this.tetronimoType;
    }

    public int getId() {
        return this.tetronimoType.ordinal() + 1;
    }

    public Tetronimo rotate() {
        int rows = blocks.length;
        int cols = blocks[0].length;
        int[][] rotated = new int[cols][rows];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                rotated[c][rows - 1 - r] = blocks[r][c];
            }
        }

        return new Tetronimo(this.tetronimoType, this.color, rotated);
    }

    public Color getColor() {
        return this.color;
    }
}
