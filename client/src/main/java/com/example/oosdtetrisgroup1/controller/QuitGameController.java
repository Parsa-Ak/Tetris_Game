package com.example.oosdtetrisgroup1.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class QuitGameController {

    @FXML
    public VBox box;
    private boolean confirmed = false;

    @FXML
    public void handleCancel(ActionEvent actionEvent) {
        confirmed = false;
        closeWindow();
    }

    @FXML
    public void handleQuit(ActionEvent actionEvent) {
        confirmed = true;
        closeWindow();
    }

    private void closeWindow() {
        var stage = (Stage) box.getScene().getWindow();
        stage.close();
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
