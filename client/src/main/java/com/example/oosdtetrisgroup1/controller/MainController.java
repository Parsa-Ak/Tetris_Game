package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

/**
 * Controller for the main view
 */
public class MainController {
    @FXML
    private final int BUTTON_WIDTH = 150;

    @FXML
    private void onExitApp(ActionEvent actionEvent) {
        Platform.exit();
    }

    @FXML
    private void onPlay(ActionEvent actionEvent) {
        boolean twoPlayer = AppContext.getConfig().extendedMode();
        SceneManager.show(twoPlayer ? "twoplayer.fxml" : "tetris.fxml", Constants.APP_TITLE);
    }

    @FXML
    private void onHighScores(ActionEvent actionEvent) {
        SceneManager.show("highscores.fxml", Constants.APP_TITLE);
    }

    @FXML
    public void onConfig(ActionEvent actionEvent) {
        SceneManager.show("config.fxml", Constants.APP_TITLE);
    }
}
