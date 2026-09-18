package com.example.oosdtetrisgroup1.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public abstract class BaseJsonService {
    protected static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    protected static String readJson(String fileName) {
        if (Files.exists(Paths.get(fileName))) {
            try {
                return Files.readString(Path.of(fileName));
            } catch (IOException ex) {
                // TODO: Logging
            }
        }
        return "";
    }

    protected static void writeJson(String fileName, String json) {
        try(var writer = Files.newBufferedWriter(Path.of(fileName))) {
            writer.write(json);
        }
        catch(IOException ex) {
            // TODO: Logging
        }
    }
}
