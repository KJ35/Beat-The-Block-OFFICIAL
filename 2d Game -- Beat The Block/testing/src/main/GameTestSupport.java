package main;

import utilz.SoundEffects;

final class GameTestSupport {
    private GameTestSupport() {
    }

    static Game newGame() {
        MusicPlayer silentMusic = new MusicPlayer(Game.class, "/missing-test-audio.wav", 75);
        return new Game(silentMusic, SoundEffects.SILENT, false, false);
    }
}

