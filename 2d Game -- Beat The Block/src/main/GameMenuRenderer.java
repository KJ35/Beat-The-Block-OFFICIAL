package main;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.util.Locale;

final class GameMenuRenderer {
    enum Screen {
        TITLE, SETTINGS, CREDITS, PLAYING, LEVEL_COMPLETE, GAME_OVER
    }

    private static final int SLIDER_X = 760;
    private static final int SLIDER_WIDTH = 480;
    private static final int MUSIC_SLIDER_Y = 330;
    private static final int SFX_SLIDER_Y = 410;
    private static final int BINDING_ROW_START_Y = 590;
    private static final int FPS_BUTTON_WIDTH = 120;
    private static final int FPS_BUTTON_GAP = 15;
    private static final int BINDING_BUTTON_X = 1140;
    private static final int BINDING_BUTTON_WIDTH = 260;
    private static final int[] FRAME_RATE_OPTIONS = { 30, 60, 120, 144 };
    private static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 64);
    private static final Font PAGE_TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 52);
    private static final Font BUTTON_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 23);
    private static final Font LABEL_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 24);
    private static final String[] BINDING_LABELS = {
        "Move left", "Move right", "Move up", "Move down"
    };

    void render(Graphics graphics, int panelWidth, Screen screen, GameSettings settings,
            GameSettings.Action pendingBinding, boolean volumeControlAvailable) {
        switch (screen) {
            case TITLE:
                drawTitleScreen(graphics, panelWidth);
                break;
            case SETTINGS:
                drawSettingsScreen(graphics, panelWidth, settings, pendingBinding, volumeControlAvailable);
                break;
            case CREDITS:
                drawCreditsScreen(graphics, panelWidth);
                break;
            default:
                break;
        }
    }

    void renderHud(Graphics graphics, int panelWidth, int panelHeight, int wave, int score) {
        int boxWidth = 340;
        int boxHeight = 58;
        int boxX = Math.max(12, panelWidth - boxWidth - 20);
        int boxY = Math.max(12, panelHeight - boxHeight - 20);
        drawPanel(graphics, boxX, boxY, boxWidth, boxHeight);

        String text = "Wave " + wave + "   Score: " + score;
        graphics.setFont(LABEL_FONT);
        FontMetrics metrics = graphics.getFontMetrics();
        int textX = boxX + (boxWidth - metrics.stringWidth(text)) / 2;
        int textY = boxY + (boxHeight - metrics.getHeight()) / 2 + metrics.getAscent();
        graphics.setColor(Color.WHITE);
        graphics.drawString(text, textX, textY);
    }

    void renderLevelComplete(Graphics graphics, int panelWidth, int panelHeight, int score) {
        int panelX = (panelWidth - 760) / 2;
        int panelY = (panelHeight - 340) / 2;
        drawPanel(graphics, panelX, panelY, 760, 340);
        drawCenteredText(graphics, panelWidth, "LEVEL COMPLETE", panelY + 100, PAGE_TITLE_FONT);
        drawCenteredText(graphics, panelWidth, "Final score: " + score, panelY + 185, LABEL_FONT);
        drawCenteredText(graphics, panelWidth, "Press ENTER to play again", panelY + 255, LABEL_FONT);
    }

    void renderGameOver(Graphics graphics, int panelWidth, int panelHeight, int score) {
        int panelX = (panelWidth - 760) / 2;
        int panelY = (panelHeight - 340) / 2;
        drawPanel(graphics, panelX, panelY, 760, 340);
        drawCenteredText(graphics, panelWidth, "GAME OVER", panelY + 100, PAGE_TITLE_FONT);
        drawCenteredText(graphics, panelWidth, "Final score: " + score, panelY + 185, LABEL_FONT);
        drawCenteredText(graphics, panelWidth, "Press ENTER to play again", panelY + 255, LABEL_FONT);
    }

    void renderFightAnnouncement(Graphics graphics, int panelWidth, int panelHeight, int wave) {
        int panelX = (panelWidth - 620) / 2;
        int panelY = (panelHeight - 210) / 2;
        drawPanel(graphics, panelX, panelY, 620, 210);
        drawCenteredText(graphics, panelWidth, "WAVE " + wave, panelY + 75, LABEL_FONT);
        drawCenteredText(graphics, panelWidth, "FIGHT!", panelY + 155, PAGE_TITLE_FONT);
    }

    boolean isStartButtonAt(int x, int y) {
        return inside(x, y, 825, 405, 350, 68);
    }

    boolean isSettingsButtonAt(int x, int y) {
        return inside(x, y, 825, 495, 350, 68);
    }

    boolean isCreditsButtonAt(int x, int y) {
        return inside(x, y, 825, 585, 350, 68);
    }

    boolean isBackButtonAt(int x, int y) {
        return inside(x, y, 850, 820, 300, 64);
    }

    boolean isVolumeSliderAt(int x, int y) {
        return isSliderAt(x, y, MUSIC_SLIDER_Y);
    }

    boolean isSfxVolumeSliderAt(int x, int y) {
        return isSliderAt(x, y, SFX_SLIDER_Y);
    }

    int volumeAt(int x) {
        int sliderX = Math.max(SLIDER_X, Math.min(SLIDER_X + SLIDER_WIDTH, x));
        return Math.round((sliderX - SLIDER_X) * 100.0f / SLIDER_WIDTH);
    }

    int frameRateAt(int x, int y, int panelWidth) {
        int startX = frameRateStartX(panelWidth);
        for (int i = 0; i < FRAME_RATE_OPTIONS.length; i++) {
            int buttonX = startX + i * (FPS_BUTTON_WIDTH + FPS_BUTTON_GAP);
            if (inside(x, y, buttonX, 495, FPS_BUTTON_WIDTH, 52)) {
                return FRAME_RATE_OPTIONS[i];
            }
        }
        return -1;
    }

    GameSettings.Action bindingAt(int x, int y) {
        GameSettings.Action[] actions = GameSettings.Action.values();
        for (int i = 0; i < actions.length; i++) {
            if (inside(x, y, BINDING_BUTTON_X, bindingRowY(i), BINDING_BUTTON_WIDTH, 46)) {
                return actions[i];
            }
        }
        return null;
    }

    private int frameRateStartX(int panelWidth) {
        int width = FRAME_RATE_OPTIONS.length * FPS_BUTTON_WIDTH
                + (FRAME_RATE_OPTIONS.length - 1) * FPS_BUTTON_GAP;
        return (panelWidth - width) / 2;
    }

    private int bindingRowY(int index) {
        return BINDING_ROW_START_Y + index * 55;
    }

    private boolean isSliderAt(int x, int y, int sliderY) {
        return x >= SLIDER_X - 12 && x <= SLIDER_X + SLIDER_WIDTH + 12
                && y >= sliderY - 12 && y <= sliderY + 22;
    }

    private boolean inside(int x, int y, int boxX, int boxY, int width, int height) {
        return x >= boxX && x <= boxX + width && y >= boxY && y <= boxY + height;
    }

    private void drawTitleScreen(Graphics graphics, int panelWidth) {
        drawPanel(graphics, 760, 120, 480, 630);
        drawCenteredText(graphics, panelWidth, "BEAT THE BLOCK", 180, TITLE_FONT);
        drawCenteredText(graphics, panelWidth, "Move with your configured keys", 275,
                new Font(Font.SANS_SERIF, Font.PLAIN, 25));
        drawButton(graphics, "START", 825, 405, 350, 68, false);
        drawButton(graphics, "SETTINGS", 825, 495, 350, 68, false);
        drawButton(graphics, "CREDITS", 825, 585, 350, 68, false);
        drawCenteredText(graphics, panelWidth, "Press ENTER to start", 720,
                new Font(Font.SANS_SERIF, Font.PLAIN, 22));
    }

    private void drawSettingsScreen(Graphics graphics, int panelWidth, GameSettings settings,
            GameSettings.Action pendingBinding, boolean volumeControlAvailable) {
        drawPanel(graphics, 520, 110, 960, 820);
        drawCenteredText(graphics, panelWidth, "SETTINGS", 195, PAGE_TITLE_FONT);

        drawLabel(graphics, "Music volume: " + settings.getMusicVolume() + "%", 650, 290);
        drawSlider(graphics, settings.getMusicVolume(), MUSIC_SLIDER_Y);
        drawLabel(graphics, "SFX volume: " + settings.getSfxVolume() + "%", 650, 370);
        drawSlider(graphics, settings.getSfxVolume(), SFX_SLIDER_Y);
        if (!volumeControlAvailable) {
            drawLabel(graphics, "Music volume control is unavailable on this audio device.", 650, 450);
        }

        drawLabel(graphics, "Frame rate", 650, 485);
        int fpsStartX = frameRateStartX(panelWidth);
        for (int i = 0; i < FRAME_RATE_OPTIONS.length; i++) {
            int fps = FRAME_RATE_OPTIONS[i];
            int buttonX = fpsStartX + i * (FPS_BUTTON_WIDTH + FPS_BUTTON_GAP);
            drawButton(graphics, fps + " FPS", buttonX, 495, FPS_BUTTON_WIDTH, 52,
                    settings.getTargetFps() == fps);
        }

        String bindingInstructions = pendingBinding == null
                ? "Movement keys (click a key to rebind):"
                : "Press a key for " + actionName(pendingBinding) + " (Esc cancels)";
        drawLabel(graphics, bindingInstructions, 650, 575);
        GameSettings.Action[] actions = GameSettings.Action.values();
        for (int i = 0; i < actions.length; i++) {
            int rowY = bindingRowY(i);
            drawLabel(graphics, BINDING_LABELS[i], 650, rowY + 30);
            String keyName = pendingBinding == actions[i]
                    ? "Press a key..."
                    : KeyEvent.getKeyText(settings.getBinding(actions[i]));
            drawButton(graphics, keyName, BINDING_BUTTON_X, rowY, BINDING_BUTTON_WIDTH, 46,
                    pendingBinding == actions[i]);
        }
        drawButton(graphics, "BACK", 850, 820, 300, 64, false);
    }

    private void drawCreditsScreen(Graphics graphics, int panelWidth) {
        drawPanel(graphics, 600, 160, 800, 760);
        drawCenteredText(graphics, panelWidth, "CREDITS", 235, PAGE_TITLE_FONT);
        drawCenteredText(graphics, panelWidth, "Beat The Block", 350,
                new Font(Font.SANS_SERIF, Font.BOLD, 32));
        drawCenteredText(graphics, panelWidth, "Game development: Beat The Block project", 430,
                new Font(Font.SANS_SERIF, Font.PLAIN, 26));
        drawCenteredText(graphics, panelWidth, "Visual assets: game sprites and backgrounds", 490,
                new Font(Font.SANS_SERIF, Font.PLAIN, 26));
        drawCenteredText(graphics, panelWidth, "Audio: included background soundtrack", 550,
                new Font(Font.SANS_SERIF, Font.PLAIN, 26));
        drawButton(graphics, "BACK", 850, 820, 300, 64, false);
    }

    private String actionName(GameSettings.Action action) {
        return action.name().toLowerCase(Locale.ROOT);
    }

    private void drawPanel(Graphics graphics, int x, int y, int width, int height) {
        graphics.setColor(new Color(0, 0, 0, 190));
        graphics.fillRoundRect(x, y, width, height, 32, 32);
    }

    private void drawLabel(Graphics graphics, String text, int x, int y) {
        graphics.setFont(LABEL_FONT);
        graphics.setColor(Color.WHITE);
        graphics.drawString(text, x, y);
    }

    private void drawButton(Graphics graphics, String text, int x, int y,
            int width, int height, boolean selected) {
        graphics.setColor(selected ? new Color(90, 150, 220) : new Color(45, 55, 70));
        graphics.fillRoundRect(x, y, width, height, 18, 18);
        graphics.setColor(Color.WHITE);
        graphics.setFont(BUTTON_FONT);
        FontMetrics metrics = graphics.getFontMetrics();
        int textX = x + (width - metrics.stringWidth(text)) / 2;
        int textY = y + (height - metrics.getHeight()) / 2 + metrics.getAscent();
        graphics.drawString(text, textX, textY);
    }

    private void drawSlider(Graphics graphics, int volume, int sliderY) {
        int fillWidth = SLIDER_WIDTH * volume / 100;
        graphics.setColor(new Color(110, 115, 125));
        graphics.fillRoundRect(SLIDER_X, sliderY, SLIDER_WIDTH, 14, 14, 14);
        graphics.setColor(new Color(90, 150, 220));
        graphics.fillRoundRect(SLIDER_X, sliderY, fillWidth, 14, 14, 14);
        graphics.fillOval(SLIDER_X + fillWidth - 10, sliderY - 5, 24, 24);
    }

    private void drawCenteredText(Graphics graphics, int panelWidth, String text, int y, Font font) {
        graphics.setFont(font);
        FontMetrics metrics = graphics.getFontMetrics(font);
        int x = (panelWidth - metrics.stringWidth(text)) / 2;
        graphics.setColor(Color.BLACK);
        graphics.drawString(text, x + 3, y + 3);
        graphics.setColor(Color.WHITE);
        graphics.drawString(text, x, y);
    }
}

