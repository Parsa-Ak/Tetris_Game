package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.example.oosdtetrisgroup1.ui.GameCanvas;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.animation.AnimationTimer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;

public class TetrisController {

    private TetrisConfiguration configuration;
    private Game game;
    private long lastTick = 0;

    @FXML
    private GameCanvas canvas;

    @FXML
    private Label scoreLabel;

    @FXML
    private Label statusLabel;

    public TetrisController() {
        configuration = AppContext.getConfig();
        game = new Game(configuration.fieldWidth(), configuration.fieldHeight());
    }

    @FXML
    public void initialize() {
        canvas.setFocusTraversable(true);
        canvas.requestFocus();
        render();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - lastTick >= 500_000_000L) {
                    game.tick();
                    render();
                    lastTick = now;
                }
            }
        }.start();
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case LEFT -> game.moveLeft();
            case RIGHT -> game.moveRight();
            case DOWN -> game.tick();
            case UP -> game.rotate();
            default -> { return; }
        }
        render();
    }

    private void render() {
        canvas.render(game);
        scoreLabel.setText(String.valueOf(game.getScore()));
        statusLabel.setText(game.isGameOver() ? "GAME OVER" : "");
    }

    @FXML
    private void onBack(ActionEvent actionEvent) {
        SceneManager.show("main.fxml", Constants.APP_TITLE);
    }
}
