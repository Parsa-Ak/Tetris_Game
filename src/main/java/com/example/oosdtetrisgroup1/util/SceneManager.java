package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.TetrisApplication;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

public final class SceneManager {

    private static Stage stage;

    private SceneManager() {
    }

    public static void init(Stage stage) {
        SceneManager.stage = stage;
    }

    public static void show(String fxmlPath, String title) {
        try {
            Parent root = FXMLLoader.load(TetrisApplication.class.getResource(fxmlPath));
            Scene scene = stage.getScene();
            if (scene == null) {
                scene = new Scene(root);
                scene.getStylesheets().add(TetrisApplication.class.getResource("style.css").toExternalForm());
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            stage.setTitle(title);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}