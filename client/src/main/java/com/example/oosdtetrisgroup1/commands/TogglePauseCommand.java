package com.example.oosdtetrisgroup1.commands;

import com.example.oosdtetrisgroup1.engine.Game;
import javafx.scene.control.Label;

public final class TogglePauseCommand implements Command {
    private final Game game;
    private final Label pauseLabel;
    private final Label pauseHintLabel;

    TogglePauseCommand(Game game, Label pauseLabel, Label pauseHintLabel) {
        this.game = game;
        this.pauseLabel = pauseLabel;
        this.pauseHintLabel = pauseHintLabel;
    }

    @Override
    public void execute() {
        if (game.isPaused()) {
            pauseLabel.setText("");
            pauseHintLabel.setText("");
            game.resume();
        } else {
            pauseLabel.setText("PAUSED");
            pauseHintLabel.setText("Press P to continue");
            game.pause();
        }
    }
}
