package com.example.oosdtetrisgroup1.commands;

import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.enums.SoundEvent;
import com.example.oosdtetrisgroup1.util.AudioEngine;

public final class MoveRightCommand implements Command {
    private final Game game;

    public MoveRightCommand(Game game) {
        this.game = game;
    }

    @Override
    public void execute() {
        if (game.moveRight()) AudioEngine.playSound(SoundEvent.MOVE);
    }
}
