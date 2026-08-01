package com.example.oosdtetrisgroup1.model;

/***
 * The represents the configuration of the tetris game
 *
 * @param fieldWidth How many columns are there in the playing board?
 * @param fieldHeight How many rows are there in the playing board?
 * @param gameLevel What is the level of difficulty for the game?
 * @param enableMusic Enable the music to be playing?
 * @param enableSoundEffects Enable for sound effects to happen?
 * @param aiPlay Enable AI mode of the game (Demo mode)
 * @param extendedMode Enable extended mode
 */
public record TetrisConfiguration(
        int fieldWidth,
        int fieldHeight,
        int gameLevel,
        boolean enableMusic,
        boolean enableSoundEffects,
        boolean aiPlay,
        boolean extendedMode
) {

    /// Initialise a default instance of the configuration
    public static final TetrisConfiguration DEFAULT = new TetrisConfiguration();

    /// Create a new default instance with the required values
    private TetrisConfiguration() {
        this(10, 20, 1, true, true, false, false);
    }
}
