package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.util.TetronimoFactory;

import java.util.Random;

/// A sequence of upcoming pieces. A single instance can be shared between multiple
/// [Game]s (e.g. two-player mode) so they all draw from the same piece order, even
/// though each game consumes from it at its own pace.
public class PieceQueue {

    private final Random rnd = new Random();
    private TetronimoShape next = generate();

    private TetronimoShape generate() {
        var values = TetronimoType.values();
        return TetronimoFactory.generate(values[rnd.nextInt(values.length)]);
    }

    /// Look at the piece that will be handed out next, without consuming it
    ///
    /// @return the upcoming piece
    public TetronimoShape peekNext() {
        return next;
    }

    /// Consume the upcoming piece and refill the preview slot behind it
    ///
    /// @return the piece that was next
    public TetronimoShape takeNext() {
        var piece = next;
        next = generate();
        return piece;
    }
}
