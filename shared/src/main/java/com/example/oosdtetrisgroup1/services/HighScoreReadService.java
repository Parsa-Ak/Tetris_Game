package com.example.oosdtetrisgroup1.services;

import com.example.oosdtetrisgroup1.interfaces.JsonReader;
import com.example.oosdtetrisgroup1.model.HighScores;
import com.google.gson.JsonParseException;

import java.util.logging.Level;

public final class HighScoreReadService extends BaseJsonService implements JsonReader<HighScores> {
    @Override
    public HighScores read(String fn) {
        var json = readJson(fn);
        if(!json.isEmpty()) {
            try {
                var highScores = gson.fromJson(json, HighScores.class);
                highScores.sortScores();
                return highScores;
            }catch(JsonParseException ex) {
                LOGGER.log(Level.WARNING, "Failed to parse high scores file: " + fn, ex);
            }
        }
        return new HighScores();
    }
}
