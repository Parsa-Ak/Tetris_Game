package com.example.oosdtetrisgroup1;

import com.example.oosdtetrisgroup1.exceptions.TetrisException;
import com.example.oosdtetrisgroup1.services.ConfigReadService;
import com.example.oosdtetrisgroup1.services.HighScoreReadService;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

import java.io.File;
import java.nio.file.Path;

import static com.example.oosdtetrisgroup1.Constants.*;

/**
 * This is the main application the launches
 * It first shows our splash screen then shows the main screen
 * after the splash has closed
 */
public class TetrisApplication extends Application {

    /// We set the title to a random colour on every start up
    ///
    /// @return A new random colour
    private static Color randomColor() {
        return Color.color(Math.random(), Math.random(), Math.random());
    }

    @Override
    // Allow the ability to hide the splash screen if required
    public void start(Stage stage) throws TetrisException {
        setApplicationContext();
        SceneManager.init(stage);
        if (getParameters().getUnnamed().contains("--no-splash")) {
            showMainStage(stage);
        } else {
            showSplashScreen(stage);
        }
    }

    private void setApplicationContext() {
        AppContext.setApplicationPath(new File(".").getAbsolutePath());
        AppContext.setConfig(new ConfigReadService().read(Path.of(AppContext.getApplicationPath(), Constants.CONFIG_FILE).toString()));
        AppContext.setHighScores(new HighScoreReadService().read(Path.of(AppContext.getApplicationPath(), Constants.HIGHSCORES_FILE).toString()));
    }

    /// Create a nice fancy splash screen with scrolling animation
    ///
    /// @param stage The stage in which to render our splash screen into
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

        Label footer = new Label(SPLASH_FOOTER);

        VBox splashRoot = new VBox(10, crawlArea, footer);
        splashRoot.setAlignment(Pos.CENTER);
        splashRoot.setPadding(new Insets(20));
        Scene splashScene = new Scene(splashRoot, CRAWL_WIDTH + 40, CRAWL_HEIGHT + 70);
        splashScene.getStylesheets().add(TetrisApplication.class.getResource("style.css").toExternalForm());
        splash.setScene(splashScene);
        splash.show();

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.6), splashRoot);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        TranslateTransition crawl = new TranslateTransition(Duration.seconds(SPLASH_SECONDS), namesBox);
        crawl.setFromY(0);
        crawl.setToY(-(CRAWL_HEIGHT - 20));
        crawl.play();

        PauseTransition delay = new PauseTransition(Duration.seconds(SPLASH_SECONDS));
        delay.setOnFinished(event -> {
            splash.close();
            try {
                showMainStage(stage);
            } catch (TetrisException e) {
                throw new RuntimeException(e);
            }
        });
        delay.play();
    }

    /// Show the main screen
    ///
    /// @param stage The stage which to make visible after the scene is rendered
    private void showMainStage(Stage stage) throws TetrisException {
        SceneManager.show("main.fxml", APP_TITLE);
        stage.show();
    }
}
