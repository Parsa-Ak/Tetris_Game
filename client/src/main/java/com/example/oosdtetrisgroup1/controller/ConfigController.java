package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.enums.PlayerMode;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.example.oosdtetrisgroup1.services.ConfigSaveService;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

/**
 * Controller for the configuration view
 */
public class ConfigController {

    public Slider fieldWidth;
    public Slider fieldHeight;
    public Slider gameLevel;
    public CheckBox music;
    public CheckBox soundEffect;
    public CheckBox aiPlay;
    public CheckBox extendedMode;
    public Label fieldWidthValue;
    public Label fieldHeightValue;
    public Label gameLevelValue;
    public Label musicValue;
    public Label soundEffectValue;
    public Label aiPlayValue;
    public Label extendedModeValue;

    public RadioButton p1Human;
    public RadioButton p1Ai;
    public RadioButton p1External;

    public RadioButton p2Human;
    public RadioButton p2Ai;
    public RadioButton p2External;

    @FXML
    private ToggleGroup playerOneGroup;

    @FXML
    private ToggleGroup playerTwoGroup;

    @FXML
    private TetrisConfiguration Config;

    public ConfigController() {
        Config = AppContext.getConfig();
    }

    private PlayerMode playerOneMode = PlayerMode.HUMAN;
    private PlayerMode playerTwoMode = PlayerMode.AI;

    /**
     * Setup the view and display the current configuration settings
     */
    public void initialize() {
        UpdateLabelValues();
        fieldWidth.setValue(Config.fieldWidth());
        fieldHeight.setValue(Config.fieldHeight());
        gameLevel.setValue(Config.gameLevel());
        music.selectedProperty().setValue(Config.enableMusic());
        soundEffect.selectedProperty().setValue(Config.enableSoundEffects());
        extendedMode.selectedProperty().setValue(Config.extendedMode());
        playerOneMode = Config.playerOneMode();
        playerTwoMode = Config.playerTwoMode();
        this.onSetPlayerMode(this.p1Human, this.p1Ai, p1External, Config.playerOneMode());
        this.onSetPlayerMode(this.p2Human, this.p2Ai, p2External, Config.playerTwoMode());
        this.enablePlayerTwoOptions();
    }

    @FXML
    public void onBack() {
        saveConfiguration();
        SceneManager.show("main.fxml", Constants.APP_TITLE);
    }

    private void saveConfiguration() {
        if (!new ConfigSaveService().write(Config, Constants.CONFIG_FILE)) {
            SceneManager.showError("Could not save the configuration file. Your settings may not persist.");
        }
    }

    /**
     * Update the config with new values
     */
    private void SetConfig() {
        AppContext.setConfig(new TetrisConfiguration(
                (int) fieldWidth.getValue(),
                (int) fieldHeight.getValue(),
                (int) gameLevel.getValue(),
                music.isSelected(),
                soundEffect.isSelected(),
                extendedMode.isSelected(),
                playerOneMode,
                playerTwoMode,
                this.Config.aiServerHost(),
                this.Config.aiServerPort()
        ));
        this.Config = AppContext.getConfig();
        this.UpdateLabelValues();
    }

    /**
     * Update the labels in the view to match the current configuration
     */
    private void UpdateLabelValues() {
        fieldWidthValue.textProperty().setValue(String.valueOf(Config.fieldWidth()));
        fieldHeightValue.textProperty().setValue(String.valueOf(Config.fieldHeight()));
        gameLevelValue.textProperty().setValue(String.valueOf(Config.gameLevel()));
        musicValue.textProperty().setValue(Config.enableMusic() ? "On" : "Off");
        soundEffectValue.textProperty().setValue(Config.enableSoundEffects() ? "On" : "Off");
        extendedModeValue.textProperty().setValue(Config.extendedMode() ? "On" : "Off");
    }

    public void onFieldWidthChanged(MouseEvent mouseEvent) {
        this.SetConfig();
    }

    public void onFieldHeightChanged(MouseEvent mouseEvent) {
        this.SetConfig();
    }

    public void onGameLevelChanged(MouseEvent mouseEvent) {
        this.SetConfig();
    }

    public void onMusicToggle(ActionEvent actionEvent) {
        this.SetConfig();
    }

    public void onSoundToggle(ActionEvent actionEvent) {
        this.SetConfig();
    }

    public void onAiToggle(ActionEvent actionEvent) {
        this.SetConfig();
    }

    public void onExtendedModeToggle(ActionEvent actionEvent) {
        this.SetConfig();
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
        this.SetConfig();
    }

    public void togglePlayerTwo(ActionEvent actionEvent) {
        playerTwoMode = onGetPlayerMode(p2Human, p2Ai, p2External);
        this.SetConfig();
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
}
