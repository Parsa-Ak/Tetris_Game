package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.ai.AiPlayer;
import com.example.oosdtetrisgroup1.ai.Move;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.engine.TickResult;
import com.example.oosdtetrisgroup1.enums.PlayerMode;
import com.example.oosdtetrisgroup1.enums.SoundEvent;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.example.oosdtetrisgroup1.net.AiClient;
import com.example.oosdtetrisgroup1.util.AudioEngine;

import java.io.IOException;

/// Runs one player's game loop: ticking at the cadence appropriate for its
/// [PlayerMode], steering the piece via AI (local or remote) when it isn't human
/// controlled, and playing the matching sound effects. Shared by [TetrisController]
/// (one runtime) and [TwoPlayerTetrisController] (one runtime per player), so the
/// tick/AI/audio logic isn't duplicated between the single- and two-player screens.
public final class PlayerRuntime {

    private static final long NORMAL_TICK_NANOS = 500_000_000L;
    private static final long AI_TICK_NANOS = 50_000_000L;
    private static final long SOFT_DROP_TICK_NANOS = 50_000_000L;

    final Game game;
    private final PlayerMode mode;
    private AiPlayer localAi;
    private AiClient remoteAi;
    private TetronimoShape alignedPiece;
    private boolean softDropping;
    private long lastTick;

    /// @param logTag identifies the owning controller in connection-failure log lines
    PlayerRuntime(Game game, PlayerMode mode, TetrisConfiguration configuration, AiPlayer.Weights aiWeights, String logTag) {
        this.game = game;
        this.mode = mode;
        this.alignedPiece = game.getCurrentPiece();

        if (mode == PlayerMode.AI) {
            localAi = new AiPlayer(game, aiWeights);
        } else if (mode == PlayerMode.EXTERNAL) {
            try {
                remoteAi = new AiClient(configuration.aiServerHost(), configuration.aiServerPort());
            } catch (IOException e) {
                System.out.println("[" + logTag + "] could not connect to AI server: " + e.getMessage());
            }
        }
    }

    public void setSoftDropping(boolean value) {
        softDropping = value;
    }

    private long tickInterval() {
        if (mode != PlayerMode.HUMAN) return AI_TICK_NANOS;
        return softDropping ? SOFT_DROP_TICK_NANOS : NORMAL_TICK_NANOS;
    }

    /// Advance this player by one tick if its interval has elapsed: steer the piece
    /// via AI first when this slot isn't human controlled, then tick the game and
    /// play the matching sound effect.
    ///
    /// @return the tick result, or null if the interval hasn't elapsed yet
    TickResult tick(long now) {
        if (now - lastTick < tickInterval()) return null;
        lastTick = now;

        if (mode != PlayerMode.HUMAN && game.getCurrentPiece() != alignedPiece) {
            var move = getBestMove();
            if (move != null) {
                for (int i = 0; i < move.rotations(); i++) game.rotate();
                while (game.getPieceX() < move.targetx() && game.moveRight()) { }
                while (game.getPieceX() > move.targetx() && game.moveLeft()) { }
            }
            alignedPiece = game.getCurrentPiece();
        }

        var result = game.tick();
        if (mode == PlayerMode.HUMAN && result.moved()) {
            AudioEngine.playSound(SoundEvent.MOVE);
        } else if (result.locked()) {
            AudioEngine.playSound(SoundEvent.forLinesCleared(result.linesCleared()));
        }
        if (result.gameOver()) {
            AudioEngine.playSound(SoundEvent.GAME_OVER);
        }
        return result;
    }

    /// Ask whichever AI is configured (remote server, then local in-process) for the
    /// best move. Returns null if neither is available or the call fails.
    private Move getBestMove() {
        if (remoteAi != null) {
            try {
                return remoteAi.getBestMove(game.getBoard(), game.getCurrentPiece());
            } catch (IOException e) {
                System.out.println("AI server call failed: " + e.getMessage());
                return null;
            }
        }
        if (localAi != null) {
            return localAi.getBestMove();
        }
        return null;
    }

    void close() {
        if (remoteAi != null) {
            try {
                remoteAi.close();
            } catch (IOException ignored) {
            }
        }
    }
}
