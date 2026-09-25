package com.example.oosdtetrisgroup1.net;

import com.example.oosdtetrisgroup1.ai.AiPlayer;
import com.example.oosdtetrisgroup1.ai.Move;
import com.example.oosdtetrisgroup1.engine.Board;
import com.example.oosdtetrisgroup1.exceptions.AiServerException;
import com.example.oosdtetrisgroup1.exceptions.TetrisException;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;

/// Talks to a running AiServer over a plain TCP socket: one newline-delimited JSON
/// request/response pair per call. Opens the connection once and reuses it for the
/// life of a game session.
///
/// Known tradeoff: getBestMove() blocks the calling thread (the JavaFX AnimationTimer
/// thread, in practice) until the server replies - fine for localhost/LAN (sub-ms), a
/// real limitation if the server is slow or unreachable. Not fixed in this pass.
public class AiClient implements AutoCloseable {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final Gson gson = new Gson();

    public AiClient(String host, int port) throws TetrisException, AiServerException {
        try {
            this.socket = new Socket(host, port);
        } catch(UnknownHostException e) {
            throw new TetrisException("Invalid IP address or dns name: " + host);
        } catch(IOException e) {
            throw new TetrisException("Unable to create socket: " + e.getMessage());
        } catch(IllegalArgumentException e) {
            throw new AiServerException("Network Port is outside the range - " + port);
        }

        try {
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        } catch(IOException e) {
            throw new TetrisException("Unable to open input stream: " + e.getMessage());
        }

        try {
            this.out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
        } catch(IOException e) {
            throw new TetrisException("Unable to open output stream: " + e.getMessage());
        }
    }

    public Move getBestMove(Board board, TetronimoShape piece, AiPlayer.Weights weights) throws TetrisException, AiServerException {
        int[][] grid = new int[board.getHeight()][board.getWidth()];
        for (int row = 0; row < board.getHeight(); row++) {
            for (int col = 0; col < board.getWidth(); col++) {
                grid[row][col] = board.getCell(row, col);
            }
        }

        MoveRequest request = new MoveRequest(board.getWidth(), board.getHeight(), grid,
                piece.getType(), piece.getColor(), piece.getBlocks(), weights);
        out.println(gson.toJson(request));

        try {
            String line = in.readLine();
            if (line == null) {
                throw new AiServerException("Empty response from server");
            }

            MoveResponse response = gson.fromJson(line, MoveResponse.class);
            if (response.error() != null) {
                throw new AiServerException(response.error());
            }
            return response.move();
        } catch(IOException e) {
            throw new TetrisException("Unable to read from input stream: " + e.getMessage());
        }
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
