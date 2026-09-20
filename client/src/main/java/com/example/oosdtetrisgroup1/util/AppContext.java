package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.model.HighScores;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;

/**
 * This is a singleton class that holds the current applications configuration
 */
public final class AppContext {

    private static final AppContext instance = new AppContext();

    private TetrisConfiguration config = TetrisConfiguration.DEFAULT;
    private HighScores highScores = new HighScores();
    private String applicationPath;

    private AppContext() {
    }

    /// Return the single shared instance of the application context
    ///
    /// @return The singleton instance
    public static AppContext getInstance() {
        return instance;
    }

    /// Return the directory the application was launched from, used to resolve
    /// the config/high-score save file paths
    ///
    /// @return The application's working directory
    public static String getApplicationPath() {
        return instance.applicationPath;
    }

    /// Set the directory the application was launched from
    ///
    /// @param applicationPath The application's working directory
    public static void setApplicationPath(String applicationPath) {
        instance.applicationPath = applicationPath;
    }

    /// Return the current configuration
    ///
    /// @return The current configuration
    public static TetrisConfiguration getConfig() {
        return instance.config;
    }

    /// Set the configuration to a new copy
    ///
    /// @param newConfig The new configuration to change to
    public static void setConfig(TetrisConfiguration newConfig) {
        instance.config = newConfig;
    }

    /// Load the current high scores from disk
    /// @param newHighScores - the current high scores
    public static void setHighScores(HighScores newHighScores) {
        instance.highScores = newHighScores;
    }

    /// Return the current high scores
    /// @return The current high score records
    public static HighScores getHighScores() {
        return instance.highScores;
    }
}
