package main;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

class MainTest {
    @Test
    void schedulesStartupOnTheSwingEventDispatchThread() throws InterruptedException {
        CountDownLatch launched = new CountDownLatch(1);
        AtomicBoolean ranOnEventDispatchThread = new AtomicBoolean();

        Main.launchGame(() -> {
            ranOnEventDispatchThread.set(SwingUtilities.isEventDispatchThread());
            launched.countDown();
        });

        assertTrue(launched.await(5, TimeUnit.SECONDS));
        assertTrue(ranOnEventDispatchThread.get());
    }
}

