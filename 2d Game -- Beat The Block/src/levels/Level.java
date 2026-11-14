package src.levels;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import src.entities.Enemy;
import src.entities.Player;
import src.utilz.ImageLoader;

public class Level {
    private static final Enemy[] NO_ENEMIES = new Enemy[0];
    private static final int BACKGROUND_TILE_SIZE = 1000;
    private static final int BACKGROUND_TILE_COUNT = 2;
    private static final int ROAD_Y = 960;
    private static final int ROAD_HEIGHT = 1000;
    private static final int HEART_SIZE = 64;

    private final BufferedImage background;
    private final BufferedImage road;
    private final BufferedImage heart;
    private final Player player;
    private final Enemy[] enemies;

    public Level(Player player) {
        this.player = player;
        background = ImageLoader.load(Level.class, "res/blockBackground.png");
        road = ImageLoader.load(Level.class, "res/blackBottom.png");
        heart = ImageLoader.load(Level.class, "res/heart.png");
        enemies = new Enemy[] { new Enemy(1600, 500) };
    }

    public void render(Graphics graphics) {
        renderBackground(graphics);
        for (Enemy enemy : enemies) {
            if (enemy.getHealth() > 0) {
                enemy.render(graphics, player);
            }
        }
        for (int i = 0; i < player.getHealth(); i++) {
            graphics.drawImage(heart, 20 + i * HEART_SIZE, 980, HEART_SIZE, HEART_SIZE, null);
        }
        player.render(graphics, enemies);
    }

    public void renderTitleScreen(Graphics graphics) {
        renderBackground(graphics);
        player.render(graphics, NO_ENEMIES);
    }

    private void renderBackground(Graphics graphics) {
        for (int i = 0; i < BACKGROUND_TILE_COUNT; i++) {
            int tileX = i * BACKGROUND_TILE_SIZE;
            graphics.drawImage(background, tileX, 0, BACKGROUND_TILE_SIZE, BACKGROUND_TILE_SIZE, null);
            graphics.drawImage(road, tileX, ROAD_Y, BACKGROUND_TILE_SIZE, ROAD_HEIGHT, null);
        }
    }

    public void update() {
        player.updateGame();
        updateEnemies();
    }

    private void moveEnemies() {
        for (Enemy enemy : enemies) {
            enemy.resetDirBooleans();
            double distanceX = enemy.getX() - player.getX();
            double distanceY = enemy.getY() - player.getY();

            if (distanceX > 80 && distanceX < 400) {
                enemy.setLeft(true);
                moveEnemyVertically(enemy, distanceY);
            } else if (distanceX > -400 && distanceX < -80) {
                enemy.setRight(true);
                moveEnemyVertically(enemy, distanceY);
            } else {
                enemy.resetIsMoving();
            }
        }
    }

    private void moveEnemyVertically(Enemy enemy, double distanceY) {
        if (distanceY > 0 && distanceY < 400) {
            enemy.setUp(true);
        } else if (distanceY < 0 && distanceY > -400) {
            enemy.setDown(true);
        }
    }

    private void updateEnemies() {
        moveEnemies();
        for (Enemy enemy : enemies) {
            double distanceX = enemy.getX() - player.getX();
            enemy.setAttacking(distanceX <= 80 && distanceX >= -80);
            enemy.update();
        }
    }
}
