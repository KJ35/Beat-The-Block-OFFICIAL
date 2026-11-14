package src.entities;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public abstract class Entity {
    protected double x;
    protected double y;

    protected Entity(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    protected void drawSprite(Graphics graphics, BufferedImage image, int width, int height, boolean flipped) {
        Graphics2D spriteGraphics = (Graphics2D) graphics.create();
        if (flipped) {
            spriteGraphics.translate((int) x + width, (int) y);
            spriteGraphics.scale(-1, 1);
            spriteGraphics.drawImage(image, 0, 0, width, height, null);
        } else {
            spriteGraphics.drawImage(image, (int) x, (int) y, width, height, null);
        }
        spriteGraphics.dispose();
    }
}
