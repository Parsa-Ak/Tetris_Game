package com.example.oosdtetrisgroup1.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class HighScores {
    private static final int MAX_SIZE = 10;

    @SerializedName("HighScores")
    private final ArrayList<HighScoreRecord> records = new ArrayList<>();

    /// The current high score records, ordered highest first
    /// @return a read-only view of the records; use [#addRecord] to change them
    public List<HighScoreRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    public int getLowestScore() {
        return this.records.stream()
                .mapToInt(HighScoreRecord::score)
                .min()
                .orElse(0);
    }

    public int getHighestScore() {
        return this.records.stream()
                .mapToInt(HighScoreRecord::score)
                .max()
                .orElse(0);
    }

    public void addRecord(HighScoreRecord record) {

        if (this.records.size() == MAX_SIZE && record.score() <= this.records.get(MAX_SIZE-1).score()) {
            return;
        }

        this.records.add(record);
        this.sortScores();

        if(this.records.size() > MAX_SIZE) {
            this.records.remove(MAX_SIZE);
        }
    }

    public void sortScores() {
        this.records.sort(Comparator.comparingInt(HighScoreRecord::score).reversed());
    }
}
