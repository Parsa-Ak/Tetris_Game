package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;

import static com.example.oosdtetrisgroup1.engine.Board.EMPTY_CELL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ScoreTest {

    @ParameterizedTest
    @ValueSource(ints = {1,2,3,4,5})
    public void validateClearBoardLines(int lineCount) {
        var board = new Board(5,5);
        var data = new int[5][5];
        for (int[] row : data) {
            Arrays.fill(row, EMPTY_CELL);
        }
        for(int row = 0; row < lineCount; row++) {
            for(int col = 0; col < 5; col++) {
                data[row][col] = 1;
            }
        }
        BoardTestSupport.loadState(board, data);
        var cleared = board.clearFullLines();
        assertEquals(lineCount, cleared);
    }

    @ParameterizedTest
    @ValueSource(ints = {1,2,3,4,5})
    public void validateClearBoardLinesWhenNoneAreSet(int lineCount) {
        var board = new Board(5,5);
        var data = new int[5][5];
        for (int[] row : data) {
            Arrays.fill(row, EMPTY_CELL);
        }
        for(int row = 0; row < lineCount; row++) {
            for(int col = 0; col < 5; col++) {
                data[row][col] = col == 4 ? EMPTY_CELL : 1;
            }
        }
        BoardTestSupport.loadState(board, data);
        var cleared = board.clearFullLines();
        assertEquals(0, cleared);
    }

    /// Hard-drop a vertical I piece into a one-column well so it completes exactly
    /// lineCount rows, then check the score awarded for that many lines at once.
    @ParameterizedTest
    @CsvSource({"1,100", "2,300", "3,600", "4,1000"})
    public void validateClearBoardLinesScore(int lineCount, int expectedScore) {
        int width = 5, height = 10;
        var game = GameTest.gameWithPiece(TetronimoType.I, width, height);
        assertTrue(game.rotate(), "I piece should rotate to vertical");

        // Find the column the vertical I occupies - that's the well to leave open
        int[][] blocks = game.getCurrentPiece().getBlocks();
        int well = -1;
        for (int[] row : blocks) {
            for (int col = 0; col < row.length; col++) {
                if (row[col] != 0) well = game.getPieceX() + col;
            }
        }

        var data = new int[height][width];
        for (int[] row : data) {
            Arrays.fill(row, EMPTY_CELL);
        }
        for (int row = height - lineCount; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (col != well) data[row][col] = 1;
            }
        }
        BoardTestSupport.loadState(game.getBoard(), data);

        var result = game.hardDrop();

        assertEquals(lineCount, result.linesCleared());
        assertEquals(expectedScore, game.getScore());
    }
}
