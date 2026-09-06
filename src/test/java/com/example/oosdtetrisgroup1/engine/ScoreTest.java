package com.example.oosdtetrisgroup1.engine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;

import static com.example.oosdtetrisgroup1.engine.Board.EMPTY_CELL;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
