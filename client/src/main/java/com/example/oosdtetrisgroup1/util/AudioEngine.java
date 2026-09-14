package com.example.oosdtetrisgroup1.util;

import com.example.oosdtetrisgroup1.TetrisApplication;
import com.example.oosdtetrisgroup1.enums.SoundEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

/**
 * Our audio engine to play music and sfx
 */
public final class AudioEngine {

    private static final Map<SoundEvent, ClipData> CLIPS = loadClips();
    private static MediaPlayer musicPlayer;
    private static String currentLoop = "";
    private static boolean isPlaying = false;

    private AudioEngine() {
    }

    public static void pause() {
        if(musicPlayer != null) {
            musicPlayer.pause();
            isPlaying = false;
        }
    }

    public static void resume() {
        if(musicPlayer != null) {
            musicPlayer.play();
            isPlaying = true;
        }
    }

    private record ClipData(AudioFormat format, byte[] pcm) {
    }

    /// Play the sound effect for the given event, if sound effects are enabled
    public static void playSound(SoundEvent event) {
        if (!AppContext.getConfig().enableSoundEffects()) return;
        if (event == SoundEvent.GAME_OVER) {
            gameOver();
            return;
        }
        ClipData data = CLIPS.get(event);
        if (data == null) return;
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(data.format(), data.pcm(), 0, data.pcm().length);
            clip.addLineListener(e -> {
                if (e.getType() == LineEvent.Type.STOP) clip.close();
            });
            clip.start();
        } catch (LineUnavailableException e) {
            // No free audio line right now; dropping the sound beats crashing the game.
        }
    }

    /// play the game over music
    private static void gameOver() {
        playLoop("sounds/game_over.mp3");
    }

    /// stop palying the current loop
    private static void stopPlaying() {
        if (isPlaying) {
            musicPlayer.pause();
            isPlaying = false;
        }
    }

    /// play a new loop
    private static void playLoop(String resource) {
        stopPlaying();
        if (!AppContext.getConfig().enableMusic()) {
            return;
        }

        if(currentLoop.equalsIgnoreCase(resource)) {
            musicPlayer.play();
            isPlaying = true;
            return;
        }

        Media media = new Media(TetrisApplication.class.getResource(resource).toExternalForm());
        musicPlayer = new MediaPlayer(media);
        musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        musicPlayer.setVolume(0.2);
        musicPlayer.play();
        isPlaying = true;
        currentLoop = resource;
    }

    /// Start looping background music, if music is enabled. No-op if already playing.
    public static void startMusic() {
        stopMusic();
        if (!AppContext.getConfig().enableMusic()) return;
        playLoop("sounds/music.mp3");
    }

    /// Stop background music if it is playing
    public static void stopMusic() {
        if (musicPlayer != null) musicPlayer.stop();
    }

    /// Loads our clips into a new map of audio clips. This forces loading them all into memory
    /// @return A Map of soundevent to the sfx for that sound
    private static Map<SoundEvent, ClipData> loadClips() {
        Map<SoundEvent, ClipData> clips = new EnumMap<>(SoundEvent.class);
        clips.put(SoundEvent.MOVE, loadClip("move.wav"));
        clips.put(SoundEvent.DOWN, loadClip("down.wav"));
        clips.put(SoundEvent.ROTATE, loadClip("rotate.wav"));
        clips.put(SoundEvent.LOCK, loadClip("lock.wav"));
        clips.put(SoundEvent.LINE_CLEAR, loadClip("line_clear.wav"));
        clips.put(SoundEvent.TETRIS, loadClip("tetris.wav"));
        return clips;
    }

    /// This loads the given resource into some clip data for sfx
    /// @param filename The name of the resource to load
    /// @return The clip audio loaded into memory for instant playback
    private static ClipData loadClip(String filename) {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(
                TetrisApplication.class.getResource("sounds/" + filename))) {
            return new ClipData(stream.getFormat(), stream.readAllBytes());
        } catch (UnsupportedAudioFileException | IOException e) {
            throw new IllegalStateException("Failed to load sound: " + filename, e);
        }
    }
}
