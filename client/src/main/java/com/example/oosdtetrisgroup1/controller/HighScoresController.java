package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.model.HighScoreRecord;
import com.example.oosdtetrisgroup1.util.HighScoreFactory;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Controller for the highscores view
 */
public class HighScoresController {

    @FXML
    private TableView<HighScoreRecord> highScores;
    @FXML
    private TableColumn<HighScoreRecord, Integer> rankColumn;
    @FXML
    private TableColumn<HighScoreRecord, String> nameColumn;
    @FXML
    private TableColumn<HighScoreRecord, Integer> scoreColumn;

    @FXML
    /**
     * Setup the view with the current high scores in the system
     */
    private void initialize() {
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().name()));
        scoreColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().score()).asObject());
        rankColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : String.valueOf(getIndex() + 1));
            }
        });

        // generate random high scores. NOTE: this will stay constant for the life of the application
        highScores.getItems().setAll(HighScoreFactory.generate(10));
    }

    @FXML
    public void onBack() {
        SceneManager.show("main.fxml", Constants.APP_TITLE);
    }
}
