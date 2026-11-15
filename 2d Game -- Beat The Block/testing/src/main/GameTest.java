package main;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.event.KeyEvent;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import utilz.SoundEffects;

class GameTest {
    @Test
    void startsOnTitleScreenAndEntersGameplayWithEnter() {
        Game game = GameTestSupport.newGame();

        assertEquals(GameMenuRenderer.Screen.TITLE, game.getScreen());
        game.handleKeyPressed(KeyEvent.VK_ENTER);
        assertEquals(GameMenuRenderer.Screen.PLAYING, game.getScreen());
    }

    @Test
    void opensAndClosesSettingsAndCredits() {
        Game game = GameTestSupport.newGame();

        game.handleMouseClick(1000, 529);
        assertEquals(GameMenuRenderer.Screen.SETTINGS, game.getScreen());
        game.handleKeyPressed(KeyEvent.VK_ESCAPE);
        assertEquals(GameMenuRenderer.Screen.TITLE, game.getScreen());

        game.handleMouseClick(1000, 619);
        assertEquals(GameMenuRenderer.Screen.CREDITS, game.getScreen());
        game.handleKeyPressed(KeyEvent.VK_ESCAPE);
        assertEquals(GameMenuRenderer.Screen.TITLE, game.getScreen());
    }

    @Test
    void routesMovementKeysToThePlayer() {
        Game game = GameTestSupport.newGame();

        game.handleKeyPressed(KeyEvent.VK_D);
        game.update();
        game.handleKeyReleased(KeyEvent.VK_D);
        game.update();

        assertEquals(153.0, game.getPlayer().getX());
    }

    @Test
    void updatesSfxVolumeWhenItsSliderIsDragged() {
        MusicPlayer silentMusic = new MusicPlayer(Game.class, "/missing-test-audio.wav", 75);
        AtomicInteger currentSfxVolume = new AtomicInteger();
        SoundEffects soundEffects = new SoundEffects() {
            @Override
            public void playPunch() {
            }

            @Override
            public void playHit() {
            }

            @Override
            public void setVolume(int volume) {
                currentSfxVolume.set(volume);
            }
        };
        Game game = new Game(silentMusic, soundEffects, false, false);
        game.handleMouseClick(1000, 529);

        game.handleMousePressed(1000, 410);
        assertEquals(50, currentSfxVolume.get());
        game.handleMouseDragged(1240);
        assertEquals(100, currentSfxVolume.get());
    }

    @Test
    void showsGameOverWhenAllLivesAreLostAndCanRestart() {
        Game game = GameTestSupport.newGame();
        game.handleKeyPressed(KeyEvent.VK_ENTER);
        for (int i = 0; i < 500; i++) {
            game.update();
        }

        for (int i = 0; i < 10; i++) {
            game.getPlayer().damaged();
        }
        game.update();

        assertEquals(GameMenuRenderer.Screen.GAME_OVER, game.getScreen());
        game.handleKeyPressed(KeyEvent.VK_ENTER);
        assertEquals(GameMenuRenderer.Screen.PLAYING, game.getScreen());
        assertEquals(10, game.getPlayer().getHealth());
    }
}

