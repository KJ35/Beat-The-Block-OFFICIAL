package src.levels;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import src.entities.Enemy;
import src.entities.Player;

public class Lvl {
    private double x, y;
    private BufferedImage blockBackground, blackbottom, heartImage;
    private Player player;
    private int startX = 0;
    public Enemy[] enemy = new Enemy[1];

    public Lvl(Player player) {
        this.player = player;
        this.x = 0;
        this.y = 0;
        loadEnemies();

    }

    public void render(Graphics g) {
        loadLevel();
        // updateScreen();
        for (int i = 0; i < 2; i++) {
            g.drawImage(this.blockBackground, i * 1000 + (int) x, 0, 1000, 1000, null);
            g.drawImage(blackbottom, i * 1000, 960, 1000, 1000, null);
        }
        for(int i = 0; i < enemy.length; i++){
            if(enemy[i].getHealth() > 0){
                enemy[i].render(g, player);
            }
        }
        for(int i = 0; i < player.getHealth(); i++){
            g.drawImage(heartImage, 20 + (i*64), 980, 64, 64, null);
        }
        player.render(g, enemy);

    }

    public void update() {
        player.updateGame();

        updateEnemies();
    }

    public void loadEnemies() {
        this.enemy[0] = new Enemy(1600, 500);
        // this.enemy[1] = new Enemy(1200, 600);
        // System.out.println(enemies);
    }

    public void loadLevel() {
        InputStream is = getClass().getResourceAsStream("res/blockBackground.png");
        try {
            this.blockBackground = ImageIO.read(is);
            // System.out.println("Got photo");

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        is = getClass().getResourceAsStream("res/blackBottom.png");
        try {
            this.blackbottom = ImageIO.read(is);
            // System.out.println("Got photo");

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        is = getClass().getResourceAsStream("res/heart.png");
        try {
            this.heartImage = ImageIO.read(is);
            // System.out.println("Got photo");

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

    private void moveEnemies() {
        for(int i = 0; i < this.enemy.length; i++){
        this.enemy[i].resetDirBooleans();
        double distanceX = this.enemy[i].getX() - this.player.getX();
        double distanceY = this.enemy[i].getY() - this.player.getY();

        if (distanceX < 400 && distanceX > 80) {
            // System.out.println("Moving");
            enemy[i].setLeft(true);
            if (distanceY < 400 && distanceY > 0) {
                enemy[i].setUp(true);
            } else if (distanceY > -400 && distanceY < 0) {
                this.enemy[i].setDown(true);
            }
        } else if (distanceX > -400 && distanceX < -80) {
            // System.out.println("Moving");
            this.enemy[i].setRight(true);
            if (distanceY < 400 && distanceY > 0) {
                enemy[i].setUp(true);
            } else if (distanceY > -400 && distanceY < 0) {
                this.enemy[i].setDown(true);
            }
        }else{
            // System.out.println("Not Moving");
            this.enemy[i].resetIsMoving();
        }
    }
    }
    public void updateAttackStatus(){
        for(int i = 0; i < enemy.length; i++){
            if(this.enemy[i].getX() - this.player.getX()  <= 80 && this.enemy[i].getX() - this.player.getX() >= -80){
            this.enemy[i].setAttacking(true);
        }else{
            this.enemy[i].setAttacking(false);
        }
        }
        
    }
    public void updateEnemies() {
        moveEnemies();
        updateAttackStatus();
        for(int i = 0; i < enemy.length; i++){
            enemy[i].update();
        }

    }

}
