package com.example.oosdtetrisgroup1.services;

import com.example.oosdtetrisgroup1.interfaces.JsonReader;
import com.example.oosdtetrisgroup1.model.HighScores;
import com.google.gson.JsonParseException;

public final class HighScoreReadService extends BaseJsonService implements JsonReader<HighScores> {
    @Override
    public HighScores Read(String fn) {
        var json = readJson(fn);
        if(!json.isEmpty()) {
            try {
                var highScores = gson.fromJson(json, HighScores.class);
                highScores.sortScores();
                return highScores;
            }catch(JsonParseException ex) {
                // TODO: Logging
            }
        }
        return new HighScores();
    }
}
