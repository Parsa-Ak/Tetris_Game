package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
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

    @FXML
    private TetrisConfiguration Config;

    public ConfigController() {
        Config = AppContext.getConfig();
    }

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
        aiPlay.selectedProperty().setValue(Config.aiPlay());
        extendedMode.selectedProperty().setValue(Config.extendedMode());
    }

    @FXML
    public void onBack() {
        SceneManager.show("main.fxml", Constants.APP_TITLE);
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
                aiPlay.isSelected(),
                extendedMode.isSelected()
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
        aiPlayValue.textProperty().setValue(Config.aiPlay() ? "On" : "Off");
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
    }
}
