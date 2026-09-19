package com.example.oosdtetrisgroup1.commands;

import com.example.oosdtetrisgroup1.controller.PlayerRuntime;

public final class SoftDropCommand implements Command {
    private final PlayerRuntime runtime;

    public SoftDropCommand(PlayerRuntime runtime) {
        this.runtime = runtime;
    }

    @Override
    public void execute() {
        runtime.setSoftDropping(true);
    }
}
