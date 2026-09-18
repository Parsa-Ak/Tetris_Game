package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.ai.AiPlayer;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.enums.SoundEvent;
import com.example.oosdtetrisgroup1.model.HighScoreRecord;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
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

import java.nio.file.Path;

/**
 * Controller for the tetris view (The Game)
 */
public class TetrisController {

    private TetrisConfiguration configuration;
    private final Game game;
    private final PlayerRuntime runtime;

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

    public TetrisController() {
        configuration = AppContext.getConfig();
        game = new Game(configuration.fieldWidth(), configuration.fieldHeight());
        runtime = new PlayerRuntime(game, configuration.playerOneMode(), configuration, AiPlayer.Weights.DEFAULT, "TetrisController");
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

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                var result = runtime.tick(now);
                if (result == null) return;

                if (result.gameOver() && game.getScore() > AppContext.getHighScores().getHighestScore()) {
                    // showNameEntry() opens a nested event loop (showAndWait), which JavaFX
                    // forbids while an animation pulse is in progress - defer until the pulse ends.
                    Platform.runLater(() -> recordHighScore(game.getScore()));
                }
                render();
            }
        };
        timer.start();
        AudioEngine.startMusic();
    }

    private void recordHighScore(int score) {
        var name = AppContext.getConfig().haveAiPlayer() ? "AI" : SceneManager.showNameEntry(cancelButton);
        AppContext.getHighScores().addRecord(new HighScoreRecord(name, score));
        if (!new HighScoreSaveService().write(AppContext.getHighScores(), Path.of(AppContext.getApplicationPath(), Constants.HIGHSCORES_FILE).toString())) {
            SceneManager.showError("Could not save the high scores file.");
        }
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case LEFT -> { if (game.moveLeft()) AudioEngine.playSound(SoundEvent.MOVE); }
            case RIGHT -> { if (game.moveRight()) AudioEngine.playSound(SoundEvent.MOVE); }
            case DOWN -> runtime.setSoftDropping(true);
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
            runtime.setSoftDropping(false);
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
            runtime.close();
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
