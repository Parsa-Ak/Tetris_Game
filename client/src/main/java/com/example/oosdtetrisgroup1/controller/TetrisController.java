package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.ai.AiPlayer;
import com.example.oosdtetrisgroup1.ai.Move;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.enums.AiMode;
import com.example.oosdtetrisgroup1.enums.PlayerMode;
import com.example.oosdtetrisgroup1.enums.SoundEvent;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.model.HighScoreRecord;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.example.oosdtetrisgroup1.net.AiClient;
import com.example.oosdtetrisgroup1.services.HighScoreSaveService;
import com.example.oosdtetrisgroup1.ui.GameCanvas;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.AudioEngine;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Controller for the tetris view (The Game)
 */
public class TetrisController {

    private static final long DEFAULT_TICKS_NANOS = 500_000_000L;
    private static long NORMAL_TICK_NANOS = DEFAULT_TICKS_NANOS;
    private static final long SOFT_DROP_TICK_NANOS = 50_000_000L;

    private TetrisConfiguration configuration;
    private final Game game;
    private long lastTick = 0;
    private boolean softDropping = false;

    @FXML
    public Button cancelButton;

    @FXML
    public Label pauseLabel;

    @FXML
    public Label pauseHintLabel;

    @FXML
    private GameCanvas canvas;

    @FXML
    private Label scoreLabel;

    @FXML
    private Label statusLabel;
    private AnimationTimer timer;

    @FXML
    public Label lblMusic;

    @FXML
    public Label lblSound;

    private AiPlayer localPlayer;
    private AiClient remotePlayer;
    private TetronimoShape alignedPiece;

    public TetrisController() {
        NORMAL_TICK_NANOS = DEFAULT_TICKS_NANOS;
        configuration = AppContext.getConfig();
        game = new Game(configuration.fieldWidth(), configuration.fieldHeight());

        if(configuration.haveAiPlayer()) {
            NORMAL_TICK_NANOS = 50_000_000L;
            if (configuration.playerOneMode() == PlayerMode.EXTERNAL) {
                try {
                    remotePlayer = new AiClient(configuration.aiServerHost(), configuration.aiServerPort());
                } catch (IOException e) {
                    System.out.println("[TetrisController] could not connect to AI server: " + e.getMessage());
                }
            } else {
                localPlayer = new AiPlayer(game);
            }
        }
    }

    /// Ask whichever AI is configured (remote server, then local in-process) for the
    /// best move. Returns null (AI simply doesn't manoeuvre pieces this game) if
    /// neither is available or the remote call fails.
    private Move getBestMove() {
        if (remotePlayer != null) {
            try {
                return remotePlayer.getBestMove(game.getBoard(), game.getCurrentPiece());
            } catch (IOException e) {
                System.out.println("[TetrisController] AI server call failed: " + e.getMessage());
                return null;
            }
        }
        if (localPlayer != null) {
            return localPlayer.getBestMove();
        }
        return null;
    }

