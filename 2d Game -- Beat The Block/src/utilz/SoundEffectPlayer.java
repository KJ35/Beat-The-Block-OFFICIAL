package utilz;

import java.io.IOException;
import java.net.URL;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public final class SoundEffectPlayer implements SoundEffects {
    private final LoadedClip punchClip;
    private final LoadedClip hitClip;

    public SoundEffectPlayer(int initialVolume) {
        punchClip = loadClip("/sounds/swing-punch-l.mp3");
        hitClip = loadClip("/sounds/universfield-classic-punch-impact-352711.mp3");
        setVolume(initialVolume);
    }

    public SoundEffectPlayer() {
        this(75);
    }

    @Override
    public void playPunch() {
        play(punchClip);
    }

    @Override
    public void playHit() {
        play(hitClip);
    }

    @Override
    public void setVolume(int volume) {
        setVolume(punchClip, volume);
        setVolume(hitClip, volume);
    }

    private static LoadedClip loadClip(String resourcePath) {
        URL soundUrl = SoundEffectPlayer.class.getResource(resourcePath);
        if (soundUrl == null) {
            System.err.println("Sound effect resource not found: " + resourcePath);
            return null;
        }

        Clip clip = null;
        try (AudioInputStream sourceStream = AudioSystem.getAudioInputStream(soundUrl)) {
            AudioFormat sourceFormat = sourceStream.getFormat();
            AudioFormat decodedFormat = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                    sourceFormat.getSampleRate(), 16, sourceFormat.getChannels(),
                    sourceFormat.getChannels() * 2, sourceFormat.getSampleRate(), false);
            if (!AudioSystem.isConversionSupported(decodedFormat, sourceFormat)) {
                throw new UnsupportedAudioFileException("No MP3 decoder is available for " + resourcePath);
            }
            try (AudioInputStream decodedStream = AudioSystem.getAudioInputStream(decodedFormat, sourceStream)) {
                clip = AudioSystem.getClip();
                clip.open(decodedStream);
            }
            FloatControl volumeControl = null;
            boolean volumeUsesDecibels = false;
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                volumeUsesDecibels = true;
            } else if (clip.isControlSupported(FloatControl.Type.VOLUME)) {
                volumeControl = (FloatControl) clip.getControl(FloatControl.Type.VOLUME);
            }
            return new LoadedClip(clip, volumeControl, volumeUsesDecibels);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            if (clip != null) {
                clip.close();
            }
            System.err.println("Unable to load sound effect: " + resourcePath);
            e.printStackTrace();
            return null;
        }
    }

    private static void setVolume(LoadedClip loadedClip, int volume) {
        if (loadedClip == null || loadedClip.volumeControl == null) {
            return;
        }

        int boundedVolume = Math.max(0, Math.min(100, volume));
        float min = loadedClip.volumeControl.getMinimum();
        float max = loadedClip.volumeControl.getMaximum();
        float value = loadedClip.volumeUsesDecibels
                ? (boundedVolume == 0 ? min : (float) (20 * Math.log10(boundedVolume / 100.0)))
                : min + (max - min) * boundedVolume / 100.0f;
        loadedClip.volumeControl.setValue(Math.max(min, Math.min(max, value)));
    }

    private static void play(LoadedClip loadedClip) {
        if (loadedClip == null) {
            return;
        }
        Clip clip = loadedClip.clip;
        synchronized (clip) {
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        }
    }

    private static final class LoadedClip {
        private final Clip clip;
        private final FloatControl volumeControl;
        private final boolean volumeUsesDecibels;

        private LoadedClip(Clip clip, FloatControl volumeControl, boolean volumeUsesDecibels) {
            this.clip = clip;
            this.volumeControl = volumeControl;
            this.volumeUsesDecibels = volumeUsesDecibels;
        }
    }
}
