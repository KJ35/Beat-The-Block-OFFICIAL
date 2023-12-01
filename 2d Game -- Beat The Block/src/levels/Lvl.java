package src.levels;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

public class Lvl {
    private double x,y;
    private BufferedImage blockBackground;
    public Lvl(){
        this.x = 0;
        this.y = 0;
    }
    public void render(Graphics g){
        loadLevel();
        g.drawImage(this.blockBackground,0, 0, 1000, 1000, null);
    }
    public void loadLevel(){
        InputStream is = getClass().getResourceAsStream("res/blockBackground.png");
        try {
            this.blockBackground = ImageIO.read(is);
                    System.out.println("Got photo");

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
