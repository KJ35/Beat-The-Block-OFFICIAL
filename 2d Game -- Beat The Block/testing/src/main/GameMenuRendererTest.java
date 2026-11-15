package main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

class GameMenuRendererTest {
    private final GameMenuRenderer renderer = new GameMenuRenderer();

    @Test
    void detectsButtonsAndSliderRange() {
        assertTrue(renderer.isStartButtonAt(825, 405));
        assertFalse(renderer.isStartButtonAt(824, 405));
        assertTrue(renderer.isSettingsButtonAt(1000, 529));
        assertTrue(renderer.isCreditsButtonAt(1000, 619));
        assertTrue(renderer.isBackButtonAt(1000, 850));
        assertTrue(renderer.isVolumeSliderAt(760, 330));
        assertTrue(renderer.isSfxVolumeSliderAt(760, 410));
        assertEquals(0, renderer.volumeAt(0));
        assertEquals(100, renderer.volumeAt(2000));
    }

    @Test
    void identifiesFrameRateAndBindingChoices() {
        assertEquals(30, renderer.frameRateAt(797, 521, 2000));
        assertEquals(60, renderer.frameRateAt(932, 521, 2000));
        assertEquals(-1, renderer.frameRateAt(797, 550, 2000));
        assertFalse(renderer.isVolumeSliderAt(760, 410));
        assertFalse(renderer.isSfxVolumeSliderAt(760, 330));
        assertEquals(GameSettings.Action.LEFT, renderer.bindingAt(1200, 590));
        assertEquals(GameSettings.Action.DOWN, renderer.bindingAt(1200, 755));
        assertNull(renderer.bindingAt(1000, 590));
    }

    @Test
    void rendersEachMenuScreen() {
        GameSettings settings = new GameSettings();
        BufferedImage canvas = new BufferedImage(2000, 1044, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = canvas.createGraphics();

        for (GameMenuRenderer.Screen screen : new GameMenuRenderer.Screen[] {
                GameMenuRenderer.Screen.TITLE,
                GameMenuRenderer.Screen.SETTINGS,
                GameMenuRenderer.Screen.CREDITS
        }) {
            renderer.render(graphics, canvas.getWidth(), screen, settings, null, true);
        }
        renderer.renderHud(graphics, canvas.getWidth(), canvas.getHeight(), 3, 1800);
        renderer.renderLevelComplete(graphics, canvas.getWidth(), canvas.getHeight(), 1800);
        renderer.renderGameOver(graphics, canvas.getWidth(), canvas.getHeight(), 400);
        renderer.renderFightAnnouncement(graphics, canvas.getWidth(), canvas.getHeight(), 2);

        graphics.dispose();
    }
}

