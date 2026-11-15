package main;

import javax.swing.SwingUtilities;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        launchGame(Game::new);
    }

    static void launchGame(Runnable launchAction) {
        SwingUtilities.invokeLater(launchAction);
    }
}

