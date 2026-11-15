package levels;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.Objects;

import entities.Enemy;
import entities.Player;
import utilz.ImageLoader;
import utilz.SoundEffects;

public class Level {
    private enum Phase {
        IDLE, PLAYER_ENTERING, FIGHT_ANNOUNCEMENT, ENEMIES_ENTERING, ACTIVE, COMPLETE, GAME_OVER
    }

    private static final int ENEMIES_PER_WAVE = 3;
    private static final int WAVE_COUNT = 3;
    private static final int SCORE_PER_ENEMY = 100;
    private static final int FIGHT_ANNOUNCEMENT_UPDATES = 100;
    private static final int BACKGROUND_TILE_SIZE = 1000;
    private static final int BACKGROUND_TILE_COUNT = 2;
    private static final int ROAD_Y = 960;
    private static final int ROAD_HEIGHT = 1000;
    private static final int HEART_SIZE = 64;

    private final BufferedImage background;
    private final BufferedImage road;
    private final BufferedImage heart;
    private final Player player;
    private Enemy[] enemies;
    private SoundEffects soundEffects = SoundEffects.SILENT;
    private int wave;
    private int score;
    private int phaseTicks;
    private Phase phase = Phase.IDLE;

    public Level(Player player) {
        this.player = player;
        background = ImageLoader.load(Level.class, "res/blockBackground.png");
        road = ImageLoader.load(Level.class, "res/blackBottom.png");
        heart = ImageLoader.load(Level.class, "res/heart.png");
        wave = 1;
        enemies = createEnemies(wave);
    }

    public void render(Graphics graphics) {
        renderBackground(graphics);
        if (phase == Phase.ENEMIES_ENTERING || phase == Phase.ACTIVE
                || phase == Phase.COMPLETE || phase == Phase.GAME_OVER) {
            for (Enemy enemy : enemies) {
                if (enemy.getHealth() > 0) {
                    enemy.render(graphics, player);
                }
            }
        }
        for (int i = 0; i < player.getHealth(); i++) {
            graphics.drawImage(heart, 20 + i * HEART_SIZE, 980, HEART_SIZE, HEART_SIZE, null);
        }
        player.render(graphics);
    }

    public void renderTitleScreen(Graphics graphics) {
        renderBackground(graphics);
        player.render(graphics);
    }

    private void renderBackground(Graphics graphics) {
        for (int i = 0; i < BACKGROUND_TILE_COUNT; i++) {
            int tileX = i * BACKGROUND_TILE_SIZE;
            graphics.drawImage(background, tileX, 0, BACKGROUND_TILE_SIZE, BACKGROUND_TILE_SIZE, null);
            graphics.drawImage(road, tileX, ROAD_Y, BACKGROUND_TILE_SIZE, ROAD_HEIGHT, null);
        }
    }

    public void update() {
        switch (phase) {
            case PLAYER_ENTERING:
                if (!player.updateEntrance()) {
                    phase = Phase.FIGHT_ANNOUNCEMENT;
                    phaseTicks = FIGHT_ANNOUNCEMENT_UPDATES;
                }
                return;
            case FIGHT_ANNOUNCEMENT:
                if (--phaseTicks <= 0) {
                    beginEnemyEntrance();
                }
                return;
            case ENEMIES_ENTERING:
                boolean enemiesStillEntering = false;
                for (Enemy enemy : enemies) {
                    enemy.update();
                    enemiesStillEntering |= enemy.isEntering();
                }
                if (!enemiesStillEntering) {
                    phase = Phase.ACTIVE;
                }
                return;
            case ACTIVE:
                if (player.getHealth() <= 0) {
                    phase = Phase.GAME_OVER;
                    return;
                }
                player.updateGame(enemies);
                updateEnemies();
                if (player.getHealth() <= 0) {
                    phase = Phase.GAME_OVER;
                    return;
                }
                updateWaveProgress();
                return;
            default:
            return;
        }
    }

    public void reset() {
        wave = 1;
        score = 0;
        phase = Phase.PLAYER_ENTERING;
        phaseTicks = 0;
        player.reset();
        player.beginEntrance();
        enemies = createEnemies(wave);
    }

    public int getWave() {
        return wave;
    }

    public int getScore() {
        return score;
    }

    public boolean isComplete() {
        return phase == Phase.COMPLETE;
    }

    public boolean isGameOver() {
        return phase == Phase.GAME_OVER;
    }

    public boolean isFightAnnouncement() {
        return phase == Phase.FIGHT_ANNOUNCEMENT;
    }

    boolean isActive() {
        return phase == Phase.ACTIVE;
    }

    int getEnemyCount() {
        return enemies.length;
    }

    Enemy[] getEnemies() {
        return enemies.clone();
    }

    public void setSoundEffects(SoundEffects soundEffects) {
        this.soundEffects = Objects.requireNonNull(soundEffects);
        player.setSoundEffects(this.soundEffects);
        for (Enemy enemy : enemies) {
            enemy.setSoundEffects(this.soundEffects);
        }
    }

    private void moveEnemies() {
        for (Enemy enemy : enemies) {
            if (enemy.getHealth() <= 0) {
                continue;
            }
            enemy.resetDirBooleans();
            double distanceX = enemy.getX() - player.getX();
            double distanceY = enemy.getY() - player.getY();

            if (distanceX > 80 && distanceX < 400) {
                enemy.setLeft(true);
            } else if (distanceX > -400 && distanceX < -80) {
                enemy.setRight(true);
            } else {
                enemy.resetIsMoving();
            }
            if (Math.abs(distanceX) < 400) {
                moveEnemyVertically(enemy, distanceY);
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
            if (enemy.getHealth() <= 0) {
                continue;
            }
            double distanceX = enemy.getX() - player.getX();
            enemy.setAttacking(distanceX <= 80 && distanceX >= -80);
            enemy.update(player);
            if (player.getHealth() <= 0) {
                break;
            }
        }
    }

    private void updateWaveProgress() {
        int remainingCount = 0;
        for (Enemy enemy : enemies) {
            if (enemy.getHealth() > 0) {
                remainingCount++;
            } else {
                score += SCORE_PER_ENEMY;
            }
        }
        if (remainingCount == enemies.length) {
            return;
        }

        Enemy[] survivors = new Enemy[remainingCount];
        int survivorIndex = 0;
        for (Enemy enemy : enemies) {
            if (enemy.getHealth() > 0) {
                survivors[survivorIndex++] = enemy;
            }
        }
        enemies = survivors;
        if (remainingCount == 0) {
            if (wave == WAVE_COUNT) {
                phase = Phase.COMPLETE;
            } else {
                wave++;
                enemies = createEnemies(wave);
                player.beginEntrance();
                phase = Phase.PLAYER_ENTERING;
            }
        }
    }

    private void beginEnemyEntrance() {
        for (int i = 0; i < enemies.length; i++) {
            Enemy enemy = enemies[i];
            enemy.beginEntrance(2050 + i % ENEMIES_PER_WAVE * 70, enemy.getX());
        }
        phase = Phase.ENEMIES_ENTERING;
    }

    private Enemy[] createEnemies(int wave) {
        Enemy[] spawnedEnemies = new Enemy[wave * ENEMIES_PER_WAVE];
        for (int i = 0; i < spawnedEnemies.length; i++) {
            int column = i % ENEMIES_PER_WAVE;
            int row = i / ENEMIES_PER_WAVE;
            Enemy enemy = new Enemy(1000 + column * 300, 550 + row * 120);
            enemy.setSoundEffects(soundEffects);
            spawnedEnemies[i] = enemy;
        }
        return spawnedEnemies;
    }
}

