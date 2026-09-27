package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.ai.AiPlayer;
import com.example.oosdtetrisgroup1.commands.*;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.engine.PieceQueue;
import com.example.oosdtetrisgroup1.enums.PlayerMode;
import com.example.oosdtetrisgroup1.enums.SoundEvent;
import com.example.oosdtetrisgroup1.exceptions.TetrisException;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.model.HighScoreRecord;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.example.oosdtetrisgroup1.services.HighScoreSaveService;
import com.example.oosdtetrisgroup1.services.HighScoreService;
import com.example.oosdtetrisgroup1.ui.GameCanvas;
import com.example.oosdtetrisgroup1.util.AppContext;
import com.example.oosdtetrisgroup1.util.AudioEngine;
import com.example.oosdtetrisgroup1.util.PieceColors;
import com.example.oosdtetrisgroup1.util.SceneManager;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

/// Controller for the tetris view. Drives both single-player and two-player games:
/// each player has their own board and progresses at their own pace, but in
/// two-player mode both draw pieces from the same shared [PieceQueue], via their own
/// lane, so both players see the exact same piece sequence regardless of how fast
/// either one is playing. Which mode is active is decided once, in [#initialize()],
/// from [TetrisConfiguration#extendedMode()].
public class TetrisController {

    private static final int PREVIEW_TILE_SIZE = 18;

    private TetrisConfiguration configuration = AppContext.getConfig();
    private final PieceQueue sharedQueue = new PieceQueue();
    private boolean twoPlayer;

    private PlayerSlot playerOne;
    private PlayerSlot playerTwo;
    private Map<KeyCode, Command> commands;
    private AnimationTimer timer;

    @FXML
    public StackPane root;

    @FXML
    public Button cancelButton;

    @FXML
    public Label titleLabel;

    @FXML
    public Label pauseLabel;

    @FXML
    public Label pauseHintLabel;

    @FXML
    private GameCanvas canvasOne;

    @FXML
    private GameCanvas canvasTwo;

    @FXML
    private Label scoreLabelOne;

    @FXML
    private Label scoreLabelTwo;

    @FXML
    private Label statusLabelOne;

    @FXML
    private Label statusLabelTwo;

    @FXML
    private Label typeLabelOne;

    @FXML
    private Label typeLabelTwo;

    @FXML
    private Label levelLabelOne;

    @FXML
    private Label levelLabelTwo;

    @FXML
    private Label startLevelLabelOne;

    @FXML
    private Label startLevelLabelTwo;

    @FXML
    private Label linesLabelOne;

    @FXML
    private Label linesLabelTwo;

    @FXML
    private Canvas nextPieceCanvasOne;

    @FXML
    private Canvas nextPieceCanvasTwo;

    @FXML
    public Label lblMusic;

    @FXML
    public Label lblSound;

    @FXML
    private Label lblPlayerControls;

    @FXML
    private HBox playerTwoPanel;

    @FXML boolean showGhostPiece;

    /// Pairs a [PlayerRuntime] (tick/AI logic) with this player's UI elements, so
    /// both single- and two-player mode can share the same render logic instead of
    /// duplicating it per player.
    private static final class PlayerSlot {
        final PlayerRuntime runtime;
        final Game game;
        final PlayerMode mode;
        final GameCanvas canvas;
        final Label scoreLabel;
        final Label statusLabel;
        final Label typeLabel;
        final Label levelLabel;
        final Label startLevelLabel;
        final Label linesLabel;
        final Canvas nextCanvas;
        final String scoreName;

        PlayerSlot(Game game, PlayerMode mode, GameCanvas canvas, Label scoreLabel, Label statusLabel,
                   Label typeLabel, Label levelLabel, Label startLevelLabel, Label linesLabel, Canvas nextCanvas, String scoreName,
                   TetrisConfiguration configuration, AiPlayer.Weights aiWeights) {
            this.runtime = new PlayerRuntime(game, mode, configuration, aiWeights, "TetrisController");
            this.game = game;
            this.mode = mode;
            this.canvas = canvas;
            this.scoreLabel = scoreLabel;
            this.statusLabel = statusLabel;
            this.typeLabel = typeLabel;
            this.levelLabel = levelLabel;
            this.startLevelLabel = startLevelLabel;
            this.linesLabel = linesLabel;
            this.nextCanvas = nextCanvas;
            this.scoreName = scoreName;
        }

