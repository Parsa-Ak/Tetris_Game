package com.example.oosdtetrisgroup1.commands;

import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.enums.SoundEvent;
import com.example.oosdtetrisgroup1.util.AudioEngine;

public final class MoveLeftCommand implements Command {
    private final Game game;

    public MoveLeftCommand(Game game) {
        this.game = game;
    }

    @Override
    public void execute() {
        if (game.moveLeft()) AudioEngine.playSound(SoundEvent.MOVE);
    }
}
