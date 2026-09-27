package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.TickConstants;
import com.example.oosdtetrisgroup1.ai.AiPlayer;
import com.example.oosdtetrisgroup1.ai.Move;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.engine.TickResult;
import com.example.oosdtetrisgroup1.enums.PlayerMode;
import com.example.oosdtetrisgroup1.enums.SoundEvent;
import com.example.oosdtetrisgroup1.exceptions.AiServerException;
import com.example.oosdtetrisgroup1.exceptions.TetrisException;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.example.oosdtetrisgroup1.net.AiClient;
import com.example.oosdtetrisgroup1.util.AudioEngine;

import java.io.IOException;

/// Runs one player's game loop: ticking at the cadence appropriate for its
/// [PlayerMode], steering the piece via AI (local or remote) when it isn't human
/// controlled, and playing the matching sound effects. [TetrisController] creates one
/// runtime per player (one in single-player mode, two in two-player mode), so the
/// tick/AI/audio logic isn't duplicated between them.
public final class PlayerRuntime {
    private static final int MAX_CURVE_LEVEL = 10;
    private static final long SOFT_DROP_TICK_NANOS = 50_000_000L;

    final Game game;
    private final PlayerMode mode;
    private final long levelOneTickNanos;
    private final long levelTenTickNanos;
    private AiPlayer localAi;
    private AiClient remoteAi;
    private final AiPlayer.Weights aiWeights;
    private final String aiServerHost;
    private final int aiServerPort;
    private final String logTag;
    private TetronimoShape alignedPiece;
    private boolean softDropping;
    private long lastTick;

    /// @param logTag identifies the owning controller in connection-failure log lines
    PlayerRuntime(Game game, PlayerMode mode, TetrisConfiguration configuration, AiPlayer.Weights aiWeights, String logTag) {
        this.game = game;
        this.mode = mode;
        this.aiWeights = aiWeights;
          
        // A config.json saved before the speed fields existed deserialises them as 0 (a tick every frame)
        this.levelOneTickNanos = configuration.levelOneSpeed() > 0 ? configuration.levelOneSpeed() : TickConstants.LEVEL_ONE_TICK_NANOS;
        this.levelTenTickNanos = configuration.levelTenSpeed() > 0 ? configuration.levelTenSpeed() : TickConstants.LEVEL_TEN_TICK_NANOS;
      
        this.aiServerHost = configuration.aiServerHost();
        this.aiServerPort = configuration.aiServerPort();
        this.logTag = logTag;
        this.alignedPiece = game.getCurrentPiece();

        if (mode == PlayerMode.AI) {
            localAi = new AiPlayer(game, aiWeights);
        } else if (mode == PlayerMode.EXTERNAL) {
            connectRemoteAi();
        }
    }

    /// Attempts to (re)establish the remote AI connection. Safe to call repeatedly -
    /// e.g. every time a piece spawns while the server is down - since it just leaves
    /// remoteAi null again on failure rather than throwing.
    private void connectRemoteAi() {
        try {
            remoteAi = new AiClient(aiServerHost, aiServerPort);
        } catch (TetrisException e) {
            System.out.println("[" + logTag + "] could not connect to AI server: " + e.getMessage());
        }
        catch(AiServerException e) {
            System.out.println("[" + logTag + "] AI server returned error: " + e.getMessage());
        }
    }

    public void setSoftDropping(boolean value) {
        softDropping = value;
    }

    private long tickInterval() {
        return softDropping ? SOFT_DROP_TICK_NANOS : normalTickNanos(game.getCurrentLevel());
    }

    private long normalTickNanos(int level) {
        int clampedLevel = Math.min(Math.max(level, 1), MAX_CURVE_LEVEL);
        long span = levelOneTickNanos - levelTenTickNanos;
        return levelOneTickNanos - span * (clampedLevel - 1) / (MAX_CURVE_LEVEL - 1);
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
        if (mode == PlayerMode.EXTERNAL && remoteAi == null) {
            connectRemoteAi();
        }
        if (remoteAi != null) {
            try {
                return remoteAi.getBestMove(game.getBoard(), game.getCurrentPiece(), aiWeights);
            } catch (TetrisException e) {
                System.out.println("Network call failed: " + e.getMessage());
                return null;
            }
            catch(AiServerException e) {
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
