package main;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.Window;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

class GameWindowTest {
    @Test
    void createsWindowWhenGraphicsAreAvailableAndReportsHeadlessMode() throws Exception {
        GamePanel panel = new GamePanel(GameTestSupport.newGame());
        if (GraphicsEnvironment.isHeadless()) {
            assertThrows(HeadlessException.class, () -> new GameWindow(panel));
            return;
        }

        Window[] existingWindows = Window.getWindows();
        SwingUtilities.invokeAndWait(() -> new GameWindow(panel));
        JFrame gameFrame = null;
        for (Window window : Window.getWindows()) {
            if (window instanceof JFrame && !contains(existingWindows, window)) {
                gameFrame = (JFrame) window;
                break;
            }
        }
        assertNotNull(gameFrame);
        gameFrame.dispose();
    }

    private boolean contains(Window[] windows, Window target) {
        for (Window window : windows) {
            if (window == target) {
                return true;
            }
        }
        return false;
    }
}

