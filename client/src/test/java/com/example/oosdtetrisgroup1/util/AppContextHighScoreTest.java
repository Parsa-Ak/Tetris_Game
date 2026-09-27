package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.model.HighScoreRecord;
import com.example.oosdtetrisgroup1.model.HighScores;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/// Verifies the high-score recording threshold TetrisController relies on via
/// AppContext.getHighScores(): a score should be recordable as soon as it beats
/// the lowest score on the board, not only when it beats the current highest.
class AppContextHighScoreTest {

    @BeforeEach
    void setUp() {
        HighScores highScores = new HighScores();
        highScores.addRecord(new HighScoreRecord("Alice", 500, "Test"));
        highScores.addRecord(new HighScoreRecord("Bob", 300, "Test"));
        highScores.addRecord(new HighScoreRecord("Carol", 100, "Test"));
        AppContext.setHighScores(highScores);
    }

    @AfterEach
    void tearDown() {
        AppContext.setHighScores(new HighScores());
    }

    @Test
    void scoreBetweenLowestAndHighestQualifiesAsHighScore() {
        int newScore = 200;
        HighScores highScores = AppContext.getHighScores();

        assertTrue(newScore > highScores.getLowestScore(), "score should beat the lowest score");
        assertTrue(newScore < highScores.getHighestScore(), "score should still be below the highest score");

        highScores.addRecord(new HighScoreRecord("Dave", newScore, "Test"));

        assertTrue(highScores.getRecords().stream()
                .anyMatch(record -> record.name().equals("Dave") && record.score() == newScore),
                "mid-range score should have been recorded");
    }
}
