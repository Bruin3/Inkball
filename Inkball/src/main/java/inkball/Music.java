package inkball;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * The Music class represent the background music in the Inkball game.
 * It provides functionality for playing, stopping, and controlling the volume of audio files.
 * It supports looping music playback and adjusting volume levels.
 */
public class Music {

    /**
     * The Clip object used to play the audio file.
     */
    private Clip clip;

    /**
     * The file path of the music file to be played.
     */
    private String filePath;

    /**
     * The volume control for adjusting the playback volume of the audio.
     */
    private FloatControl volumeControl;

    /**
     * Constructs a Music object with the specified file path for the audio file.
     *
     * @param filePath The path to the audio file.
     */
    public Music(String filePath) {
        try {
            File musicPath = new File(filePath);
            if (musicPath.exists()) {
                // Get the audio input stream
                AudioInputStream audioInput = AudioSystem.getAudioInputStream(musicPath);
                clip = AudioSystem.getClip();
                clip.open(audioInput);
            } else {
                System.out.println("no music file found.");
            }
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    /**
     * Stops the currently playing music.
     */
    public void stopMusic() {
        if (clip != null) {
            clip.stop();
        }
    }

    /**
     * Loops the music indefinitely by setting it to loop continuously.
     */
    public void loop(){
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    /**
     * Resumes music playback from the current position.
     */
    public void startMusic() {
        if (clip != null) {
            clip.setFramePosition(0);
            clip.start();
        }
    }
}
