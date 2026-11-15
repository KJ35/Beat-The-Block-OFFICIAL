package main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

class GamePanelTest {
    @Test
    void configuresPreferredSizeAndRendersItsGame() {
        Game game = GameTestSupport.newGame();
        GamePanel panel = new GamePanel(game);
        BufferedImage canvas = new BufferedImage(2000, 1044, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = canvas.createGraphics();
        panel.paint(graphics);
        graphics.dispose();

        assertEquals(2000, panel.getPreferredSize().width);
        assertEquals(1044, panel.getPreferredSize().height);
        assertTrue(panel.isFocusable());
        assertEquals(game, panel.getGame());
    }
}

