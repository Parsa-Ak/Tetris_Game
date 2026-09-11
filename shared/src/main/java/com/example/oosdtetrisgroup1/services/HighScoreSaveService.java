package com.example.oosdtetrisgroup1.services;

import com.example.oosdtetrisgroup1.interfaces.JsonWriter;
import com.example.oosdtetrisgroup1.model.HighScores;

public final class HighScoreSaveService extends BaseJsonService implements JsonWriter<HighScores> {

    @Override
    public void write(HighScores scores, String fn) {
        var json = gson.toJson(scores);
        writeJson(fn, json);
    }
}
