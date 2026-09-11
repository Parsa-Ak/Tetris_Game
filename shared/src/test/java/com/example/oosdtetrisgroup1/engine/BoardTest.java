package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.model.Tetronimo;
import com.example.oosdtetrisgroup1.util.TetronimoFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BoardTest {

    // Board only ever calls getBlocks()/getId() on a piece, so a stubbed mock stands in fine here.
    private static TetronimoShape mockShape(TetronimoType type, int[][] blocks) {
        TetronimoShape shape = mock(TetronimoShape.class);
        when(shape.getBlocks()).thenReturn(blocks);
        when(shape.getId()).thenReturn(type.ordinal());
        return shape;
    }

    @Test
    void validateGetWidthReturnsCorrectWidth() {
        Board board = new Board(5,10);
        assertEquals(10, board.getWidth());
    }

    @Test
    void validateGetHeightReturnsCorrectWidth() {
        Board board = new Board(5,10);
        assertEquals(5, board.getHeight());
    }

    @Test
    void validPositionWithinEmptyBounds() {
        Board board = new Board(5, 5);
        Tetronimo o = TetronimoFactory.generate(TetronimoType.O);
        assertTrue(board.isValidPosition(o, 0, 0));
        assertTrue(board.isValidPosition(o, 3, 3));
    }

    @Test
    void invalidPositionPastLeftEdge() {
        Board board = new Board(5, 5);
        Tetronimo o = TetronimoFactory.generate(TetronimoType.O);
        assertFalse(board.isValidPosition(o, -1, 0));
    }

    @Test
    void invalidPositionPastRightEdge() {
        Board board = new Board(5, 5);
        Tetronimo o = TetronimoFactory.generate(TetronimoType.O);
        assertFalse(board.isValidPosition(o, 4, 0));
    }

    @Test
    void invalidPositionPastBottomEdge() {
        Board board = new Board(5, 5);
        Tetronimo o = TetronimoFactory.generate(TetronimoType.O);
        assertFalse(board.isValidPosition(o, 0, 4));
    }

    @Test
    void validPositionAboveTopOfBoard() {
        Board board = new Board(5, 5);
        Tetronimo o = TetronimoFactory.generate(TetronimoType.O);
        assertTrue(board.isValidPosition(o, 0, -1));
    }

    @Test
    void invalidPositionWhenOverlappingLockedCell() {
        Board board = new Board(5, 5);
        Tetronimo o = TetronimoFactory.generate(TetronimoType.O);
        board.lockPiece(o, 0, 0);
        assertFalse(board.isValidPosition(o, 0, 0));
        assertTrue(board.isValidPosition(o, 2, 2));
    }

    @Test
    void lockPieceWritesPieceIdIntoGrid() {
        Board board = new Board(5, 5);
        Tetronimo o = TetronimoFactory.generate(TetronimoType.O);
        board.lockPiece(o, 1, 1);
        assertEquals(o.getId(), board.getCell(1, 1));
        assertEquals(o.getId(), board.getCell(1, 2));
        assertEquals(o.getId(), board.getCell(2, 1));
        assertEquals(o.getId(), board.getCell(2, 2));
        assertEquals(Board.EMPTY_CELL, board.getCell(0, 0));
    }

    @Test
    void lockPieceSkipsRowsAboveTheBoard() {
        Board board = new Board(5, 5);
        Tetronimo o = TetronimoFactory.generate(TetronimoType.O);
        board.lockPiece(o, 0, -1);
        assertEquals(o.getId(), board.getCell(0, 0));
        assertEquals(o.getId(), board.getCell(0, 1));
    }

    @Test
    void clearFullLinesReturnsZeroWhenNoLineIsFull() {
        Board board = new Board(3, 3);
        TetronimoShape pair = mockShape(TetronimoType.I, new int[][]{{1, 1, 0}});
        board.lockPiece(pair, 0, 2);
        assertEquals(0, board.clearFullLines());
        assertEquals(pair.getId(), board.getCell(2, 0));
        assertEquals(Board.EMPTY_CELL, board.getCell(2, 2));
    }

    @Test
    void clearFullLinesRemovesSingleCompletedLine() {
        Board board = new Board(3, 3);
        TetronimoShape bar = mockShape(TetronimoType.I, new int[][]{{1, 1, 1}});
        board.lockPiece(bar, 0, 2);

        assertEquals(1, board.clearFullLines());
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                assertEquals(Board.EMPTY_CELL, board.getCell(r, c));
            }
        }
    }

    @Test
    void clearFullLinesShiftsRemainingRowsDown() {
        Board board = new Board(3, 3);
        TetronimoShape dot = mockShape(TetronimoType.J, new int[][]{{1, 0, 0}});
        TetronimoShape bar = mockShape(TetronimoType.I, new int[][]{{1, 1, 1}});
        board.lockPiece(dot, 0, 0);
        board.lockPiece(bar, 0, 2);

        assertEquals(1, board.clearFullLines());
        assertEquals(Board.EMPTY_CELL, board.getCell(0, 0));
        assertEquals(dot.getId(), board.getCell(1, 0));
        assertEquals(Board.EMPTY_CELL, board.getCell(2, 0));
    }

    @Test
    void clearFullLinesRemovesMultipleCompletedLines() {
        Board board = new Board(3, 3);
        TetronimoShape bar = mockShape(TetronimoType.I, new int[][]{{1, 1, 1}});
        board.lockPiece(bar, 0, 1);
        board.lockPiece(bar, 0, 2);

        assertEquals(2, board.clearFullLines());
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                assertEquals(Board.EMPTY_CELL, board.getCell(r, c));
            }
        }
    }
}
