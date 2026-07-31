package com.example.oosdtetrisgroup1.model;

public record TetrisConfiguration(
    int fieldWidth,
    int fieldHeight,
    int gameLevel,
    boolean enableMusic,
    boolean enableSoundEffects,
    boolean aiPlay,
    boolean extendedMode
) {

    public static final TetrisConfiguration DEFAULT = new TetrisConfiguration();

    public TetrisConfiguration() {
        this(10, 20, 1, true, true, false, false);
    }
}
