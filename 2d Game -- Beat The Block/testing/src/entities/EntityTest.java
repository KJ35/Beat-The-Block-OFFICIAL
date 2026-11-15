package entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.Test;

class EntityTest {
    @Test
    void exposesPositionAndDrawsSpriteAtEntityCoordinates() {
        TestEntity entity = new TestEntity(3, 4);
        BufferedImage canvas = new BufferedImage(12, 12, BufferedImage.TYPE_INT_ARGB);
        BufferedImage sprite = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D spriteGraphics = sprite.createGraphics();
        spriteGraphics.setColor(Color.RED);
        spriteGraphics.fillRect(0, 0, 2, 2);
        spriteGraphics.dispose();

        Graphics2D graphics = canvas.createGraphics();
        entity.draw(graphics, sprite, false);
        graphics.dispose();

        assertEquals(3.0, entity.getX());
        assertEquals(4.0, entity.getY());
        assertEquals(Color.RED.getRGB(), canvas.getRGB(3, 4));
        assertEquals(0, canvas.getRGB(2, 4));
    }

    private static final class TestEntity extends Entity {
        private TestEntity(double x, double y) {
            super(x, y);
        }

        private void draw(Graphics2D graphics, BufferedImage sprite, boolean flipped) {
            drawSprite(graphics, sprite, 2, 2, flipped);
        }
    }
}

