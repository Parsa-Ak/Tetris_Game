package com.example.oosdtetrisgroup1.controller;

import com.example.oosdtetrisgroup1.Constants;
import com.example.oosdtetrisgroup1.ai.AiPlayer;
import com.example.oosdtetrisgroup1.ai.Move;
import com.example.oosdtetrisgroup1.engine.Game;
import com.example.oosdtetrisgroup1.engine.PieceQueue;
import com.example.oosdtetrisgroup1.enums.PlayerMode;
import com.example.oosdtetrisgroup1.enums.SoundEvent;
import com.example.oosdtetrisgroup1.interfaces.TetronimoShape;
import com.example.oosdtetrisgroup1.model.HighScoreRecord;
import com.example.oosdtetrisgroup1.model.TetrisConfiguration;
import com.example.oosdtetrisgroup1.net.AiClient;
import com.example.oosdtetrisgroup1.services.HighScoreSaveService;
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
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.io.IOException;
import java.nio.file.Path;

/// Controller for the two-player tetris view. Each player has their own board and
/// progresses at their own pace, but both draw pieces from the same shared
/// [PieceQueue], via their own lane, so both players see the exact same piece
/// sequence regardless of how fast either one is playing.
public class TwoPlayerTetrisController {

    private static final long NORMAL_TICK_NANOS = 500_000_000L;
    private static final long AI_TICK_NANOS = 50_000_000L;
    private static final long SOFT_DROP_TICK_NANOS = 50_000_000L;
    private static final int PREVIEW_TILE_SIZE = 18;

    private TetrisConfiguration configuration = AppContext.getConfig();
    private final PieceQueue sharedQueue = new PieceQueue();

    private PlayerSlot playerOne;
    private PlayerSlot playerTwo;
    private AnimationTimer timer;

    @FXML
    public StackPane root;

    @FXML
    public Button cancelButton;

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

    /// Per-player mutable tick/AI state, kept together so both sides can share the
    /// same tick/render logic instead of duplicating it per player.
    private static final class PlayerSlot {
        final Game game;
        final PlayerMode mode;
        final GameCanvas canvas;
        final Label scoreLabel;
        final Label statusLabel;
        final Label typeLabel;
        final Label levelLabel;
        final Label linesLabel;
        final Canvas nextCanvas;
        final String scoreName;
        AiPlayer localAi;
        AiClient remoteAi;
        TetronimoShape alignedPiece;
        boolean softDropping;
        long lastTick;

        PlayerSlot(Game game, PlayerMode mode, GameCanvas canvas, Label scoreLabel, Label statusLabel,
                   Label typeLabel, Label levelLabel, Label linesLabel, Canvas nextCanvas, String scoreName,
                   TetrisConfiguration configuration, AiPlayer.Weights aiWeights) {
            this.game = game;
            this.mode = mode;
            this.canvas = canvas;
            this.scoreLabel = scoreLabel;
            this.statusLabel = statusLabel;
            this.typeLabel = typeLabel;
            this.levelLabel = levelLabel;
            this.linesLabel = linesLabel;
            this.nextCanvas = nextCanvas;
            this.scoreName = scoreName;
            this.alignedPiece = game.getCurrentPiece();

            if (mode == PlayerMode.AI) {
                localAi = new AiPlayer(game, aiWeights);
            } else if (mode == PlayerMode.EXTERNAL) {
                try {
                    remoteAi = new AiClient(configuration.aiServerHost(), configuration.aiServerPort());
                } catch (IOException e) {
                    System.out.println("[TwoPlayerTetrisController] could not connect to AI server: " + e.getMessage());
                }
            }
        }

        long tickInterval() {
            if (mode != PlayerMode.HUMAN) return AI_TICK_NANOS;
            return softDropping ? SOFT_DROP_TICK_NANOS : NORMAL_TICK_NANOS;
        }

