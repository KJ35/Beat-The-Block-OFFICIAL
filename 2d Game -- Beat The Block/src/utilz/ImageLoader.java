package src.utilz;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

public final class ImageLoader {
    private ImageLoader() {
    }

    public static BufferedImage load(Class<?> owner, String resourcePath) {
        try (InputStream stream = owner.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Missing image resource: " + resourcePath);
            }
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new IllegalStateException("Unsupported image resource: " + resourcePath);
            }
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load image resource: " + resourcePath, e);
        }
    }

    public static BufferedImage[] loadFrames(Class<?> owner, String resourcePath,
            int frameCount, int frameWidth, int frameHeight) {
        if (frameCount <= 0 || frameWidth <= 0 || frameHeight <= 0) {
            throw new IllegalArgumentException("Sprite frame dimensions must be positive.");
        }
        BufferedImage sheet = load(owner, resourcePath);
        if (sheet.getWidth() < frameCount * frameWidth || sheet.getHeight() < frameHeight) {
            throw new IllegalStateException("Sprite sheet is too small for " + frameCount
                    + " frames: " + resourcePath);
        }
        BufferedImage[] frames = new BufferedImage[frameCount];
        for (int i = 0; i < frameCount; i++) {
            frames[i] = sheet.getSubimage(i * frameWidth, 0, frameWidth, frameHeight);
        }
        return frames;
    }
}
