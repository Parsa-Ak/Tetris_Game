package com.example.oosdtetrisgroup1.commands;

import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.util.AppContext;
import javafx.scene.control.Label;

public final class ToggleSoundCommand implements Command {
    private final Game game;
    private final Label lblSound;

    ToggleSoundCommand(Game game, Label lblSound) {
        this.game = game;
        this.lblSound = lblSound;
    }

    @Override
    public void execute() {
        if (game.isGameOver()) return;
        boolean newValue = !AppContext.getConfig().enableSoundEffects();
        lblSound.setText("Sound: " + (newValue ? "ON" : "OFF"));
        AppContext.setConfig(AppContext.getConfig().withSoundEffects(newValue));
    }
}
