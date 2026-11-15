package utilz;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

import entities.Player;

class ImageLoaderTest {
    @Test
    void loadsImageAndExtractsFrames() {
        BufferedImage image = ImageLoader.load(Player.class, "res/KJ_IDLE.png");
        BufferedImage[] frames = ImageLoader.loadFrames(Player.class, "res/KJ_IDLE.png", 13, 32, 32);

        assertTrue(image.getWidth() >= 13 * 32);
        assertEquals(13, frames.length);
        assertEquals(32, frames[0].getWidth());
        assertEquals(32, frames[0].getHeight());
    }

    @Test
    void rejectsMissingImagesInvalidFrameSizesAndTooSmallSheets() {
        assertThrows(IllegalStateException.class, () -> ImageLoader.load(Player.class, "res/no-image.png"));
        assertThrows(IllegalArgumentException.class,
                () -> ImageLoader.loadFrames(Player.class, "res/KJ_IDLE.png", 0, 32, 32));
        assertThrows(IllegalStateException.class,
                () -> ImageLoader.loadFrames(Player.class, "res/KJ_IDLE.png", 100, 32, 32));
    }
}

