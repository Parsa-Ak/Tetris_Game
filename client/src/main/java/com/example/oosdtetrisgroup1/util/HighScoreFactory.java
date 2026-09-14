package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.model.HighScoreRecord;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * A simple little factory to generate random high scores
 */
public final class HighScoreFactory {

    private static final List<String> NAMES = List.of(
            "ACE",
            "STAR_FIELD",
            "0x30",
            "Tetriz",
            "L33t",
            "FOXCON_245",
            "Rachel",
            "L Wen",
            "Apollo Coms",
            "3leet3",
            "Tetronimo Effect"
    );
    private static final List<HighScoreRecord> generatedList = new ArrayList<>();

    private HighScoreFactory() {
    }

    /// Return a list of randomly generate high scores.
    /// NOTE: The generated list is only calculated once for the application lifecyle
    ///
    /// @param count How many high scores need to be created
    /// @return A list of high score records in descending order
    public static List<HighScoreRecord> generate(int count) {
        if (generatedList.isEmpty()) {
            List<String> highScores = new ArrayList<>();
            highScores.addAll(NAMES);
            highScores.addAll(List.of(Constants.GROUP_1_NAMES));

            ThreadLocalRandom random = ThreadLocalRandom.current();
            for (int i = 0; i < count; i++) {
                String name = highScores.get(random.nextInt(highScores.size()));
                int score = random.nextInt(500, 25_000);
                generatedList.add(new HighScoreRecord(name, score));
            }
            generatedList.sort(Comparator.comparingInt(HighScoreRecord::score).reversed());
        }
        return generatedList;
    }
}
