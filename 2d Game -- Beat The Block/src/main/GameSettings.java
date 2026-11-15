package main;

import java.awt.event.KeyEvent;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

public final class GameSettings {
    public enum Action {
        LEFT, RIGHT, UP, DOWN
    }

    private static final int DEFAULT_MUSIC_VOLUME = 75;
    private static final int DEFAULT_SFX_VOLUME = 75;
    private static final int DEFAULT_TARGET_FPS = 120;
    private final Preferences preferences = Preferences.userNodeForPackage(GameSettings.class);
    private volatile int musicVolume;
    private volatile int sfxVolume;
    private volatile int targetFps;
    private volatile int leftKey;
    private volatile int rightKey;
    private volatile int upKey;
    private volatile int downKey;

    public GameSettings() {
        musicVolume = clamp(preferences.getInt("musicVolume", DEFAULT_MUSIC_VOLUME), 0, 100);
        sfxVolume = clamp(preferences.getInt("sfxVolume", DEFAULT_SFX_VOLUME), 0, 100);
        targetFps = validTargetFps(preferences.getInt("targetFps", DEFAULT_TARGET_FPS))
                ? preferences.getInt("targetFps", DEFAULT_TARGET_FPS)
                : DEFAULT_TARGET_FPS;
        leftKey = loadKey("leftKey", KeyEvent.VK_A);
        rightKey = loadKey("rightKey", KeyEvent.VK_D);
        upKey = loadKey("upKey", KeyEvent.VK_W);
        downKey = loadKey("downKey", KeyEvent.VK_S);
    }

    public int getMusicVolume() {
        return musicVolume;
    }

    public int getSfxVolume() {
        return sfxVolume;
    }

    public void setMusicVolumePreview(int musicVolume) {
        this.musicVolume = clamp(musicVolume, 0, 100);
    }

    public void saveMusicVolume() {
        save();
    }

    public void setSfxVolumePreview(int sfxVolume) {
        this.sfxVolume = clamp(sfxVolume, 0, 100);
    }

    public void saveSfxVolume() {
        save();
    }

    public int getTargetFps() {
        return targetFps;
    }

    public void setTargetFps(int targetFps) {
        if (!validTargetFps(targetFps)) {
            throw new IllegalArgumentException("Unsupported frame rate: " + targetFps);
        }
        this.targetFps = targetFps;
        save();
    }

    public int getBinding(Action action) {
        switch (action) {
            case LEFT:
                return leftKey;
            case RIGHT:
                return rightKey;
            case UP:
                return upKey;
            case DOWN:
                return downKey;
            default:
                throw new IllegalArgumentException("Unsupported action: " + action);
        }
    }

    public void setBinding(Action action, int keyCode) {
        if (!isBindableKey(keyCode)) {
            throw new IllegalArgumentException("Key cannot be used for movement: " + keyCode);
        }

        int previousKey = getBinding(action);
        for (Action other : Action.values()) {
            if (other != action && getBinding(other) == keyCode) {
                setBindingValue(other, previousKey);
                break;
            }
        }
        setBindingValue(action, keyCode);
        save();
    }

    public boolean isBindableKey(int keyCode) {
        return isValidBindableKey(keyCode);
    }

    private int loadKey(String name, int defaultKey) {
        int keyCode = preferences.getInt(name, defaultKey);
        return isValidBindableKey(keyCode) ? keyCode : defaultKey;
    }

    private void setBindingValue(Action action, int keyCode) {
        switch (action) {
            case LEFT:
                leftKey = keyCode;
                break;
            case RIGHT:
                rightKey = keyCode;
                break;
            case UP:
                upKey = keyCode;
                break;
            case DOWN:
                downKey = keyCode;
                break;
            default:
                throw new IllegalArgumentException("Unsupported action: " + action);
        }
    }

    private boolean isValidBindableKey(int keyCode) {
        return keyCode > 0
                && keyCode != KeyEvent.VK_ENTER
                && keyCode != KeyEvent.VK_ESCAPE
                && keyCode != KeyEvent.VK_SHIFT
                && keyCode != KeyEvent.VK_CONTROL
                && keyCode != KeyEvent.VK_ALT
                && keyCode != KeyEvent.VK_META;
    }

    private boolean validTargetFps(int fps) {
        return fps == 30 || fps == 60 || fps == 120 || fps == 144;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private void save() {
        preferences.putInt("musicVolume", musicVolume);
        preferences.putInt("sfxVolume", sfxVolume);
        preferences.putInt("targetFps", targetFps);
        preferences.putInt("leftKey", leftKey);
        preferences.putInt("rightKey", rightKey);
        preferences.putInt("upKey", upKey);
        preferences.putInt("downKey", downKey);
        try {
            preferences.flush();
        } catch (BackingStoreException e) {
            System.err.println("Unable to save game settings.");
            e.printStackTrace();
        }
    }
}