        void close() {
            if (remoteAi != null) {
                try {
                    remoteAi.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    /// Ask whichever AI is configured (remote server, then local in-process) for the
    /// best move for this slot. Returns null if neither is available or the call fails.
    private Move getBestMove(PlayerSlot slot) {
        if (slot.remoteAi != null) {
            try {
                return slot.remoteAi.getBestMove(slot.game.getBoard(), slot.game.getCurrentPiece());
            } catch (IOException e) {
                System.out.println("[TwoPlayerTetrisController] AI server call failed: " + e.getMessage());
                return null;
            }
        }
        if (slot.localAi != null) {
            return slot.localAi.getBestMove();
        }
        return null;
    }

    @FXML
    public void initialize() {
        // Both lanes must exist before either Game spawns a piece - a lane only
        // receives pieces generated after it's registered, so creating player two's
        // lane after player one's Game has already spawned would permanently skip
        // whatever player one was just given.
        PieceQueue.Lane laneOne = sharedQueue.newLane();
        PieceQueue.Lane laneTwo = sharedQueue.newLane();
        // Give each AI a different scoring personality so an AI-vs-AI match doesn't
        // just mirror the same moves on both boards, even with identical pieces.
        playerOne = new PlayerSlot(new Game(configuration.fieldWidth(), configuration.fieldHeight(), configuration.gameLevel(), laneOne),
                configuration.playerOneMode(), canvasOne, scoreLabelOne, statusLabelOne, typeLabelOne, levelLabelOne, linesLabelOne,
                nextPieceCanvasOne, "Player 1", configuration, AiPlayer.Weights.DEFAULT);
        playerTwo = new PlayerSlot(new Game(configuration.fieldWidth(), configuration.fieldHeight(), configuration.gameLevel(), laneTwo),
                configuration.playerTwoMode(), canvasTwo, scoreLabelTwo, statusLabelTwo, typeLabelTwo, levelLabelTwo, linesLabelTwo,
                nextPieceCanvasTwo, "Player 2", configuration, AiPlayer.Weights.AGGRESSIVE);

        // requestFocus() is a no-op until root is attached to a Scene, which happens
        // after initialize() returns (SceneManager.show() sets the scene next) - defer it.
        Platform.runLater(root::requestFocus);
        paintMusicLabel(configuration.enableMusic());
        paintSoundLabel(configuration.enableSoundEffects());
        renderSlot(playerOne);
        renderSlot(playerTwo);


        if(configuration.playerOneMode() ==  PlayerMode.AI && configuration.playerTwoMode() ==  PlayerMode.AI) {
            lblPlayerControls.setText("P pause, M music, S sound");
        }
        else {
            if(configuration.haveAiPlayer()) {
                lblPlayerControls.setText("Player 1: Arrow Keys | P pause, M music, S sound");
            }
            // otherwise, leave the default label as set in the fxml file
        }


        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                tickSlot(playerOne, now);
                tickSlot(playerTwo, now);
            }
        };
        timer.start();
        AudioEngine.startMusic();
    }

    private void tickSlot(PlayerSlot slot, long now) {
        if (now - slot.lastTick < slot.tickInterval()) return;

        if (slot.mode != PlayerMode.HUMAN && slot.game.getCurrentPiece() != slot.alignedPiece) {
            var move = getBestMove(slot);
            if (move != null) {
                for (int i = 0; i < move.rotations(); i++) slot.game.rotate();
                while (slot.game.getPieceX() < move.targetx() && slot.game.moveRight()) { }
                while (slot.game.getPieceX() > move.targetx() && slot.game.moveLeft()) { }
            }
            slot.alignedPiece = slot.game.getCurrentPiece();
        }

        var result = slot.game.tick();

        if (slot.mode == PlayerMode.HUMAN && result.moved()) {
            AudioEngine.playSound(SoundEvent.MOVE);
        } else if (result.locked()) {
            AudioEngine.playSound(SoundEvent.forLinesCleared(result.linesCleared()));
        }

        if (result.gameOver()) {
            AudioEngine.playSound(SoundEvent.GAME_OVER);
            if (slot.game.getScore() > AppContext.getHighScores().getHighestScore()) {
                AppContext.getHighScores().addRecord(new HighScoreRecord(slot.scoreName, slot.game.getScore()));
                if (!new HighScoreSaveService().write(AppContext.getHighScores(), Path.of(AppContext.ApplicationPath, Constants.HIGHSCORES_FILE).toString())) {
                    SceneManager.showError("Could not save the high scores file.");
                }
            }
        }

        renderSlot(slot);
        slot.lastTick = now;
    }

    @FXML
    private void handleKeyPressed(KeyEvent event) {
        boolean handled = true;
        switch (event.getCode()) {
            // Player 1 controls
            case LEFT -> movePlayer(playerOne, () -> playerOne.game.moveLeft());
            case RIGHT -> movePlayer(playerOne, () -> playerOne.game.moveRight());
            case DOWN -> playerOne.softDropping = true;
            case UP -> rotatePlayer(playerOne);

            // Player 2 controls
            case J -> movePlayer(playerTwo, () -> playerTwo.game.moveLeft());
            case L -> movePlayer(playerTwo, () -> playerTwo.game.moveRight());
            case K -> playerTwo.softDropping = true;
            case I -> rotatePlayer(playerTwo);

            case P -> togglePause();
            case S -> toggleSound();
            case M -> toggleMusic();
            default -> handled = false;
        }
        if (handled) {
            event.consume();
            renderSlot(playerOne);
            renderSlot(playerTwo);
        }
    }

    private void movePlayer(PlayerSlot slot, java.util.function.BooleanSupplier move) {
        if (slot.mode == PlayerMode.HUMAN && move.getAsBoolean()) {
            AudioEngine.playSound(SoundEvent.MOVE);
        }
    }

    private void rotatePlayer(PlayerSlot slot) {
        if (slot.mode == PlayerMode.HUMAN && slot.game.rotate()) {
            AudioEngine.playSound(SoundEvent.ROTATE);
        }
    }

    private void togglePause() {
        boolean anyPaused = playerOne.game.isPaused() || playerTwo.game.isPaused();
        if (anyPaused) {
            pauseLabel.setText("");
            pauseHintLabel.setText("");
            playerOne.game.resume();
            playerTwo.game.resume();
        } else {
            pauseLabel.setText("PAUSED");
            pauseHintLabel.setText("Press P to continue");
            playerOne.game.pause();
            playerTwo.game.pause();
        }
    }

    private void toggleSound() {
        if (playerOne.game.isGameOver() && playerTwo.game.isGameOver()) return;
        boolean newValue = !configuration.enableSoundEffects();
        paintSoundLabel(newValue);
        AppContext.setConfig(configuration.withSoundEffects(newValue));
        configuration = AppContext.getConfig();
    }

    private void toggleMusic() {
        if (playerOne.game.isGameOver() && playerTwo.game.isGameOver()) return;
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
            case DOWN -> playerOne.softDropping = false;
            case K -> playerTwo.softDropping = false;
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
        slot.levelLabel.setText("Level " + slot.game.getCurrentLevel() + " (Start " + slot.game.getStartingLevel() + ")");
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
    private void onBack(ActionEvent actionEvent) {
        playerOne.game.pause();
        playerTwo.game.pause();
        AudioEngine.pause();
        if (SceneManager.showQuitConfirmation(cancelButton)) {
            timer.stop();
            AudioEngine.stopMusic();
            playerOne.close();
            playerTwo.close();
            SceneManager.show("main.fxml", Constants.APP_TITLE);
        } else {
            AudioEngine.resume();
            playerOne.game.resume();
            playerTwo.game.resume();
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
