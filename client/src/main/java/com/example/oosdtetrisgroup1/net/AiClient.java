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
/// life of a game session, reconnecting on demand if the server drops it.
///
/// Known tradeoff: getBestMove() blocks the calling thread (the JavaFX AnimationTimer
/// thread, in practice) until the server replies - fine for localhost/LAN (sub-ms), a
/// real limitation if the server is slow or unreachable. Not fixed in this pass.
public class AiClient implements AutoCloseable {

    private static final int CONNECT_ATTEMPTS = 3;
    private static final long CONNECT_RETRY_DELAY_MS = 300;

    private final String host;
    private final int port;
    private final Gson gson = new Gson();
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public AiClient(String host, int port) throws TetrisException, AiServerException {
        this.host = host;
        this.port = port;
        connect();
    }

    /// Opens the socket, retrying a few times so a server that's still starting up
    /// (or a transient "unable to connect") doesn't fail the whole game session.
    private void connect() throws TetrisException, AiServerException {
        for (int attempt = 1; attempt <= CONNECT_ATTEMPTS; attempt++) {
            try {
                openSocket();
                return;
            } catch (TetrisException e) {
                if (attempt == CONNECT_ATTEMPTS) throw e;
                sleepBeforeRetry();
            }
        }
    }

    private void openSocket() throws TetrisException, AiServerException {
        closeQuietly();
        try {
            socket = new Socket(host, port);
        } catch(UnknownHostException e) {
            throw new TetrisException("Invalid IP address or dns name: " + host);
        } catch(IOException e) {
            throw new TetrisException("Unable to create socket: " + e.getMessage());
        } catch(IllegalArgumentException e) {
            throw new AiServerException("Network Port is outside the range - " + port);
        }

        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
        } catch(IOException e) {
            throw new TetrisException("Unable to open socket streams: " + e.getMessage());
        }
    }

    private void sleepBeforeRetry() {
        try {
            Thread.sleep(CONNECT_RETRY_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /// @throws TetrisException if the connection is dead (write/read failure, or the
    /// server closed its end - e.g. it exited); callers reconnect and retry once on this.
    /// @throws AiServerException if the server responded with an application-level error
    public Move getBestMove(Board board, TetronimoShape piece, AiPlayer.Weights weights) throws TetrisException, AiServerException {
        MoveRequest request = buildRequest(board, piece, weights);
        try {
            return sendRequest(request);
        } catch (TetrisException connectionDead) {
            connect();
            return sendRequest(request);
        }
    }

    private MoveRequest buildRequest(Board board, TetronimoShape piece, AiPlayer.Weights weights) {
        int[][] grid = new int[board.getHeight()][board.getWidth()];
        for (int row = 0; row < board.getHeight(); row++) {
            for (int col = 0; col < board.getWidth(); col++) {
                grid[row][col] = board.getCell(row, col);
            }
        }
        return new MoveRequest(board.getWidth(), board.getHeight(), grid,
                piece.getType(), piece.getColor(), piece.getBlocks(), weights);
    }

    private Move sendRequest(MoveRequest request) throws TetrisException, AiServerException {
        try {
            out.println(gson.toJson(request));

            String line = in.readLine();
            if (line == null) {
                throw new TetrisException("Connection closed by server");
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

    private void closeQuietly() {
        if (socket == null) return;
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}
