package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.enums.PlayerMode;
import com.example.oosdtetrisgroup1.exceptions.TetrisException;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.example.oosdtetrisgroup1.services.ConfigSaveService;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;

import java.awt.*;

/**
 * Controller for the configuration view
 */
public class ConfigController {

    public Slider fieldWidth;
    public Slider fieldHeight;
    public Slider gameLevel;
    public Slider levelOneSpeed;
    public Slider levelTenSpeed;
    public CheckBox music;
    public CheckBox soundEffect;
    public CheckBox extendedMode;
    public Label fieldWidthValue;
    public Label fieldHeightValue;
    public Label gameLevelValue;
    public Label musicValue;
    public Label soundEffectValue;
    public Label extendedModeValue;
    public Label levelOneSpeedValue;
    public Label levelTenSpeedValue;

    public RadioButton p1Human;
    public RadioButton p1Ai;
    public RadioButton p1External;

    public RadioButton p2Human;
    public RadioButton p2Ai;
    public RadioButton p2External;
    public CheckBox chkBoxshowGhostPiece;
    public Label showGhostPiece;

    @FXML
    private ToggleGroup playerOneGroup;

    @FXML
    private ToggleGroup playerTwoGroup;

    @FXML
    private TetrisConfiguration config;

    public ConfigController() {
        config = AppContext.getConfig();
    }

    private PlayerMode playerOneMode = PlayerMode.HUMAN;
    private PlayerMode playerTwoMode = PlayerMode.AI;

    /**
     * Setup the view and display the current configuration settings
     */
    public void initialize() {
        updateLabelValues();
        fieldWidth.setValue(config.fieldWidth());
        fieldHeight.setValue(config.fieldHeight());
        gameLevel.setValue(config.gameLevel());
        levelOneSpeed.setValue(config.levelOneSpeed() / 1_000_000);
        levelTenSpeed.setValue(config.levelTenSpeed() / 1_000_000);
        music.selectedProperty().setValue(config.enableMusic());
        soundEffect.selectedProperty().setValue(config.enableSoundEffects());
        extendedMode.selectedProperty().setValue(config.extendedMode());
        playerOneMode = config.playerOneMode();
        playerTwoMode = config.playerTwoMode();
        this.onSetPlayerMode(this.p1Human, this.p1Ai, p1External, config.playerOneMode());
        this.onSetPlayerMode(this.p2Human, this.p2Ai, p2External, config.playerTwoMode());
        chkBoxshowGhostPiece.selectedProperty().setValue(config.showGhostPiece());
        this.enablePlayerTwoOptions();
    }

    @FXML
    public void onBack() throws TetrisException {
        saveConfiguration();
        SceneManager.show("main.fxml", Constants.APP_TITLE);
    }

    private void saveConfiguration() {
        if (!new ConfigSaveService().write(config, Constants.CONFIG_FILE)) {
            SceneManager.showError("Could not save the configuration file. Your settings may not persist.");
        }
    }

    /**
     * Update the config with new values
     */
    private void setConfig() {
        AppContext.setConfig(config
                .withFieldWidth((int) fieldWidth.getValue())
                .withFieldHeight((int) fieldHeight.getValue())
                .withGameLevel((int) gameLevel.getValue())
                .withMusic(music.isSelected())
                .withSoundEffects(soundEffect.isSelected())
                .withExtendedMode(extendedMode.isSelected())
                .withPlayerOneMode(playerOneMode)
                .withPlayerTwoMode(playerTwoMode)
                .withLevelOneSpeed((long) levelOneSpeed.getValue() * 1_000_000)
                .withLevelTenSpeed((long) levelTenSpeed.getValue() * 1_000_000)
                .withGhostPiece(chkBoxshowGhostPiece.isSelected())
        );
        this.config = AppContext.getConfig();
        this.updateLabelValues();
    }

    /**
     * Update the labels in the view to match the current configuration
     */
    private void updateLabelValues() {
        fieldWidthValue.textProperty().setValue(String.valueOf(config.fieldWidth()));
        fieldHeightValue.textProperty().setValue(String.valueOf(config.fieldHeight()));
        gameLevelValue.textProperty().setValue(String.valueOf(config.gameLevel()));
        setBooleanValue(musicValue, config.enableMusic());
        setBooleanValue(soundEffectValue, config.enableSoundEffects());
        setBooleanValue(extendedModeValue, config.extendedMode());
        levelOneSpeedValue.textProperty().setValue(config.levelOneSpeed() / 1_000_000 + " ms");
        levelTenSpeedValue.textProperty().setValue(config.levelTenSpeed() / 1_000_000 + " ms");
        setBooleanValue(showGhostPiece, config.showGhostPiece());
    }

    private void setBooleanValue(Label lbl, boolean value) {
        lbl.textProperty().setValue(value ? "On": "Off");
    }

    public void onFieldWidthChanged(MouseEvent mouseEvent) {
        this.setConfig();
    }

    public void onFieldHeightChanged(MouseEvent mouseEvent) {
        this.setConfig();
    }

    public void onGameLevelChanged(MouseEvent mouseEvent) {
        this.setConfig();
    }

    public void onLevelOneSpeedChanged(MouseEvent mouseEvent) {
        this.setConfig();
    }

    public void onLevelTenSpeedChanged(MouseEvent mouseEvent) {
        this.setConfig();
    }

    public void onMusicToggle(ActionEvent actionEvent) {
        this.setConfig();
    }

    public void onSoundToggle(ActionEvent actionEvent) {
        this.setConfig();
    }

    public void onAiToggle(ActionEvent actionEvent) {
        this.setConfig();
    }

    public void onExtendedModeToggle(ActionEvent actionEvent) {
        this.setConfig();
        this.enablePlayerTwoOptions();
    }

    private void enablePlayerTwoOptions() {
        var enablePlayer2 = !this.extendedMode.isSelected();
        this.p2Human.setDisable(enablePlayer2);
        this.p2Ai.setDisable(enablePlayer2);
        this.p2External.setDisable(enablePlayer2);
    }

    public void togglePlayerOne(ActionEvent actionEvent) {
        playerOneMode = onGetPlayerMode(p1Human, p1Ai, p1External);
        this.setConfig();
    }

    public void togglePlayerTwo(ActionEvent actionEvent) {
        playerTwoMode = onGetPlayerMode(p2Human, p2Ai, p2External);
        this.setConfig();
    }

    private PlayerMode onGetPlayerMode(RadioButton isHuman, RadioButton isAi, RadioButton isExternal) {
        if (isHuman.isSelected()) {
            return PlayerMode.HUMAN;
        } else if (isAi.isSelected()) {
            return PlayerMode.AI;
        } else {
            return PlayerMode.EXTERNAL;
        }
    }

    private void onSetPlayerMode(RadioButton btnHuman, RadioButton btnAi, RadioButton btnExternal, PlayerMode player) {
        btnHuman.setSelected(false);
        btnAi.setSelected(false);
        btnExternal.setSelected(false);

        if (player ==  PlayerMode.HUMAN) {
            btnHuman.setSelected(true);
        } else if (player ==  PlayerMode.AI) {
            btnAi.setSelected(true);
        } else {
            btnExternal.setSelected(true);
        }
    }

    public void onGhostPieceToggle(ActionEvent event) {
        this.setConfig();
    }
}
