package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.TetrisApplication;
import com.example.oosdtetrisgroup1.controller.NameEntryController;
import com.example.oosdtetrisgroup1.controller.QuitGameController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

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
            root.applyCss();
            root.layout();
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// Show the quit-confirmation popup anchored under the given node, and wait for the user's answer
    ///
    /// @param anchor The node (e.g. a button) to anchor the popup dialog under
    /// @return true if the user confirmed they want to quit, false otherwise
    public static boolean showQuitConfirmation(Node anchor) {
        try {
            FXMLLoader loader = new FXMLLoader(TetrisApplication.class.getResource("quitgame.fxml"));
            Parent root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Confirmation");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner((Stage) anchor.getScene().getWindow());
            dialogStage.initStyle(StageStyle.TRANSPARENT);
            Scene scene = new Scene(root);
            scene.setFill(null);
            scene.getStylesheets().add(TetrisApplication.class.getResource("style.css").toExternalForm());
            dialogStage.setScene(scene);

            // Centre the popup under the anchor node
            root.applyCss();
            root.layout();
            double dialogWidth = root.prefWidth(-1);
            double dialogHeight = root.prefHeight(-1);

            var anchorBounds = anchor.localToScreen(anchor.getBoundsInLocal());
            dialogStage.setX(anchorBounds.getMinX() + anchorBounds.getWidth() / 2 - dialogWidth / 2);
            dialogStage.setY(anchorBounds.getMinY() - dialogHeight - 10);

            dialogStage.showAndWait();

            QuitGameController controller = loader.getController();
            return controller.isConfirmed();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// Show a popup asking the user to enter their name for a new high score, anchored
    /// under the given node, and wait for the user's answer
    ///
    /// @param anchor The node (e.g. a button) to anchor the popup dialog under
    /// @return The entered name, or "Player" if left blank
    public static String showNameEntry(Node anchor) {
        try {
            FXMLLoader loader = new FXMLLoader(TetrisApplication.class.getResource("nameentry.fxml"));
            Parent root = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("New High Score");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner((Stage) anchor.getScene().getWindow());
            dialogStage.initStyle(StageStyle.TRANSPARENT);
            Scene scene = new Scene(root);
            scene.setFill(null);
            scene.getStylesheets().add(TetrisApplication.class.getResource("style.css").toExternalForm());
            dialogStage.setScene(scene);

            // Centre the popup under the anchor node
            root.applyCss();
            root.layout();
            double dialogWidth = root.prefWidth(-1);
            double dialogHeight = root.prefHeight(-1);

            var anchorBounds = anchor.localToScreen(anchor.getBoundsInLocal());
            dialogStage.setX(anchorBounds.getMinX() + anchorBounds.getWidth() / 2 - dialogWidth / 2);
            dialogStage.setY(anchorBounds.getMinY() - dialogHeight - 10);

            dialogStage.showAndWait();

            NameEntryController controller = loader.getController();
            var name = controller.getName();
            return (name == null || name.isBlank()) ? "Player" : name.trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /// Show an error popup to the user
    ///
    /// @param message The error message to display
    public static void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}