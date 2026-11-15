package main;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.event.MouseEvent;

import org.junit.jupiter.api.Test;

import inputs.MouseInputs;

class MouseInputsTest {
    @Test
    void forwardsLeftClickToGameAndIgnoresOtherButtons() {
        Game game = GameTestSupport.newGame();
        GamePanel panel = new GamePanel(game);
        MouseInputs inputs = new MouseInputs(panel);

        inputs.mouseClicked(mouseEvent(panel, MouseEvent.MOUSE_CLICKED, 1000, 439, MouseEvent.BUTTON3));
        assertEquals(GameMenuRenderer.Screen.TITLE, game.getScreen());

        inputs.mouseClicked(mouseEvent(panel, MouseEvent.MOUSE_CLICKED, 1000, 439, MouseEvent.BUTTON1));
        assertEquals(GameMenuRenderer.Screen.PLAYING, game.getScreen());
    }

    private MouseEvent mouseEvent(GamePanel panel, int id, int x, int y, int button) {
        return new MouseEvent(panel, id, 1L, 0, x, y, 1, false, button);
    }
}

