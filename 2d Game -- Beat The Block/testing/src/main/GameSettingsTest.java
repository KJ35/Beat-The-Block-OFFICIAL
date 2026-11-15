package main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.event.KeyEvent;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameSettingsTest {
    private static final String[] KEYS = {
        "musicVolume", "sfxVolume", "targetFps", "leftKey", "rightKey", "upKey", "downKey"
    };

    private Preferences preferences;
    private String[] originalValues;

    @BeforeEach
    void isolatePreferences() throws BackingStoreException {
        preferences = Preferences.userNodeForPackage(GameSettings.class);
        originalValues = new String[KEYS.length];
        for (int i = 0; i < KEYS.length; i++) {
            originalValues[i] = preferences.get(KEYS[i], null);
            preferences.remove(KEYS[i]);
        }
        preferences.flush();
    }

    @AfterEach
    void restorePreferences() throws BackingStoreException {
        for (int i = 0; i < KEYS.length; i++) {
            if (originalValues[i] == null) {
                preferences.remove(KEYS[i]);
            } else {
                preferences.put(KEYS[i], originalValues[i]);
            }
        }
        preferences.flush();
    }

    @Test
    void loadsDefaultsAndClampsVolume() {
        GameSettings settings = new GameSettings();
        assertEquals(75, settings.getMusicVolume());
        assertEquals(75, settings.getSfxVolume());
        assertEquals(120, settings.getTargetFps());
        assertEquals(KeyEvent.VK_A, settings.getBinding(GameSettings.Action.LEFT));
        assertEquals(KeyEvent.VK_D, settings.getBinding(GameSettings.Action.RIGHT));
        assertEquals(KeyEvent.VK_W, settings.getBinding(GameSettings.Action.UP));
        assertEquals(KeyEvent.VK_S, settings.getBinding(GameSettings.Action.DOWN));

        settings.setMusicVolumePreview(120);
        assertEquals(100, settings.getMusicVolume());
        settings.setMusicVolumePreview(-1);
        assertEquals(0, settings.getMusicVolume());
        settings.setSfxVolumePreview(120);
        assertEquals(100, settings.getSfxVolume());
        settings.setSfxVolumePreview(-1);
        assertEquals(0, settings.getSfxVolume());
    }

    @Test
    void savesMusicVolumeAndSupportedFrameRate() {
        GameSettings settings = new GameSettings();
        settings.setMusicVolumePreview(45);
        settings.setSfxVolumePreview(30);
        settings.saveMusicVolume();
        settings.setTargetFps(60);

        GameSettings reloaded = new GameSettings();
        assertEquals(45, reloaded.getMusicVolume());
        assertEquals(30, reloaded.getSfxVolume());
        assertEquals(60, reloaded.getTargetFps());
    }

    @Test
    void rejectsUnsupportedFrameRatesWithoutChangingCurrentRate() {
        GameSettings settings = new GameSettings();
        settings.setTargetFps(144);

        assertThrows(IllegalArgumentException.class, () -> settings.setTargetFps(59));
        assertEquals(144, settings.getTargetFps());
    }

    @Test
    void swapsDuplicateBindingsAndRejectsReservedKeys() {
        GameSettings settings = new GameSettings();
        settings.setBinding(GameSettings.Action.LEFT, KeyEvent.VK_D);

        assertEquals(KeyEvent.VK_D, settings.getBinding(GameSettings.Action.LEFT));
        assertEquals(KeyEvent.VK_A, settings.getBinding(GameSettings.Action.RIGHT));
        assertEquals(KeyEvent.VK_D, new GameSettings().getBinding(GameSettings.Action.LEFT));
        assertFalse(settings.isBindableKey(KeyEvent.VK_ESCAPE));
        assertThrows(IllegalArgumentException.class,
                () -> settings.setBinding(GameSettings.Action.UP, KeyEvent.VK_ESCAPE));
        assertEquals(KeyEvent.VK_W, settings.getBinding(GameSettings.Action.UP));
    }
}

