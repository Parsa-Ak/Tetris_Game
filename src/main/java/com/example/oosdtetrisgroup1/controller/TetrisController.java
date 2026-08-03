package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.TetrisApplication;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.example.oosdtetrisgroup1.ui.GameCanvas;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.animation.AnimationTimer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * Controller for the tetris view (The Game)
 */
public class TetrisController {

    private static final long NORMAL_TICK_NANOS = 500_000_000L;
    private static final long SOFT_DROP_TICK_NANOS = 50_000_000L;

    private final TetrisConfiguration configuration;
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

    public TetrisController() {
        configuration = AppContext.getConfig();
        game = new Game(configuration.fieldWidth(), configuration.fieldHeight());
    }

    @FXML
    /**
     * Ensure the canvas is setup and our animation has started appropriately
     */
    public void initialize() {
        canvas.setFocusTraversable(true);
        canvas.requestFocus();
        render();

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                long interval = softDropping ? SOFT_DROP_TICK_NANOS : NORMAL_TICK_NANOS;
                if (now - lastTick >= interval) {
                    game.tick();
                    render();
                    lastTick = now;
                }
            }
        };
        timer.start();
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        switch (event.getCode()) {
            case LEFT -> game.moveLeft();
            case RIGHT -> game.moveRight();
            case DOWN -> softDropping = true;
            case UP -> game.rotate();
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
        try {
            FXMLLoader loader = new FXMLLoader(TetrisApplication.class.getResource("quitgame.fxml"));
            Parent root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Confirmation");

            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner((Stage) cancelButton.getScene().getWindow());
            dialogStage.initStyle(StageStyle.TRANSPARENT);
            Scene scene = new Scene(root);
            scene.setFill(null);
            scene.getStylesheets().add(TetrisApplication.class.getResource("style.css").toExternalForm());
            dialogStage.setScene(scene);

            // thanks to AI, it seems that trying to centre
            root.applyCss();
            root.layout();
            double dialogWidth = root.prefWidth(-1);
            double dialogHeight = root.prefHeight(-1);

            var buttonBounds = cancelButton.localToScreen(cancelButton.getBoundsInLocal());
            dialogStage.setX(buttonBounds.getMinX() + buttonBounds.getWidth() / 2 - dialogWidth / 2);
            dialogStage.setY(buttonBounds.getMinY() - dialogHeight - 10);

            dialogStage.showAndWait();

            QuitGameController controller = loader.getController();
            if(controller.isConfirmed()) {
                this.timer.stop();
                SceneManager.show("main.fxml", Constants.APP_TITLE);
            } else {
                canvas.requestFocus();
            }
        } catch (Exception e) {
        }
    }
}
