package main;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.event.KeyEvent;

import org.junit.jupiter.api.Test;

import inputs.KeyboardInputs;

class KeyboardInputsTest {
    @Test
    void forwardsKeyPressAndReleaseToGame() {
        Game game = GameTestSupport.newGame();
        GamePanel panel = new GamePanel(game);
        KeyboardInputs inputs = new KeyboardInputs(panel);

        inputs.keyPressed(new KeyEvent(panel, KeyEvent.KEY_PRESSED, 1L, 0, KeyEvent.VK_D, 'd'));
        game.update();
        inputs.keyReleased(new KeyEvent(panel, KeyEvent.KEY_RELEASED, 2L, 0, KeyEvent.VK_D, 'd'));
        game.update();

        assertEquals(153.0, game.getPlayer().getX());
    }
}

