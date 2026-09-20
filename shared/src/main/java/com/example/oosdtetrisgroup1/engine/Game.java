package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.ai.Move;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;

/// This is the Tetris game logic. It controls the game is not
/// dependent on any UI code for it to work
public class Game {

    private final Board board;
    private final PieceQueue.Lane pieceLane;
    private TetronimoShape currentPiece;
    private int pieceX;
    private int pieceY;
    private int rotationState; // 0=spawn, 1=R, 2=2, 3=L; per SRS
    private final int startingLevel;
    private int score;
    private int linesCleared;

    /// The current phase of the game (playing/paused/game over) - see [GameState]
    private GameState state = new PlayingState();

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
        this.board = new Board(width, height);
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
            this.state = new GameOverState();
        }
    }

    /// A tick represents a frame of the game
    ///
    /// @return what happened this tick: a no-op (paused/already game over), a move,
    ///         or a lock (which may also end the game)
    public TickResult tick() {
        return state.tick(this);
    }

    /// Drop the current piece straight down to its landing row and lock it in
    /// immediately, instead of waiting for one [#tick()] per row of descent.
    ///
    /// @return what happened: a lock (which may also end the game), or a no-op if
    ///         paused/already game over
    public TickResult hardDrop() {
        return state.hardDrop(this);
    }

    /// Move the current piece to the left
    ///
    /// @return true if the piece actually moved
    public boolean moveLeft() {
        return state.moveLeft(this);
    }

    /// Move the current piece to the right
    ///
    /// @return true if the piece actually moved
    public boolean moveRight() {
        return state.moveRight(this);
    }

    /// Rotate the current piece clockwise
    ///
    /// @return true if the rotation was applied
    public boolean rotate() {
        return state.rotate(this);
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
        return state.isGameOver();
    }

    /// Pause the game
    public void pause() {
        state = state.pause();
    }

    /// Is the game paused?
    /// @return true when paused, false otherwise
    public boolean isPaused() {
        return state.isPaused();
    }

    /// Resume the game
    public void resume() {
        state = state.resume();
    }

    /// attempt to execute a move into this instance of the board
    /// @param move the rotation count and target column to move the piece into
    /// @return a tick result from the tick
    public TickResult movePiece(Move move) {
        if (state.isPaused() || state.isGameOver()) return TickResult.NO_OP;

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

    // Package-private accessors below are for GameState implementations
    // (PlayingState/PausedState/GameOverState) to read and mutate this
    // game's in-flight piece and score, without exposing mutation publicly.

    int getRotationState() {
        return rotationState;
    }

    void setRotationState(int rotationState) {
        this.rotationState = rotationState;
    }

    void setPieceX(int pieceX) {
        this.pieceX = pieceX;
    }

    void setPieceY(int pieceY) {
        this.pieceY = pieceY;
    }

    void setCurrentPiece(TetronimoShape currentPiece) {
        this.currentPiece = currentPiece;
    }

    void addScore(int delta) {
        this.score += delta;
    }

    void addLinesCleared(int delta) {
        this.linesCleared += delta;
    }
}
