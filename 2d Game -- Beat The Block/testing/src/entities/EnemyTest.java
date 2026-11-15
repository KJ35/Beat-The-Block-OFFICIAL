package entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import utilz.SoundEffects;

class EnemyTest {
    @Test
    void movesByOnePixelAndPrioritizesRightAndUp() {
        Enemy enemy = new Enemy(100, 500);
        enemy.setRight(true);
        enemy.setLeft(true);
        enemy.setUp(true);
        enemy.setDown(true);

        enemy.updatePos();

        assertEquals(101.0, enemy.getX());
        assertEquals(499.0, enemy.getY());
    }

    @Test
    void resetsDirectionsAndReducesHealthWhenDamaged() {
        Enemy enemy = new Enemy(100, 500);
        enemy.setRight(true);
        enemy.resetDirBooleans();
        enemy.updatePos();

        assertTrue(enemy.damaged());
        assertEquals(100.0, enemy.getX());
        assertEquals(1, enemy.getHealth());
    }

    @Test
    void requiresTwoHitsToDieAndCannotTakeDamageAfterDeath() {
        Enemy enemy = new Enemy(100, 500);

        assertTrue(enemy.damaged());
        assertEquals(1, enemy.getHealth());
        assertTrue(enemy.damaged());
        assertEquals(0, enemy.getHealth());
        assertFalse(enemy.damaged());
        assertEquals(0, enemy.getHealth());
    }

    @Test
    void playsPunchSoundOnceWhenAnAttackStarts() {
        Enemy enemy = new Enemy(100, 500);
        AtomicInteger punchSounds = new AtomicInteger();
        enemy.setSoundEffects(new SoundEffects() {
            @Override
            public void playPunch() {
                punchSounds.incrementAndGet();
            }

            @Override
            public void playHit() {
            }
        });

        enemy.setAttacking(true);
        enemy.setAttacking(true);
        enemy.setAttacking(false);
        enemy.setAttacking(true);

        assertEquals(2, punchSounds.get());
    }

    @Test
    void playsHitSoundWhenAttackConnects() {
        Enemy enemy = new Enemy(200, 500);
        Player player = new Player(100, 500);
        AtomicInteger hitSounds = new AtomicInteger();
        enemy.setSoundEffects(new SoundEffects() {
            @Override
            public void playPunch() {
            }

            @Override
            public void playHit() {
                hitSounds.incrementAndGet();
            }
        });

        enemy.setAttacking(true);
        for (int i = 0; i < 41; i++) {
            enemy.update(player);
        }

        assertEquals(1, hitSounds.get());
        assertEquals(9, player.getHealth());
    }
}

