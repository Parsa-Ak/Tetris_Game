package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.TetrisApplication;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * A helper to allow us to easily switch scenes in our application
 * <p>
 * Remember a stage is a window, and a scene is the content within that window
 */
public final class SceneManager {

    private static Stage stage;

    private SceneManager() {
    }

    /// Setup the manager with the stage for which the screens will be loaded into
    ///
    /// @param stage The stage for which scenes will be loaded
    public static void init(Stage stage) {
        SceneManager.stage = stage;
    }

    /// Show the given scene inside the stage and change the title of the stage
    ///
    /// @param fxmlPath The FXML to load to setup the scene and it's associated controller (MVC pattern)
    /// @param title    The new title of the stage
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