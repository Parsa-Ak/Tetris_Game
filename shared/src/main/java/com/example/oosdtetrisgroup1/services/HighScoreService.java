package com.example.oosdtetrisgroup1.services;

import com.example.oosdtetrisgroup1.model.HighScores;

public class HighScoreService {

    public static boolean isHighScore(int score, HighScores currentScores) {

        if(score <=0) return false;

        var records = currentScores.getRecords();
        var minScore = currentScores.getLowestScore();

        if((long) records.size() < 10) {
            return true;
        }

        return score >= minScore;
    }
}
