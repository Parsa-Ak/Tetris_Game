package com.example.oosdtetrisgroup1.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class NameEntryController {

    @FXML
    public VBox box;

    @FXML
    public TextField nameField;

    private String name = "";

    @FXML
    public void handleOk(ActionEvent actionEvent) {
        name = nameField.getText();
        var stage = (Stage) box.getScene().getWindow();
        stage.close();
    }

    public String getName() {
        return name;
    }
}
