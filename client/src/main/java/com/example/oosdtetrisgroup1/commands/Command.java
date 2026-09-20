package com.example.oosdtetrisgroup1.commands;

/// A single key-bound player action, decoupled from the key that triggers it.
/// See the concrete `*Command` classes for the actions `TetrisController` maps its keys to.
public interface Command {
    void execute();
}
