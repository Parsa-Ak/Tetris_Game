package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.model.Tetronimo;
import com.example.oosdtetrisgroup1.util.TetronimoFactory;

import java.util.Random;

public class Game {

    private final Random rnd = new Random();
    private final Board board;
    private Tetronimo currentPiece;
    private int pieceX;
    private int pieceY;
    private boolean gameOver;
    private int score;

    public Game(int width, int height) {
        this.board = new Board(width,height);
        this.spawnPiece();
    }

    public void spawnPiece() {
        var values = TetronimoType.values();
        var idx = rnd.nextInt(0,values.length);
        var type = values[idx];
        this.currentPiece = TetronimoFactory.generate(type);
        this.pieceX = 3;
        this.pieceY = 0;

        if(!board.isValidPosition(currentPiece, pieceX,pieceY)) {
            gameOver = true;
        }
    }

    public void tick() {
        if(gameOver) return;

        if(board.isValidPosition(currentPiece, pieceX,pieceY+1)) {
            pieceY++;
        } else {
            board.lockPiece(currentPiece,pieceX,pieceY);
            int cleared = board.clearFullLines();
            score += cleared*100;
            spawnPiece();
        }
    }

    public void moveLeft() {
        if(!gameOver && board.isValidPosition(currentPiece,pieceX-1,pieceY)) {
            pieceX -= 1;
        }
    }

    public void moveRight() {
        if(!gameOver && board.isValidPosition(currentPiece,pieceX+1,pieceY)) {
            pieceX += 1;
        }
    }

    public void rotate() {
        if(gameOver) return;
        if(currentPiece.getType() == TetronimoType.O) return;
        Tetronimo rotated = currentPiece.rotate();
        if(board.isValidPosition(rotated,pieceX,pieceY)) {
            currentPiece = rotated;
        }
    }

    public Board getBoard() { return board; }
    public Tetronimo getCurrentPiece() { return currentPiece; }
    public int getPieceX() { return pieceX; }
    public int getPieceY() { return pieceY; }
    public int getScore() { return score; }
    public boolean isGameOver() { return gameOver; }
}
