package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.model.HighScores;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;

/**
 * This is a singleton class that holds the current applications configuration
 */
public final class AppContext {

    private static TetrisConfiguration config = TetrisConfiguration.DEFAULT;
    private static HighScores highScores = new HighScores();

    private static String applicationPath;

    private AppContext() {
    }

    /// Return the directory the application was launched from, used to resolve
    /// the config/high-score save file paths
    ///
    /// @return The application's working directory
    public static String getApplicationPath() {
        return applicationPath;
    }

    /// Set the directory the application was launched from
    ///
    /// @param applicationPath The application's working directory
    public static void setApplicationPath(String applicationPath) {
        AppContext.applicationPath = applicationPath;
    }

    /// Return the current configuration
    ///
    /// @return The current configuration
    public static TetrisConfiguration getConfig() {
        return config;
    }

    /// Set the configuration to a new copy
    ///
    /// @param newConfig The new configuration to change to
    public static void setConfig(TetrisConfiguration newConfig) {
        config = newConfig;
    }

    /// Load the current high scores from disk
    /// @param newHighScores - the current high scores
    public static void setHighScores(HighScores newHighScores) {
        highScores = newHighScores;
    }

    /// Return the current high scores
    /// @return The current high score records
    public static HighScores getHighScores() {
        return highScores;
    }
}
