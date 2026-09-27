package com.example.oosdtetrisgroup1.model;

import com.example.oosdtetrisgroup1.TickConstants;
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
        int aiServerPort,
        long levelOneSpeed,
        long levelTenSpeed,
        boolean showGhostPiece
) {

    /// Initialise a default instance of the configuration
    public static final TetrisConfiguration DEFAULT = new TetrisConfiguration();

    /// Create a new default instance with the required values
    private TetrisConfiguration() {
        this(10, 20, 1, true, true, false, PlayerMode.HUMAN, PlayerMode.AI, AiNetDefaults.DEFAULT_HOST, AiNetDefaults.DEFAULT_PORT, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, false);
    }

    /// Copy this configuration with a new field width
    public TetrisConfiguration withFieldWidth(int fieldWidth) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, showGhostPiece);
    }

    /// Copy this configuration with a new field height
    public TetrisConfiguration withFieldHeight(int fieldHeight) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, showGhostPiece);
    }

    /// Copy this configuration with a new starting game level
    public TetrisConfiguration withGameLevel(int gameLevel) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, showGhostPiece);
    }

    /// Copy this configuration with music toggled
    ///
    /// @param enableMusic The new value for enableMusic
    /// @return A new configuration with every other field unchanged
    public TetrisConfiguration withMusic(boolean enableMusic) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, showGhostPiece);
    }

    /// Copy this configuration with sound effects toggled
    ///
    /// @param enableSoundEffects The new value for enableSoundEffects
    /// @return A new configuration with every other field unchanged
    public TetrisConfiguration withSoundEffects(boolean enableSoundEffects) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, showGhostPiece);    }

    /// Copy this configuration with extended (two-player) mode toggled
    public TetrisConfiguration withExtendedMode(boolean extendedMode) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, showGhostPiece);
    }

    /// Copy this configuration with a new player one mode
    public TetrisConfiguration withPlayerOneMode(PlayerMode playerOneMode) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, showGhostPiece);
    }

    /// Copy this configuration with a new player two mode
    public TetrisConfiguration withPlayerTwoMode(PlayerMode playerTwoMode) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, showGhostPiece);
    }

    /// Copy this configuration with a new AI server host
    public TetrisConfiguration withAiServerHost(String aiServerHost) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, showGhostPiece);
    }

    /// Copy this configuration with a new AI server port
    public TetrisConfiguration withAiServerPort(int aiServerPort) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, TickConstants.LEVEL_ONE_TICK_NANOS, TickConstants.LEVEL_TEN_TICK_NANOS, showGhostPiece);
    }

    /// Copy this configuration with a new level 1 speed
    public TetrisConfiguration withLevelOneSpeed(long newSpeed) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, newSpeed, levelTenSpeed, showGhostPiece);
    }

    /// Copy this configuration with a new level 10 speed
    public TetrisConfiguration withLevelTenSpeed(long newSpeed) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, levelOneSpeed, newSpeed, showGhostPiece);
    }

    /// Copy this configuration showing/hiding ghost piece
    public TetrisConfiguration withGhostPiece(boolean enableGhostPiece) {
        return new TetrisConfiguration(fieldWidth, fieldHeight, gameLevel, enableMusic, enableSoundEffects, extendedMode, playerOneMode, playerTwoMode, aiServerHost, aiServerPort, levelOneSpeed, levelTenSpeed, enableGhostPiece);
    }

    /// Determine if we have any AI players at all
    /// @return true if an ai player, false if human
    public boolean haveAiPlayer() {
        return playerOneMode != PlayerMode.HUMAN && playerTwoMode != PlayerMode.HUMAN;
    }

    /// Get the name of the current configuration
    /// @return A string of the current configuration name
    public String getName() {
        return this.fieldWidth() + "x" + this.fieldHeight() + "(" + this.gameLevel + ")";
    }
}