    @FXML
    /**
     * Ensure the canvas is setup and our animation has started appropriately
     */
    public void initialize() {
        canvas.setFocusTraversable(true);
        // requestFocus() is a no-op until the canvas is attached to a Scene, which
        // happens after initialize() returns (SceneManager.show() sets the scene next) - defer it.
        Platform.runLater(canvas::requestFocus);
        paintMusicLabel(configuration.enableMusic());
        paintSoundLabel(configuration.enableSoundEffects());
        render();

        alignedPiece = game.getCurrentPiece();

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                long interval = softDropping ? SOFT_DROP_TICK_NANOS : NORMAL_TICK_NANOS;

                if (now - lastTick >= interval) {

                    if(configuration.haveAiPlayer()) {
                        if (game.getCurrentPiece() != alignedPiece) {
                            var move = getBestMove();
                            if(move != null) {
                                for (int i = 0; i < move.rotations(); i++) game.rotate();
                                while (game.getPieceX() < move.targetx() && game.moveRight()) { }
                                while (game.getPieceX() > move.targetx() && game.moveLeft()) { }
                            }
                            alignedPiece = game.getCurrentPiece();
                        }
                    }

                    var result = game.tick();

                    if (!configuration.haveAiPlayer() && result.moved()) {
                        AudioEngine.playSound(SoundEvent.MOVE);
                    } else if (result.locked()) {
                        AudioEngine.playSound(SoundEvent.forLinesCleared(result.linesCleared()));
                    }

                    if (result.gameOver()) {
                        AudioEngine.playSound(SoundEvent.GAME_OVER);
                        if(game.getScore() > AppContext.getHighScores().getHighestScore()) {
                            // showNameEntry() opens a nested event loop (showAndWait), which JavaFX
                            // forbids while an animation pulse is in progress - defer until the pulse ends.
                            Platform.runLater(() -> recordHighScore(game.getScore()));
                        }
                    }
                    render();
                    lastTick = now;
                }
            }
        };
        timer.start();
        AudioEngine.startMusic();
    }

    private void recordHighScore(int score) {
        var name = AppContext.getConfig().haveAiPlayer() ? "AI" : SceneManager.showNameEntry(cancelButton);
        AppContext.getHighScores().addRecord(new HighScoreRecord(name, score));
        if (!new HighScoreSaveService().write(AppContext.getHighScores(), Path.of(AppContext.ApplicationPath, Constants.HIGHSCORES_FILE).toString())) {
            SceneManager.showError("Could not save the high scores file.");
        }
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case LEFT -> { if (game.moveLeft()) AudioEngine.playSound(SoundEvent.MOVE); }
            case RIGHT -> { if (game.moveRight()) AudioEngine.playSound(SoundEvent.MOVE); }
            case DOWN -> softDropping = true;
            case UP -> { if (game.rotate()) AudioEngine.playSound(SoundEvent.ROTATE); }
            case P -> {
                if(game.isPaused()) {
                    pauseLabel.setText("");
                    pauseHintLabel.setText("");
                    game.resume();
                } else {
                    pauseLabel.setText("PAUSED");
                    pauseHintLabel.setText("Press P to continue");
                    game.pause();
                }
            }

            case S -> {
                if(!game.isGameOver()) {
                    paintSoundLabel(!configuration.enableSoundEffects());
                    AppContext.setConfig(configuration.withSoundEffects(!configuration.enableSoundEffects()));
                    configuration = AppContext.getConfig();
                }
            }
            case M -> {
                if(!game.isGameOver()) {
                    paintMusicLabel(!configuration.enableMusic());
                    AppContext.setConfig(configuration.withMusic(!configuration.enableMusic()));
                    configuration = AppContext.getConfig();
                    if (configuration.enableMusic()) {
                        AudioEngine.startMusic();
                    } else {
                        AudioEngine.stopMusic();
                    }
                }
            }
            default -> {
                return;
            }
        }
        event.consume();
        render();
    }

    @FXML
    private void handleKeyReleased(KeyEvent event) {
        if (event.getCode() == KeyCode.DOWN) {
            softDropping = false;
            event.consume();
        }
    }

    private void render() {
        canvas.render(game);
        scoreLabel.setText(String.valueOf(game.getScore()));
        statusLabel.setText(game.isGameOver() ? "GAME OVER" : "");
    }

    @FXML
    private void onBack(ActionEvent actionEvent) {
        game.pause();
        AudioEngine.pause();
        if (SceneManager.showQuitConfirmation(cancelButton)) {
            this.timer.stop();
            AudioEngine.stopMusic();
            if (remotePlayer != null) {
                try {
                    remotePlayer.close();
                } catch (IOException ignored) {
                }
            }
            SceneManager.show("main.fxml", Constants.APP_TITLE);
        } else {
            AudioEngine.resume();
            game.resume();
            canvas.requestFocus();
        }
    }

    private void paintMusicLabel(boolean value) {
        var onOff = value ? "ON":"OFF";
        lblMusic.setText("Music: " + onOff);
    }

    private void paintSoundLabel(boolean value) {
        var onOff = value ? "ON":"OFF";
        lblSound.setText("Sound: " + onOff);
    }

}
