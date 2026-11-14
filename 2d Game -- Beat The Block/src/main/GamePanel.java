package src.main;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JPanel;

import src.inputs.KeyboardInputs;
import src.inputs.MouseInputs;

public class GamePanel extends JPanel {
    private static final int PANEL_WIDTH = 2000;
    private static final int PANEL_HEIGHT = 1044;

    private final Game game;

    public GamePanel(Game game) {
        this.game = game;
        setFocusable(true);
        addKeyListener(new KeyboardInputs(this));
        MouseInputs mouseInputs = new MouseInputs(this);
        addMouseListener(mouseInputs);
        addMouseMotionListener(mouseInputs);
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        game.render(g);
    }

    public Game getGame() {
        return game;
    }
}