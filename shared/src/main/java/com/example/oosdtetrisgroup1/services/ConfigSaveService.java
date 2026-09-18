package com.example.oosdtetrisgroup1.services;

import com.example.oosdtetrisgroup1.interfaces.JsonWriter;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;

public final class ConfigSaveService extends BaseJsonService implements JsonWriter<TetrisConfiguration> {

    @Override
    public void write(TetrisConfiguration cfg, String fn) {
        var json = gson.toJson(cfg);
        writeJson(fn, json);
    }
}
