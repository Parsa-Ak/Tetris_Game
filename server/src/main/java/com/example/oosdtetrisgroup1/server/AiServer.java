package com.example.oosdtetrisgroup1.server;

import com.example.oosdtetrisgroup1.ai.AiPlayer;
import com.example.oosdtetrisgroup1.ai.Move;
import com.example.oosdtetrisgroup1.engine.Board;
import com.example.oosdtetrisgroup1.net.AiNetDefaults;
import com.example.oosdtetrisgroup1.net.MoveRequest;
import com.example.oosdtetrisgroup1.net.MoveResponse;
import com.example.oosdtetrisgroup1.net.PieceSnapshot;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/// Hosts AiPlayer behind a plain TCP socket: one thread per connection, one
/// newline-delimited JSON MoveRequest/MoveResponse pair per AI query.
public class AiServer {

    private final Gson gson = new Gson();

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : AiNetDefaults.DEFAULT_PORT;
        new AiServer().start(port);
    }

    public void start(int port) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("[AiServer] listening on port " + port);
            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("[AiServer] client connected");
                new Thread(() -> handleClient(client)).start();
            }
        }
    }

    private void handleClient(Socket client) {
        try (client;
             BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8)) {

            String line;
            while ((line = in.readLine()) != null) {
                out.println(gson.toJson(handleRequest(line)));
            }
        } catch (IOException e) {
            System.out.println("[AiServer] client disconnected: " + e.getMessage());
        }
    }

    private MoveResponse handleRequest(String line) {
        try {
            MoveRequest request = gson.fromJson(line, MoveRequest.class);
            Board board = new Board(request.boardWidth(), request.boardHeight(), request.grid());
            PieceSnapshot piece = new PieceSnapshot(request.pieceType(), request.pieceColor(), request.pieceBlocks());

            AiPlayer.Weights weights = request.weights() != null ? request.weights() : AiPlayer.Weights.DEFAULT;
            Move move = new AiPlayer(weights).getBestMove(board, piece);
            System.out.println("[AiServer] piece=" + request.pieceType() + " -> move=" + move);
            return new MoveResponse(move, null);
        } catch (Exception e) {
            return new MoveResponse(null, e.getMessage());
        }
    }
}
