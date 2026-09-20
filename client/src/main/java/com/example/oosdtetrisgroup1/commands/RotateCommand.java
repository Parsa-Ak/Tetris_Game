package com.example.oosdtetrisgroup1.commands;

import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.enums.SoundEvent;
import com.example.oosdtetrisgroup1.util.AudioEngine;

public final class RotateCommand implements Command {
    private final Game game;

    public RotateCommand(Game game) {
        this.game = game;
    }

    @Override
    public void execute() {
        if (game.rotate()) AudioEngine.playSound(SoundEvent.ROTATE);
    }
}
