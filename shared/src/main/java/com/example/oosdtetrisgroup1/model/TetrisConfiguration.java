package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.enums.AiMode;
import com.example.oosdtetrisgroup1.enums.PlayerMode;
import com.example.oosdtetrisgroup1.net.AiNetDefaults;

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
 * @param aiServerHost The host of the AiServer to use when aiMode is REMOTE
 * @param aiServerPort The port of the AiServer to use when aiMode is REMOTE
 */
public record TetrisConfiguration(
        int fieldWidth,
        int fieldHeight,
        int gameLevel,
        boolean enableMusic,
        boolean enableSoundEffects,
        boolean extendedMode,
        PlayerMode playerOneMode,
        PlayerMode playerTwoMode,
        String aiServerHost,
        int aiServerPort
) {

    /// Initialise a default instance of the configuration
    public static final TetrisConfiguration DEFAULT = new TetrisConfiguration();

    /// Create a new default instance with the required values
    private TetrisConfiguration() {
        this(10, 20, 1, true, true, false, PlayerMode.HUMAN, PlayerMode.AI, AiNetDefaults.DEFAULT_HOST, AiNetDefaults.DEFAULT_PORT);
    }

    /// Copy this configuration with music toggled
    ///
    /// @param enableMusic The new value for enableMusic
    /// @return A new configuration with every other field unchanged
    public TetrisConfiguration withMusic(boolean enableMusic) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort);
    }

    /// Copy this configuration with sound effects toggled
    ///
    /// @param enableSoundEffects The new value for enableSoundEffects
    /// @return A new configuration with every other field unchanged
    public TetrisConfiguration withSoundEffects(boolean enableSoundEffects) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort);
    }

    /// Determine if we have any AI players at all
    /// @return true if an ai player, false if human
    public boolean haveAiPlayer() {
        return playerOneMode != PlayerMode.HUMAN && playerTwoMode != PlayerMode.HUMAN;
    }
}
