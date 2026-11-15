package main;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class MusicPlayerTest {
    @Test
    void missingResourceLeavesVolumeControlUnavailableAndVolumeUpdatesSafe() {
        MusicPlayer player = new MusicPlayer(Game.class, "/missing-test-audio.wav", 50);

        assertFalse(player.hasVolumeControl());
        assertDoesNotThrow(() -> player.setVolume(100));
    }
}

