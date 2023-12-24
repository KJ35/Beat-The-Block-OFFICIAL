package src.main;

import java.awt.Graphics;

import src.entities.Enemy;
import src.entities.Player;
import src.levels.Lvl;

public class Game implements Runnable {

    private GameWindow gameWindow;
    private GamePanel gamePanel;
    private Thread gameThread;
    private final int FPS_SET = 120;
    private final int UPS_SET = 100;
    private Player player;
    private Lvl levelOne;
    private Enemy enemy;
    public Game() {
        initClasses();
        this.gamePanel = new GamePanel(this);
        this.gameWindow = new GameWindow(gamePanel);
        gamePanel.requestFocus();
        startGameLoop();

    }

    private void initClasses() {
        player = new Player(150, 800);
        levelOne = new Lvl(player);
        // enemy = new Enemy(1000, 500);

    }

    private void startGameLoop() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void update() {
        levelOne.update();
        // enemy.update();
    }

    public void render(Graphics g) {
        levelOne.render(g);
        // enemy.render(g);
    }

    @Override
    public void run() {

        double timePerFrame = 1000000000.0 / FPS_SET;
        double timePerUpdate = 1000000000.0 / UPS_SET;

        double previousTime = System.nanoTime();

        int frames = 0;
        int updates = 0;
        double lastCheck = System.currentTimeMillis();

        double deltaU = 0;
        double deltaF = 0;
        while (true) {
            double currentTime = System.nanoTime();

            deltaU += (currentTime - previousTime) / timePerUpdate;
            deltaF += (currentTime - previousTime) / timePerFrame;
            previousTime = currentTime;

            if (deltaU >= 1) {
                update();
                updates++;
                deltaU--;
            }

            if (deltaF >= 1) {
                gamePanel.repaint();
                frames++;
                deltaF--;
            }

            if (System.currentTimeMillis() - lastCheck >= 1000) {
                lastCheck = System.currentTimeMillis();
                // System.out.println("FPS: " + frames + " | UPS: " + updates);
                frames = 0;
                updates = 0;
            }
        }
    }
    public Player getPlayer(){
        return player;
    }
    public Lvl getLvl(){
        return levelOne;
    }

    public void windowFocusLost() {
        player.resetDirBooleans();
    }

}