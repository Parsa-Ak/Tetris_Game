package com.example.oosdtetrisgroup1;

import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.IOException;
import java.io.UncheckedIOException;

public class TetrisApplication extends Application {
    private static final double SPLASH_SECONDS = 3;
    private static final double CRAWL_WIDTH = 320;
    private static final double CRAWL_HEIGHT = 200;
    private static final double APP_HEIGHT = 800;
    private static final double APP_WIDTH = 600;

    private static final String[] GROUP_1_NAMES = {
            "Diego Rojas - Documentation Lead", "Kiran Kandoth - Systems Analyst", "Parsa Akbarikhalilabad - Team Lead", "Wayne Mather - Lead Programmer"
    };

    @Override
    public void start(Stage stage) {
       showSplashScreen(stage);
    }

    private void showSplashScreen(Stage stage) {
        Stage splash = new Stage(StageStyle.UNDECORATED);

        VBox namesBox = new VBox(14);
        namesBox.setAlignment(Pos.CENTER);
        namesBox.setPrefWidth(CRAWL_WIDTH);
        namesBox.setLayoutY(CRAWL_HEIGHT);
        Label title = new Label("Tetris - Group 1");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");
        title.setTextFill(randomColor());
        namesBox.getChildren().add(title);
        for (String name : GROUP_1_NAMES) {
            Label label = new Label(name);
            label.setStyle("-fx-font-size: 14; -fx-text-fill: white;");
            namesBox.getChildren().add(label);
        }

        Pane crawlArea = new Pane(namesBox);
        crawlArea.setPrefSize(CRAWL_WIDTH, CRAWL_HEIGHT);
        crawlArea.setClip(new Rectangle(CRAWL_WIDTH, CRAWL_HEIGHT));
        crawlArea.setStyle("-fx-background-color: black;");

        splash.setScene(new Scene(new StackPane(crawlArea), CRAWL_WIDTH, CRAWL_HEIGHT));
        splash.show();

        TranslateTransition crawl = new TranslateTransition(Duration.seconds(SPLASH_SECONDS), namesBox);
        crawl.setFromY(0);
        crawl.setToY(-(CRAWL_HEIGHT-20));
        crawl.play();

        PauseTransition delay = new PauseTransition(Duration.seconds(SPLASH_SECONDS));
        delay.setOnFinished(event -> {
            splash.close();
            showMainStage(stage);
        });
        delay.play();
    }

    private static Color randomColor() {
        return Color.color(Math.random(), Math.random(), Math.random());
    }

    private void showMainStage(Stage stage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(TetrisApplication.class.getResource("tetris-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), APP_WIDTH, APP_HEIGHT);
            stage.setTitle("Tetris - Group 1");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
