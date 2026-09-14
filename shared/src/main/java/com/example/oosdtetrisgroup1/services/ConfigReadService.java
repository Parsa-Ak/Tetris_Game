package com.example.oosdtetrisgroup1.services;

import com.example.oosdtetrisgroup1.interfaces.JsonReader;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.google.gson.JsonParseException;

import java.util.logging.Level;

public final class ConfigReadService extends BaseJsonService implements JsonReader<TetrisConfiguration> {
    @Override
    public TetrisConfiguration read(String fn) {
        var json = readJson(fn);
        if(!json.isEmpty()) {
            try {
                return gson.fromJson(json, TetrisConfiguration.class);
            }catch(JsonParseException ex) {
                LOGGER.log(Level.WARNING, "Failed to parse configuration file: " + fn, ex);
            }
        }
        return TetrisConfiguration.DEFAULT;
    }
}
