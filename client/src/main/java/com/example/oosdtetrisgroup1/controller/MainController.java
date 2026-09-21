package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.exceptions.TetrisException;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

/**
 * Controller for the main view
 */
public class MainController {
    @FXML
    private void onExitApp(ActionEvent actionEvent) {
        Platform.exit();
    }

    @FXML
    private void onPlay(ActionEvent actionEvent) throws TetrisException {
        SceneManager.show("tetris.fxml", Constants.APP_TITLE);
    }

    @FXML
    private void onHighScores(ActionEvent actionEvent) throws TetrisException {
        SceneManager.show("highscores.fxml", Constants.APP_TITLE);
    }

    @FXML
    public void onConfig(ActionEvent actionEvent) throws TetrisException {
        SceneManager.show("config.fxml", Constants.APP_TITLE);
    }
}
