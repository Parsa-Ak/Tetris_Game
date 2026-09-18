package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.enums.TetronimoType;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.util.TetronimoFactory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/// A source of upcoming pieces, shared between one or more independent consumers via
/// [Lane]s. A single instance can be handed to multiple [Game]s (e.g. two-player mode)
/// and each will see the exact same piece sequence, in order, no matter how fast each
/// one consumes it: the first lane to need a not-yet-generated piece triggers the
/// generation, and that piece is fanned out to every lane (including lanes that haven't
/// caught up yet), so no two lanes can ever diverge.
public class PieceQueue {

    private final Random rnd = new Random();
    private final List<Deque<TetronimoShape>> lanes = new ArrayList<>();

    private TetronimoShape generate() {
        var values = TetronimoType.values();
        return TetronimoFactory.generate(values[rnd.nextInt(values.length)]);
    }

    /// Register a new consumer of this queue
    ///
    /// @return a lane that will see the same piece sequence as every other lane on
    ///         this queue, consumed independently and at its own pace
    public Lane newLane() {
        Deque<TetronimoShape> buffer = new ArrayDeque<>();
        lanes.add(buffer);
        return new Lane(buffer);
    }

    private void ensureAvailable(Deque<TetronimoShape> buffer) {
        if (buffer.isEmpty()) {
            TetronimoShape piece = generate();
            for (Deque<TetronimoShape> lane : lanes) {
                lane.add(piece);
            }
        }
    }

    /// One consumer's view onto the shared piece sequence
    public final class Lane {
        private final Deque<TetronimoShape> buffer;

        private Lane(Deque<TetronimoShape> buffer) {
            this.buffer = buffer;
        }

        /// Look at the piece that will be handed out next, without consuming it
        ///
        /// @return the upcoming piece
        public TetronimoShape peekNext() {
            ensureAvailable(buffer);
            return buffer.peekFirst();
        }

        /// Consume the upcoming piece
        ///
        /// @return the piece that was next
        public TetronimoShape takeNext() {
            ensureAvailable(buffer);
            return buffer.poll();
        }
    }
}
