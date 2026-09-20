package com.example.oosdtetrisgroup1;

public class TickConstants {
    /// Standard tick-speed curve: level 1 falls every 680ms, level 10 (and above)
    /// every 180ms, linearly interpolated in between.
    public static final long LEVEL_ONE_TICK_NANOS = 680_000_000L;
    public static final long LEVEL_TEN_TICK_NANOS = 180_000_000L;
}
