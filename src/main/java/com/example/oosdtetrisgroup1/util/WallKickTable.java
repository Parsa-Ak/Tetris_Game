package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.enums.TetronimoType;

/// The Super Rotation System (SRS) wall kick data.
///
/// When a piece rotates and the naive result overlaps a wall, floor, or another
/// block, SRS retries a short, fixed sequence of offsets (in order) before giving
/// up. This is what lets pieces rotate correctly right up against the edges of
/// the board.
///
/// Only clockwise rotation is supported by this game, so only the four clockwise
/// transitions (spawn->R, R->2, 2->L, L->spawn) are stored, indexed by the piece's
/// current rotation state (0=spawn, 1=R, 2=2, 3=L).
///
/// The offsets here are adapted from the standard Tetris Guideline SRS tables,
/// which assume a coordinate system where +y is up. This game's board grows
/// downward (+y is down), so every y offset below is negated relative to the
/// guideline reference tables.
public final class WallKickTable {

    private WallKickTable() {
    }

    // {dx, dy} tests to attempt in order, one row per "from" rotation state (0..3)
    private static final int[][][] JLSTZ_KICKS = {
            {{0, 0}, {-1, 0}, {-1, -1}, {0, 2}, {-1, 2}},  // spawn -> R
            {{0, 0}, {1, 0}, {1, 1}, {0, -2}, {1, -2}},    // R -> 2
            {{0, 0}, {1, 0}, {1, -1}, {0, 2}, {1, 2}},     // 2 -> L
            {{0, 0}, {-1, 0}, {-1, 1}, {0, -2}, {-1, -2}}, // L -> spawn
    };

    private static final int[][][] I_KICKS = {
            {{0, 0}, {-2, 0}, {1, 0}, {-2, 1}, {1, -2}},   // spawn -> R
            {{0, 0}, {-1, 0}, {2, 0}, {-1, -2}, {2, 1}},   // R -> 2
            {{0, 0}, {2, 0}, {-1, 0}, {2, -1}, {-1, 2}},   // 2 -> L
            {{0, 0}, {1, 0}, {-2, 0}, {1, 2}, {-2, -1}},   // L -> spawn
    };

    /// Get the ordered list of {dx, dy} offsets to try for a clockwise rotation
    ///
    /// @param type      The type of piece being rotated (O has no meaningful kicks; callers should skip it)
    /// @param fromState The piece's rotation state before this rotation (0=spawn, 1=R, 2=2, 3=L)
    /// @return The offsets to try, in order, stopping at the first one that fits
    public static int[][] getKicks(TetronimoType type, int fromState) {
        int[][][] table = (type == TetronimoType.I) ? I_KICKS : JLSTZ_KICKS;
        return table[fromState];
    }
}
