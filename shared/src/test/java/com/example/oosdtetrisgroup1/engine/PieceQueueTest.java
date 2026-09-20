package com.example.oosdtetrisgroup1.engine;

import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

class PieceQueueTest {

    @Test
    void lanesSeeTheSamePieceSequenceEvenWhenConsumedUnevenly() {
        PieceQueue queue = new PieceQueue();
        PieceQueue.Lane laneA = queue.newLane();
        PieceQueue.Lane laneB = queue.newLane();

        // Lane A races ahead (peeks and takes) before lane B takes anything at all.
        TetronimoShape a1 = laneA.takeNext();
        TetronimoShape a2Peek = laneA.peekNext();
        TetronimoShape a2 = laneA.takeNext();
        assertSame(a2Peek, a2, "peeking must not change what the following take returns");

        TetronimoShape b1 = laneB.takeNext();
        TetronimoShape b2 = laneB.takeNext();

        assertSame(a1, b1, "piece #1 must be identical for every lane");
        assertSame(a2, b2, "piece #2 must be identical for every lane");

        for (int i = 0; i < 50; i++) {
            assertSame(laneA.takeNext(), laneB.takeNext(), "piece #" + (i + 3) + " must be identical for every lane");
        }
    }

    @Test
    void twoGamesSharingAQueueSpawnTheSameFirstPiece() {
        // Mirrors how two-player mode wires this up: both lanes must be registered
        // before either Game is constructed, since Game.spawnPiece() runs inside the
        // constructor and would otherwise consume - and broadcast - a piece before
        // the second lane exists to receive it.
        PieceQueue queue = new PieceQueue();
        PieceQueue.Lane laneOne = queue.newLane();
        PieceQueue.Lane laneTwo = queue.newLane();

        Game gameOne = new Game(10, 20, laneOne);
        Game gameTwo = new Game(10, 20, laneTwo);

        assertSame(gameOne.getCurrentPiece(), gameTwo.getCurrentPiece(),
                "both games must spawn with the exact same first piece");
    }

    @Test
    void singleLanePeekMatchesTheFollowingTake() {
        PieceQueue queue = new PieceQueue();
        PieceQueue.Lane lane = queue.newLane();

        TetronimoShape peeked = lane.peekNext();
        TetronimoShape taken = lane.takeNext();

        assertSame(peeked, taken);
    }
}
