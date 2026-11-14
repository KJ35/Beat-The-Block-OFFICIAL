package src.main;

import java.awt.Graphics;
import java.awt.event.KeyEvent;

import src.entities.Player;
import src.levels.Level;

public class Game implements Runnable {
    private static final int UPS_SET = 100;

    private final GameWindow gameWindow;
    private final GamePanel gamePanel;
    private final Player player;
    private final Level level;
    private final GameSettings settings = new GameSettings();
    private final GameMenuRenderer menuRenderer = new GameMenuRenderer();
    private final MusicPlayer musicPlayer;
    private volatile GameMenuRenderer.Screen screen = GameMenuRenderer.Screen.TITLE;
    private GameSettings.Action pendingBinding;
    private boolean draggingVolumeSlider;

    public Game() {
        player = new Player(150, 800);
        level = new Level(player);
        gamePanel = new GamePanel(this);
        musicPlayer = new MusicPlayer(Game.class, "/Beat the block instrumental take one.wav",
                settings.getMusicVolume());
        gameWindow = new GameWindow(gamePanel);
        gamePanel.requestFocusInWindow();
        startGameLoop();
    }

    private void startGameLoop() {
        new Thread(this, "game-loop").start();
    }

    public void update() {
        if (screen == GameMenuRenderer.Screen.PLAYING) {
            level.update();
        } else {
            player.updateGame();
        }
    }

    public void render(Graphics g) {
        if (screen == GameMenuRenderer.Screen.PLAYING) {
            level.render(g);
        } else {
            level.renderTitleScreen(g);
            menuRenderer.render(g, gamePanel.getWidth(), screen, settings, pendingBinding,
                    musicPlayer.hasVolumeControl());
        }
    }

    public void startGame() {
        player.resetDirBooleans();
        screen = GameMenuRenderer.Screen.PLAYING;
    }

    public void handleKeyPressed(int keyCode) {
        if (pendingBinding != null) {
            if (keyCode == KeyEvent.VK_ESCAPE) {
                pendingBinding = null;
            } else if (settings.isBindableKey(keyCode)) {
                settings.setBinding(pendingBinding, keyCode);
                pendingBinding = null;
            }
            return;
        }

        if ((screen == GameMenuRenderer.Screen.SETTINGS || screen == GameMenuRenderer.Screen.CREDITS)
                && keyCode == KeyEvent.VK_ESCAPE) {
            screen = GameMenuRenderer.Screen.TITLE;
            return;
        }
        if (screen == GameMenuRenderer.Screen.TITLE && keyCode == KeyEvent.VK_ENTER) {
            startGame();
            return;
        }
        if (screen == GameMenuRenderer.Screen.TITLE || screen == GameMenuRenderer.Screen.PLAYING) {
            setMovementKey(keyCode, true);
        }
    }

    public void handleKeyReleased(int keyCode) {
        if (screen == GameMenuRenderer.Screen.TITLE || screen == GameMenuRenderer.Screen.PLAYING) {
            setMovementKey(keyCode, false);
        }
    }

    private void setMovementKey(int keyCode, boolean pressed) {
        if (keyCode == settings.getBinding(GameSettings.Action.LEFT)) {
            player.setLeft(pressed);
        }
        if (keyCode == settings.getBinding(GameSettings.Action.RIGHT)) {
            player.setRight(pressed);
        }
        if (keyCode == settings.getBinding(GameSettings.Action.UP)) {
            player.setUp(pressed);
        }
        if (keyCode == settings.getBinding(GameSettings.Action.DOWN)) {
            player.setDown(pressed);
        }
    }

    public void handleMouseClick(int x, int y) {
        if (screen == GameMenuRenderer.Screen.TITLE) {
            if (menuRenderer.isStartButtonAt(x, y)) {
                startGame();
            } else if (menuRenderer.isSettingsButtonAt(x, y)) {
                player.resetDirBooleans();
                screen = GameMenuRenderer.Screen.SETTINGS;
            } else if (menuRenderer.isCreditsButtonAt(x, y)) {
                player.resetDirBooleans();
                screen = GameMenuRenderer.Screen.CREDITS;
            }
        } else if (screen == GameMenuRenderer.Screen.SETTINGS) {
            handleSettingsClick(x, y);
        } else if (screen == GameMenuRenderer.Screen.CREDITS && menuRenderer.isBackButtonAt(x, y)) {
            screen = GameMenuRenderer.Screen.TITLE;
        } else if (screen == GameMenuRenderer.Screen.PLAYING) {
            player.setAttacking(true);
        }
    }

    public void handleMousePressed(int x, int y) {
        if (screen == GameMenuRenderer.Screen.SETTINGS && menuRenderer.isVolumeSliderAt(x, y)) {
            draggingVolumeSlider = true;
            updateVolumeFromMouse(x);
        }
    }

    public void handleMouseDragged(int x) {
        if (draggingVolumeSlider) {
            updateVolumeFromMouse(x);
        }
    }

    public void handleMouseReleased() {
        if (draggingVolumeSlider) {
            draggingVolumeSlider = false;
            settings.saveMusicVolume();
        }
    }

    private void handleSettingsClick(int x, int y) {
        if (menuRenderer.isBackButtonAt(x, y)) {
            pendingBinding = null;
            screen = GameMenuRenderer.Screen.TITLE;
            return;
        }

        int frameRate = menuRenderer.frameRateAt(x, y, gamePanel.getWidth());
        if (frameRate > 0) {
            settings.setTargetFps(frameRate);
            return;
        }

        GameSettings.Action binding = menuRenderer.bindingAt(x, y);
        if (binding != null) {
            pendingBinding = binding;
        }
    }

    private void updateVolumeFromMouse(int x) {
        settings.setMusicVolumePreview(menuRenderer.volumeAt(x));
        musicPlayer.setVolume(settings.getMusicVolume());
    }

    @Override
    public void run() {
        double timePerUpdate = 1000000000.0 / UPS_SET;
        double previousTime = System.nanoTime();
        double deltaUpdates = 0;
        double deltaFrames = 0;
        while (true) {
            double currentTime = System.nanoTime();
            double elapsedTime = currentTime - previousTime;
            previousTime = currentTime;

            deltaUpdates += elapsedTime / timePerUpdate;
            deltaFrames += elapsedTime / (1000000000.0 / settings.getTargetFps());

            if (deltaUpdates >= 1) {
                update();
                deltaUpdates--;
            }

            if (deltaFrames >= 1) {
                gamePanel.repaint();
                deltaFrames--;
            }
        }
    }

    public void windowFocusLost() {
        player.resetDirBooleans();
        handleMouseReleased();
    }

}