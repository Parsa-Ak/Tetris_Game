package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.ai.Move;
import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.model.Tetronimo;
import com.example.oosdtetrisgroup1.util.WallKickTable;

/// This is the Tetris game logic. It controls the game is not
/// dependent on any UI code for it to work
public class Game {

    private final Board board;
    private final PieceQueue.Lane pieceLane;
    private TetronimoShape currentPiece;
    private int pieceX;
    private int pieceY;
    private int rotationState; // 0=spawn, 1=R, 2=2, 3=L; per SRS
    private boolean gameOver;
    private int score;
    private int linesCleared;
    private final int startingLevel;
    private boolean isPaused = false;

    /// How many lines must be cleared to advance one level
    private static final int LINES_PER_LEVEL = 10;

    /// Create a board with the given width and height, drawing pieces from its own queue
    ///
    /// @param width  The width of the board
    /// @param height The height of the board
    public Game(int width, int height) {
        this(width, height, 1, new PieceQueue().newLane());
    }

    /// Create a board with the given width and height, drawing pieces from the given
    /// lane. Get one lane per game from the same [PieceQueue] (e.g. two-player mode)
    /// so they share the same upcoming piece order, even though each game consumes it
    /// at its own pace. Call [PieceQueue#newLane()] for every game up front, before
    /// constructing any of them - a lane only sees pieces generated after it joined,
    /// so registering it late would permanently skip whatever was already spawned for
    /// the others.
    ///
    /// @param width     The width of the board
    /// @param height    The height of the board
    /// @param pieceLane The lane to draw spawned pieces from
    public Game(int width, int height, PieceQueue.Lane pieceLane) {
        this(width, height, 1, pieceLane);
    }

    /// Create a board with the given width, height and starting level, drawing pieces
    /// from the given lane. See [#Game(int,int,PieceQueue.Lane)] for how lanes are shared.
    ///
    /// @param width        The width of the board
    /// @param height       The height of the board
    /// @param startingLevel The level the game begins at, before any lines are cleared
    /// @param pieceLane    The lane to draw spawned pieces from
    public Game(int width, int height, int startingLevel, PieceQueue.Lane pieceLane) {
        this.board = new Board(height, width);
        this.startingLevel = startingLevel;
        this.pieceLane = pieceLane;
        this.spawnPiece();
    }

    /// Spawn a new piece inside the board
    public void spawnPiece() {
        this.currentPiece = pieceLane.takeNext();
        this.pieceX = (board.getWidth() - currentPiece.getBlocks()[0].length) / 2;
        this.pieceY = 0;
        this.rotationState = 0;

        if (!board.isValidPosition(currentPiece, pieceX, pieceY)) {
            gameOver = true;
        }
    }

    /// A tick represents a frame of the game
    ///
    /// @return what happened this tick: a no-op (paused/already game over), a move,
    ///         or a lock (which may also end the game)
    public TickResult tick() {
        if (gameOver || isPaused) return TickResult.NO_OP;

        if (board.isValidPosition(currentPiece, pieceX, pieceY + 1)) {
            pieceY++;
            return TickResult.MOVED;
        } else {
            board.lockPiece(currentPiece, pieceX, pieceY);
            int cleared = board.clearFullLines();
            score += cleared * 100;
            linesCleared += cleared;
            spawnPiece();
            return TickResult.locked(cleared, gameOver);
        }
    }

    /// Move the current piece to the left
    ///
    /// @return true if the piece actually moved
    public boolean moveLeft() {
        if (!isPaused && !gameOver && board.isValidPosition(currentPiece, pieceX - 1, pieceY)) {
            pieceX -= 1;
            return true;
        }
        return false;
    }

    /// Move the current piece to the right
    ///
    /// @return true if the piece actually moved
    public boolean moveRight() {
        if (!isPaused && !gameOver && board.isValidPosition(currentPiece, pieceX + 1, pieceY)) {
            pieceX += 1;
            return true;
        }
        return false;
    }

    /// Rotate the current piece clockwise
    ///
    /// Uses the SRS wall kick tables: after rotating, it tries a short sequence
    /// of offsets (in place first, then nudged) so rotations near walls, the
    /// floor, or other blocks succeed whenever there's a legal spot for them.
    ///
    /// @return true if the rotation was applied
    public boolean rotate() {
        if (isPaused || gameOver) return false;
        if (currentPiece.getType() == TetronimoType.O) return false;

        TetronimoShape rotated = currentPiece.rotate();
        int[][] kicks = WallKickTable.getKicks(currentPiece.getType(), rotationState);
        for (int[] kick : kicks) {
            int newX = pieceX + kick[0];
            int newY = pieceY + kick[1];
            if (board.isValidPosition(rotated, newX, newY)) {
                currentPiece = rotated;
                pieceX = newX;
                pieceY = newY;
                rotationState = (rotationState + 1) % 4;
                return true;
            }
        }
        return false;
    }

    /// Get the current board
    ///
    /// @return An instance of the board for this game
    public Board getBoard() {
        return board;
    }

    /// Get the current piece being played
    ///
    /// @return A tetronimo of the current piece being played
    public TetronimoShape getCurrentPiece() {
        return currentPiece;
    }

    /// Get the piece that will spawn next
    ///
    /// @return the upcoming piece from this game's queue
    public TetronimoShape getNextPiece() {
        return pieceLane.peekNext();
    }

    /// Get the X coordinate of the piece (the row)
    /// /// @return The x coordinate of the current piece
    public int getPieceX() {
        return pieceX;
    }

    /// Get the Y coordinat of the piece (the column)
    ///
    /// @return The y coordinate of the current piece
    public int getPieceY() {
        return pieceY;
    }

    /// Get the current users score
    ///
    /// @return The score for the current user
    public int getScore() {
        return score;
    }

    /// Get the total number of lines cleared so far
    ///
    /// @return the count of lines cleared
    public int getLinesCleared() {
        return linesCleared;
    }

    /// Get the level this game began at
    ///
    /// @return the starting level
    public int getStartingLevel() {
        return startingLevel;
    }

    /// Get the current level, which rises by one for every [#LINES_PER_LEVEL] lines cleared
    ///
    /// @return the current level
    public int getCurrentLevel() {
        return startingLevel + linesCleared / LINES_PER_LEVEL;
    }

    /// Check if the game is over
    ///
    /// @return true if the game has ended, false otherwise
    public boolean isGameOver() {
        return gameOver;
    }

    /// Pause the game
    public void pause() {
        isPaused = true;
    }

    /// Is the game paused?
    /// @return true when paused, false otherwise
    public boolean isPaused() { return isPaused; }

    /// Resume the game
    public void resume() {
        isPaused = false;
    }

    /// attempt to execute a move into this instance of the board
    /// @param move the rotation count and target column to move the piece into
    /// @return a tick result from the tick
    public TickResult movePiece(Move move) {
        if(gameOver || isPaused) return TickResult.NO_OP;

        // rotate dropping piece for as many rotations as needed
        for(int i = 0; i <move.rotations();i++) {
            rotate();
        }

        // keep shifting dropping piece right until aligned or blocked
        while(pieceX < move.targetx() && moveRight()) {}

        // keep shifting dropping piece left until aligned or block
        while(pieceX > move.targetx() && moveLeft()) {}

        TickResult result;
        do {
            result = tick();
        } while (!result.locked() && !result.gameOver());

        return result;
    }
}
