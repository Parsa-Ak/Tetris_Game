package com.example.oosdtetrisgroup1.services;

import com.example.oosdtetrisgroup1.model.HighScoreRecord;
import com.example.oosdtetrisgroup1.model.HighScores;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HighScoreServiceTest {

    @Test
    public void validateIsNotHighScoreWhenScoreIsZero() {
        var scores = createHighScores(0);
        assertFalse(HighScoreService.isHighScore(0, scores));

        scores = createHighScores(10);
        assertFalse(HighScoreService.isHighScore(0, scores));
    }

    @Test
    public void validateIsHighScoreWhenScoreMatchesLowestValue() {
        var scores = createHighScores(10);
        assertFalse(HighScoreService.isHighScore(99, scores));
        assertTrue(HighScoreService.isHighScore(100, scores));
        assertTrue(HighScoreService.isHighScore(1000, scores));
    }

    @Test
    public void validateIsHighScoreWhenTableNotFull() {
        for(int i = 1; i < 10; i+=1) {
            var scores = createHighScores(i);
            assertTrue(HighScoreService.isHighScore(100, scores));
        }
    }

    @Test
    public void validateIsHighScoreWhenTableFullAndScoreMatchesLowest() {
        var scores = createHighScores(10);
        assertTrue(HighScoreService.isHighScore(100, scores));
        assertFalse(HighScoreService.isHighScore(99, scores));
    }

    private HighScores createHighScores(int count){
        HighScores scores = new HighScores();

        for(int i = 1; i <= count; i++){
            scores.addRecord(new HighScoreRecord("test",i*100, "test config"));
        }

        return scores;
    }
}
