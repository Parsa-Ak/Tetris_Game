package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.model.TetrisConfiguration;

public final class AppContext {
    private static TetrisConfiguration config = TetrisConfiguration.DEFAULT;

    private AppContext() {}

    public static TetrisConfiguration getConfig() { return config; }
    public static void setConfig(TetrisConfiguration newConfig) { config = newConfig;}
}
