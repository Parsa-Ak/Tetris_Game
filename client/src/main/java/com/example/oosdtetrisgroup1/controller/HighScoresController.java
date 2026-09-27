package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.exceptions.TetrisException;
import com.example.oosdtetrisgroup1.model.HighScoreRecord;
import com.example.oosdtetrisgroup1.model.HighScores;
import com.example.oosdtetrisgroup1.services.HighScoreSaveService;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.nio.file.Path;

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
    private TableColumn<HighScoreRecord, String> configColumn;

    @FXML
    /**
     * Setup the view with the current high scores in the system
     */
    private void initialize() {
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().name()));
        scoreColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().score()).asObject());
        configColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().config()));
        rankColumn.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : String.valueOf(getIndex() + 1));
            }
        });

        highScores.getItems().setAll(AppContext.getHighScores().getRecords());
    }

    @FXML
    public void onBack() throws TetrisException {
        SceneManager.show("main.fxml", Constants.APP_TITLE);
    }

    @FXML
    public void onClearHighScores(ActionEvent actionEvent) {
        AppContext.setHighScores(new HighScores());
        this.highScores.getItems().clear();

        // ensure we clear whats on disc too
        if (!new HighScoreSaveService().write(AppContext.getHighScores(),
                Path.of(AppContext.getApplicationPath(), Constants.HIGHSCORES_FILE).toString())) {
            SceneManager.showError("Could not save the high scores file.");
        }
    }
}
