package com.example.oosdtetrisgroup1.model;

import java.util.ArrayList;
import java.util.Comparator;

public class HighScores {
    private static final int MAX_SIZE = 10;

    public ArrayList<HighScoreRecord> HighScores = new ArrayList<>();

    public int getLowestScore() {
        return this.HighScores.stream()
                .mapToInt(HighScoreRecord::score)
                .min()
                .orElse(0);
    }

    public int getHighestScore() {
        return this.HighScores.stream()
                .mapToInt(HighScoreRecord::score)
                .max()
                .orElse(0);
    }

    public void addRecord(HighScoreRecord record) {

        if (this.HighScores.size() == MAX_SIZE && record.score() <= this.HighScores.get(MAX_SIZE-1).score()) {
            return;
        }

        this.HighScores.add(record);
        this.sortScores();

        if(this.HighScores.size() > MAX_SIZE) {
            this.HighScores.remove(MAX_SIZE);
        }
    }

    public void sortScores() {
        this.HighScores.sort(Comparator.comparingInt(HighScoreRecord::score).reversed());
    }
}
