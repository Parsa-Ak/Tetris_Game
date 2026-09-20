package com.example.oosdtetrisgroup1.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class BaseJsonService {
    protected static final Logger LOGGER = Logger.getLogger(BaseJsonService.class.getName());
    protected static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    protected static String readJson(String fileName) {
        if (Files.exists(Paths.get(fileName))) {
            try {
                return Files.readString(Path.of(fileName));
            } catch (IOException ex) {
                LOGGER.log(Level.WARNING, "Failed to read JSON file: " + fileName, ex);
            }
        }
        return "";
    }

    /// @return true if the file was written successfully, false otherwise
    protected static boolean writeJson(String fileName, String json) {
        try(var writer = Files.newBufferedWriter(Path.of(fileName))) {
            writer.write(json);
            return true;
        }
        catch(IOException ex) {
            LOGGER.log(Level.WARNING, "Failed to write JSON file: " + fileName, ex);
            return false;
        }
    }
}
