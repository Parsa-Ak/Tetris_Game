package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.model.TetrisConfiguration;

/**
 * This is a singleton class that holds the current applications configuration
 */
public final class AppContext {

    private static TetrisConfiguration config = TetrisConfiguration.DEFAULT;

    private AppContext() {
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
}
