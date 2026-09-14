package com.example.oosdtetrisgroup1.commands;

import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.AudioEngine;
import javafx.scene.control.Label;

public final class ToggleMusicCommand implements Command {
    private final Game game;
    private final Label lblMusic;

    ToggleMusicCommand(Game game, Label lblMusic) {
        this.game = game;
        this.lblMusic = lblMusic;
    }

    @Override
    public void execute() {
        if (game.isGameOver()) return;
        boolean newValue = !AppContext.getConfig().enableMusic();
        lblMusic.setText("Music: " + (newValue ? "ON" : "OFF"));
        AppContext.setConfig(AppContext.getConfig().withMusic(newValue));
        if (newValue) {
            AudioEngine.startMusic();
        } else {
            AudioEngine.stopMusic();
        }
    }
}
