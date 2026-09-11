package com.example.oosdtetrisgroup1.net;

import com.example.oosdtetrisgroup1.ai.Move;
import com.example.oosdtetrisgroup1.engine.Board;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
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

    public AiClient(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    }

    public Move getBestMove(Board board, TetronimoShape piece) throws IOException {
        int[][] grid = new int[board.getHeight()][board.getWidth()];
        for (int row = 0; row < board.getHeight(); row++) {
            for (int col = 0; col < board.getWidth(); col++) {
                grid[row][col] = board.getCell(row, col);
            }
        }

        MoveRequest request = new MoveRequest(board.getWidth(), board.getHeight(), grid,
                piece.getType(), piece.getColor(), piece.getBlocks());
        out.println(gson.toJson(request));

        String line = in.readLine();
        if (line == null) {
            throw new IOException("AI server closed the connection");
        }
        MoveResponse response = gson.fromJson(line, MoveResponse.class);
        if (response.error() != null) {
            throw new IOException(response.error());
        }
        return response.move();
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
