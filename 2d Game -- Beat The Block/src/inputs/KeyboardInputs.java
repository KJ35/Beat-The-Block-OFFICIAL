package src.inputs;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import src.main.GamePanel;

public class KeyboardInputs implements KeyListener {

    private final GamePanel gamePanel;

    public KeyboardInputs(GamePanel gamePanel) {
        this.gamePanel = gamePanel;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
        gamePanel.getGame().handleKeyReleased(e.getKeyCode());
    }

    @Override
    public void keyPressed(KeyEvent e) {
        gamePanel.getGame().handleKeyPressed(e.getKeyCode());
    }
}