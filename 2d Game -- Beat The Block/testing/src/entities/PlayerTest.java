package entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import utilz.SoundEffects;

class PlayerTest {
    @Test
    void movesAndStopsAfterDirectionsAreReset() {
        Player player = new Player(100, 500);
        player.setLeft(true);
        player.setDown(true);

        player.updateGame();
        assertEquals(97.0, player.getX());
        assertEquals(503.0, player.getY());

        player.resetDirBooleans();
        player.updateGame();
        assertEquals(97.0, player.getX());
        assertEquals(503.0, player.getY());
    }

    @Test
    void reducesHealthWhenDamaged() {
        Player player = new Player(100, 500);

        player.damaged();

        assertEquals(9, player.getHealth());
    }

    @Test
    void playsPunchSoundOnceWhenAnAttackStarts() {
        Player player = new Player(100, 500);
        AtomicInteger punchSounds = new AtomicInteger();
        player.setSoundEffects(new SoundEffects() {
            @Override
            public void playPunch() {
                punchSounds.incrementAndGet();
            }

            @Override
            public void playHit() {
            }
        });

        player.setAttacking(true);
        player.setAttacking(true);
        player.setAttacking(false);
        player.setAttacking(true);

        assertEquals(2, punchSounds.get());
    }

    @Test
    void playsHitSoundWhenPunchConnects() {
        Player player = new Player(100, 500);
        Enemy enemy = new Enemy(250, 500);
        AtomicInteger hitSounds = new AtomicInteger();
        player.setSoundEffects(new SoundEffects() {
            @Override
            public void playPunch() {
            }

            @Override
            public void playHit() {
                hitSounds.incrementAndGet();
            }
        });

        player.setAttacking(true);
        for (int i = 0; i < 25; i++) {
            player.updateGame(new Enemy[] { enemy });
        }

        assertEquals(1, hitSounds.get());
        assertEquals(1, enemy.getHealth());
    }

    @Test
    void playerPunchHitsBeforeEnemyPunch() {
        Player player = new Player(100, 500);
        Enemy playerTarget = new Enemy(200, 500);
        player.setAttacking(true);
        for (int i = 0; i < 25; i++) {
            player.updateGame(new Enemy[] { playerTarget });
        }
        assertEquals(1, playerTarget.getHealth());

        Player enemyTarget = new Player(100, 500);
        Enemy enemy = new Enemy(200, 500);
        enemy.setAttacking(true);
        for (int i = 0; i < 25; i++) {
            enemy.update(enemyTarget);
        }
        assertEquals(10, enemyTarget.getHealth());
        for (int i = 25; i < 41; i++) {
            enemy.update(enemyTarget);
        }
        assertEquals(9, enemyTarget.getHealth());
    }

    @Test
    void doesNotDamageEnemyOutsidePunchRange() {
        Player player = new Player(100, 500);
        Enemy enemy = new Enemy(400, 500);
        player.setAttacking(true);

        for (int i = 0; i < 41; i++) {
            player.updateGame(new Enemy[] { enemy });
        }

        assertEquals(2, enemy.getHealth());
    }
}