        void close() {
            runtime.close();
        }
    }

    @FXML
    public void initialize() {
        twoPlayer = configuration.extendedMode();

        // Both lanes must exist before either Game spawns a piece - a lane only
        // receives pieces generated after it's registered, so creating player two's
        // lane after player one's Game has already spawned would permanently skip
        // whatever player one was just given.
        PieceQueue.Lane laneOne = sharedQueue.newLane();
        PieceQueue.Lane laneTwo = twoPlayer ? sharedQueue.newLane() : null;

        playerOne = new PlayerSlot(new Game(configuration.fieldWidth(), configuration.fieldHeight(), configuration.gameLevel(), laneOne),
                configuration.playerOneMode(), canvasOne, scoreLabelOne, statusLabelOne, typeLabelOne, levelLabelOne, startLevelLabelOne, linesLabelOne,
                nextPieceCanvasOne, "Player 1", configuration, AiPlayer.Weights.DEFAULT);

        playerTwoPanel.setVisible(twoPlayer);
        playerTwoPanel.setManaged(twoPlayer);
        if (twoPlayer) {
            // Give the AI a different scoring personality than player one's so an
            // AI-vs-AI match doesn't just mirror the same moves on both boards, even
            // with identical pieces.
            playerTwo = new PlayerSlot(new Game(configuration.fieldWidth(), configuration.fieldHeight(), configuration.gameLevel(), laneTwo),
                    configuration.playerTwoMode(), canvasTwo, scoreLabelTwo, statusLabelTwo, typeLabelTwo, levelLabelTwo,startLevelLabelTwo, linesLabelTwo,
                    nextPieceCanvasTwo, "Player 2", configuration, AiPlayer.Weights.AGGRESSIVE);
        }

        // requestFocus() is a no-op until root is attached to a Scene, which happens
        // after initialize() returns (SceneManager.show() sets the scene next) - defer it.
        Platform.runLater(root::requestFocus);
        titleLabel.setText(twoPlayer ? "TETRIS - TWO PLAYER" : "TETRIS");
        paintMusicLabel(configuration.enableMusic());
        paintSoundLabel(configuration.enableSoundEffects());
        renderSlot(playerOne);
        if (twoPlayer) renderSlot(playerTwo);

        lblPlayerControls.setText(controlsHint());
        commands = buildCommands();

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                tickSlot(playerOne, now);
                if (twoPlayer) tickSlot(playerTwo, now);
            }
        };
        timer.start();
        AudioEngine.startMusic();
    }

    private String controlsHint() {
        if (!twoPlayer) {
            return configuration.playerOneMode() == PlayerMode.HUMAN
                    ? "Arrow Keys, Space hard drop | P pause, M music, S sound"
                    : "P pause, M music, S sound";
        }
        if (configuration.playerOneMode() == PlayerMode.AI && configuration.playerTwoMode() == PlayerMode.AI) {
            return "P pause, M music, S sound";
        }
        if (configuration.haveAiPlayer()) {
            return "Player 1: Arrow Keys, Space hard drop | P pause, M music, S sound";
        }
        return "Player 1: Arrow Keys, Space hard drop | Player 2: I/J/K/L | P pause, M music, S sound";
    }

    /// Maps each bound key to the [Command] it triggers, so [#handleKeyPressed] doesn't
    /// need to know how any individual action works. A slot only gets its movement keys
    /// bound when it's human-controlled - an AI-driven slot is steered by [PlayerRuntime]
    /// instead (and hard-drops itself once it's decided a move - see [PlayerRuntime#tick]),
    /// and shouldn't also react to stray keyboard input aimed at it.
    private Map<KeyCode, Command> buildCommands() {
        Map<KeyCode, Command> map = new EnumMap<>(KeyCode.class);
        if (playerOne.mode == PlayerMode.HUMAN) {
            map.put(KeyCode.LEFT, new MoveLeftCommand(playerOne.game));
            map.put(KeyCode.RIGHT, new MoveRightCommand(playerOne.game));
            map.put(KeyCode.UP, new RotateCommand(playerOne.game));
            map.put(KeyCode.DOWN, new SoftDropCommand(playerOne.runtime));
            map.put(KeyCode.SPACE, () -> hardDrop(playerOne));
        }
        if (twoPlayer && playerTwo.mode == PlayerMode.HUMAN) {
            map.put(KeyCode.J, new MoveLeftCommand(playerTwo.game));
            map.put(KeyCode.L, new MoveRightCommand(playerTwo.game));
            map.put(KeyCode.I, new RotateCommand(playerTwo.game));
            map.put(KeyCode.K, new SoftDropCommand(playerTwo.runtime));
        }
        return map;
    }

    private void tickSlot(PlayerSlot slot, long now) {
        var result = slot.runtime.tick(now);
        if (result == null) return;

        if (result.gameOver() && HighScoreService.isHighScore(slot.game.getScore(), AppContext.getHighScores())) {
            recordHighScore(slot);
        }

        renderSlot(slot);
    }

    /// Send a human player's piece straight to its landing row - bound to Space.
    private void hardDrop(PlayerSlot slot) {
        var result = slot.game.hardDrop();
        if (result.locked()) {
            AudioEngine.playSound(SoundEvent.forLinesCleared(result.linesCleared()));
        }
        if (result.gameOver()) {
            AudioEngine.playSound(SoundEvent.GAME_OVER);
            if (HighScoreService.isHighScore(slot.game.getScore(), AppContext.getHighScores())) {
                recordHighScore(slot);
            }
        }
    }

    private void recordHighScore(PlayerSlot slot) {
        var config = AppContext.getConfig().getName();
        var mode = switch(slot.mode) {
            case AI -> "AI";
            case HUMAN -> "Human";
            case EXTERNAL -> "External Player";
        };
        var player = config + " " + mode + (twoPlayer ? " Double" : " Single");

        if (twoPlayer) {
            AppContext.getHighScores().addRecord(new HighScoreRecord(slot.scoreName, slot.game.getScore(), player));
            saveHighScores();
        } else {
            // showNameEntry() opens a nested event loop (showAndWait), which JavaFX
            // forbids while an animation pulse is in progress - defer until the pulse ends.
            Platform.runLater(() -> {
                var name = configuration.haveAiPlayer() ? "AI" : SceneManager.showNameEntry(cancelButton);
                AppContext.getHighScores().addRecord(new HighScoreRecord(name, slot.game.getScore(), player));
                saveHighScores();
            });
        }
    }

    private void saveHighScores() {
        if (!new HighScoreSaveService().write(AppContext.getHighScores(), Path.of(AppContext.getApplicationPath(), Constants.HIGHSCORES_FILE).toString())) {
            SceneManager.showError("Could not save the high scores file.");
        }
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        Command command = commands.get(event.getCode());
        boolean handled = true;
        if (command != null) {
            command.execute();
        } else switch (event.getCode()) {
            case P -> togglePause();
            case S -> toggleSound();
            case M -> toggleMusic();
            default -> handled = false;
        }
        if (handled) {
            event.consume();
            renderSlot(playerOne);
            if (twoPlayer) renderSlot(playerTwo);
        }
    }

    private void togglePause() {
        boolean anyPaused = playerOne.game.isPaused() || (twoPlayer && playerTwo.game.isPaused());
        if (anyPaused) {
            pauseLabel.setText("");
            pauseHintLabel.setText("");
            playerOne.game.resume();
            if (twoPlayer) playerTwo.game.resume();
        } else {
            pauseLabel.setText("PAUSED");
            pauseHintLabel.setText("Press P to continue");
            playerOne.game.pause();
            if (twoPlayer) playerTwo.game.pause();
        }
    }

    private boolean allGamesOver() {
        return playerOne.game.isGameOver() && (!twoPlayer || playerTwo.game.isGameOver());
    }

    private void toggleSound() {
        if (allGamesOver()) return;
        boolean newValue = !configuration.enableSoundEffects();
        paintSoundLabel(newValue);
        AppContext.setConfig(configuration.withSoundEffects(newValue));
        configuration = AppContext.getConfig();
    }

    private void toggleMusic() {
        if (allGamesOver()) return;
        boolean newValue = !configuration.enableMusic();
        paintMusicLabel(newValue);
        AppContext.setConfig(configuration.withMusic(newValue));
        configuration = AppContext.getConfig();
        if (newValue) {
            AudioEngine.startMusic();
        } else {
            AudioEngine.stopMusic();
        }
    }

    @FXML
    private void handleKeyReleased(KeyEvent event) {
        switch (event.getCode()) {
            case DOWN -> playerOne.runtime.setSoftDropping(false);
            case K -> { if (twoPlayer) playerTwo.runtime.setSoftDropping(false); }
            default -> {
                return;
            }
        }
        event.consume();
    }

    private void renderSlot(PlayerSlot slot) {
        slot.canvas.render(slot.game);
        slot.scoreLabel.setText(String.valueOf(slot.game.getScore()));
        slot.statusLabel.setText(slot.game.isGameOver() ? "GAME OVER" : "");
        slot.typeLabel.setText(displayName(slot.mode));
        slot.levelLabel.setText("Level: " + slot.game.getCurrentLevel());
        slot.startLevelLabel.setText("Start: " + slot.game.getStartingLevel());
        slot.linesLabel.setText("Lines: " + slot.game.getLinesCleared());
        renderNextPiece(slot.nextCanvas, slot.game.getNextPiece());
    }

    private static String displayName(PlayerMode mode) {
        return switch (mode) {
            case HUMAN -> "Human";
            case AI -> "AI";
            case EXTERNAL -> "Remote AI";
        };
    }

    /// Draw a player's own upcoming piece in their "next" preview
    private void renderNextPiece(Canvas nextPieceCanvas, TetronimoShape piece) {
        GraphicsContext gc = nextPieceCanvas.getGraphicsContext2D();
        double width = nextPieceCanvas.getWidth();
        double height = nextPieceCanvas.getHeight();
        gc.setFill(Color.rgb(27, 27, 47));
        gc.fillRect(0, 0, width, height);

        int[][] blocks = piece.getBlocks();
        double offsetX = (width - blocks[0].length * PREVIEW_TILE_SIZE) / 2;
        double offsetY = (height - blocks.length * PREVIEW_TILE_SIZE) / 2;
        Color color = PieceColors.toFxColor(piece.getColor());

        for (int row = 0; row < blocks.length; row++) {
            for (int column = 0; column < blocks[row].length; column++) {
                if (blocks[row][column] == 0) continue;
                double x = offsetX + column * PREVIEW_TILE_SIZE;
                double y = offsetY + row * PREVIEW_TILE_SIZE;
                gc.setFill(color);
                gc.fillRoundRect(x + 1, y + 1, PREVIEW_TILE_SIZE - 2, PREVIEW_TILE_SIZE - 2, 6, 6);
                gc.setStroke(color.darker());
                gc.strokeRoundRect(x + 1, y + 1, PREVIEW_TILE_SIZE - 2, PREVIEW_TILE_SIZE - 2, 6, 6);
            }
        }
    }

    @FXML
    private void onBack(ActionEvent actionEvent) throws TetrisException {
        playerOne.game.pause();
        if (twoPlayer) playerTwo.game.pause();
        AudioEngine.pause();
        if (SceneManager.showQuitConfirmation(cancelButton)) {
            timer.stop();
            AudioEngine.stopMusic();
            playerOne.close();
            if (twoPlayer) playerTwo.close();
            SceneManager.show("main.fxml", Constants.APP_TITLE);
        } else {
            AudioEngine.resume();
            playerOne.game.resume();
            if (twoPlayer) playerTwo.game.resume();
            root.requestFocus();
        }
    }

    private void paintMusicLabel(boolean value) {
        lblMusic.setText("Music: " + (value ? "ON" : "OFF"));
    }

    private void paintSoundLabel(boolean value) {
        lblSound.setText("Sound: " + (value ? "ON" : "OFF"));
    }
}
