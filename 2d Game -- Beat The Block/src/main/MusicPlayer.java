package src.main;

import java.io.IOException;
import java.net.URL;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

final class MusicPlayer {
    private final Clip clip;
    private final FloatControl volumeControl;
    private final boolean volumeUsesDecibels;

    MusicPlayer(Class<?> resourceOwner, String resourcePath, int initialVolume) {
        Clip loadedClip = null;
        FloatControl loadedVolumeControl = null;
        boolean usesDecibels = false;
        URL musicUrl = resourceOwner.getResource(resourcePath);
        if (musicUrl == null) {
            System.err.println("Background music resource not found: " + resourcePath);
        } else {
            try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(musicUrl)) {
                loadedClip = AudioSystem.getClip();
                loadedClip.open(audioStream);
                if (loadedClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    loadedVolumeControl = (FloatControl) loadedClip.getControl(FloatControl.Type.MASTER_GAIN);
                    usesDecibels = true;
                } else if (loadedClip.isControlSupported(FloatControl.Type.VOLUME)) {
                    loadedVolumeControl = (FloatControl) loadedClip.getControl(FloatControl.Type.VOLUME);
                }
                setVolume(loadedVolumeControl, usesDecibels, initialVolume);
                loadedClip.loop(Clip.LOOP_CONTINUOUSLY);
            } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
                if (loadedClip != null) {
                    loadedClip.close();
                }
                loadedClip = null;
                loadedVolumeControl = null;
                usesDecibels = false;
                System.err.println("Unable to start background music.");
                e.printStackTrace();
            }
        }
        clip = loadedClip;
        volumeControl = loadedVolumeControl;
        volumeUsesDecibels = usesDecibels;
    }

    boolean hasVolumeControl() {
        return volumeControl != null;
    }

    void setVolume(int volume) {
        setVolume(volumeControl, volumeUsesDecibels, volume);
    }

    private static void setVolume(FloatControl control, boolean usesDecibels, int volume) {
        if (control == null) {
            return;
        }

        int boundedVolume = Math.max(0, Math.min(100, volume));
        float min = control.getMinimum();
        float max = control.getMaximum();
        float value = usesDecibels
                ? (boundedVolume == 0 ? min : (float) (20 * Math.log10(boundedVolume / 100.0)))
                : min + (max - min) * boundedVolume / 100.0f;
        control.setValue(Math.max(min, Math.min(max, value)));
    }
}
