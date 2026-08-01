package com.example.oosdtetrisgroup1;

import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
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

import static com.example.oosdtetrisgroup1.Constants.*;

public class TetrisApplication extends Application {

    @Override
    public void start(Stage stage) {
        SceneManager.init(stage);
        if (getParameters().getUnnamed().contains("--no-splash")) {
            showMainStage(stage);
        } else {
            showSplashScreen(stage);
        }
    }

    private void showSplashScreen(Stage stage) {
        Stage splash = new Stage(StageStyle.UNDECORATED);

        VBox namesBox = new VBox(14);
        namesBox.setAlignment(Pos.CENTER);
        namesBox.setPrefWidth(CRAWL_WIDTH);
        namesBox.setLayoutY(CRAWL_HEIGHT);
        Label title = new Label(APP_TITLE);
        title.getStyleClass().add("crawl-title");
        title.setTextFill(randomColor());
        namesBox.getChildren().add(title);
        for (String name : GROUP_1_NAMES) {
            Label label = new Label(name);
            label.getStyleClass().add("crawl-name");
            namesBox.getChildren().add(label);
        }

        Pane crawlArea = new Pane(namesBox);
        crawlArea.setPrefSize(CRAWL_WIDTH, CRAWL_HEIGHT);
        crawlArea.setClip(new Rectangle(CRAWL_WIDTH, CRAWL_HEIGHT));
        crawlArea.getStyleClass().add("crawl-frame");

        StackPane splashRoot = new StackPane(crawlArea);
        splashRoot.setPadding(new Insets(20));
        Scene splashScene = new Scene(splashRoot, CRAWL_WIDTH + 40, CRAWL_HEIGHT + 40);
        splashScene.getStylesheets().add(TetrisApplication.class.getResource("style.css").toExternalForm());
        splash.setScene(splashScene);
        splash.show();

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.6), splashRoot);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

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
        SceneManager.show("main.fxml", APP_TITLE);
        stage.show();
    }
}
