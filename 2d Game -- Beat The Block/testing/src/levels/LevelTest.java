package levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

import entities.Enemy;
import entities.Player;

class LevelTest {
    @Test
    void stagesPlayerEntranceFightAnnouncementAndEnemyEntrance() {
        Player player = new Player(150, 800);
        Level level = new Level(player);
        level.reset();

        assertEquals(-128.0, player.getX());
        for (int i = 0; i < 100 && !level.isFightAnnouncement(); i++) {
            level.update();
        }
        assertEquals(150.0, player.getX());
        assertTrue(level.isFightAnnouncement());

        for (int i = 0; i < 100; i++) {
            level.update();
        }
        Enemy[] enemies = level.getEnemies();
        assertTrue(enemies[0].isEntering());
        assertTrue(enemies[0].getX() > 2000);
        assertFalse(level.isActive());

        advanceToActive(level);
        for (Enemy enemy : level.getEnemies()) {
            assertFalse(enemy.isEntering());
        }
    }

    @Test
    void updatesPlayerAndRendersBothGameViews() {
        Player player = new Player(100, 500);
        Level level = new Level(player);
        level.reset();
        advanceToActive(level);
        player.setRight(true);

        level.update();

        assertEquals(153.0, player.getX());
        BufferedImage canvas = new BufferedImage(2000, 1200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = canvas.createGraphics();
        level.renderTitleScreen(graphics);
        level.render(graphics);
        graphics.dispose();
    }

    @Test
    void awardsPointsAndEndsAfterThreeWaves() {
        Player player = new Player(100, 500);
        Level level = new Level(player);

        assertEquals(1, level.getWave());
        assertEquals(3, level.getEnemyCount());
        assertEquals(0, level.getScore());

        level.reset();
        defeatCurrentWave(level, player);
        assertEquals(-128.0, player.getX());
        assertEquals(2, level.getWave());
        assertEquals(6, level.getEnemyCount());
        assertEquals(300, level.getScore());

        player.damaged();
        defeatCurrentWave(level, player);
        assertEquals(9, player.getHealth());
        assertEquals(-128.0, player.getX());
        assertEquals(3, level.getWave());
        assertEquals(9, level.getEnemyCount());
        assertEquals(900, level.getScore());

        defeatCurrentWave(level, player);
        assertTrue(level.isComplete());
        assertEquals(0, level.getEnemyCount());
        assertEquals(1800, level.getScore());

        level.update();
        assertTrue(level.isComplete());
        assertEquals(1800, level.getScore());

        level.reset();
        assertFalse(level.isComplete());
        assertEquals(1, level.getWave());
        assertEquals(3, level.getEnemyCount());
        assertEquals(0, level.getScore());
        assertEquals(10, player.getHealth());
        assertEquals(-128.0, player.getX());
    }

    private void defeatCurrentWave(Level level, Player player) {
        advanceToActive(level);
        assertEquals(150.0, player.getX());
        for (Enemy enemy : level.getEnemies()) {
            assertTrue(enemy.damaged());
            assertTrue(enemy.damaged());
        }
        level.update();
    }

    private void advanceToActive(Level level) {
        for (int i = 0; i < 500 && !level.isActive(); i++) {
            level.update();
        }
        assertTrue(level.isActive());
    }
}

