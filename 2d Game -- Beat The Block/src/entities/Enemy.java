package src.entities;

import java.io.IOException;
import java.io.InputStream;

import static src.utilz.constants.EnemyOneConstants.*;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

public class Enemy extends Entity {
    private BufferedImage[][] animations;
    private int aniIndex = 0, aniTick = 0, aniSpeed = 10;
    private int EnemyAction = IDLE;
    private boolean attacking = false;
    private double enemySpeed = 3;
    private BufferedImage walkingPic, idlePic, punchPic;
    private boolean isMoving;
    private boolean left, up, right, down;
    private int directionCounter = 0;
    private int hitCounter = 0;
    private double prevHitTime = 0;
    private int health = 2;

    public Enemy(double x, double y) {
        super(x, y);
        loadAnimations();
        prevHitTime = System.currentTimeMillis()/1000.0;
    }

    public void update() {
        updateAnimationTick();
        setAnimation();
        updatePos();
    }
    public static BufferedImage flipHoriz(BufferedImage image) {
        BufferedImage newImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D gg = newImage.createGraphics();
        gg.drawImage(image, image.getHeight(), 0, -image.getWidth(), image.getHeight(), null);
        gg.dispose();
        return newImage;
    }

    public void render(Graphics g, Player player) {
        double currentTime = System.currentTimeMillis()/1000.0;
        // System.out.println(currentTime - prevHitTime);
        if(this.getX() - player.getX()  <= 0){
            g.drawImage(flipHoriz(animations[EnemyAction][aniIndex]), (int) x, (int) y, 2*64, 2*64, null);
        }else{
            g.drawImage(animations[EnemyAction][aniIndex], (int) x, (int) y, 2*64, 2*64, null);
        }
        
        if(EnemyAction == ATTACK_1 && aniIndex + 1 == GetSpriteAmount(ATTACK_1)){
            if(currentTime - prevHitTime > 0.5){
                prevHitTime = currentTime;
                // System.out.println("Succesful hit");
                this.HitPlayer(player);
            }
        }
        // System.out.println("EnemyAction: " + EnemyAction + " | aniIndex: " + aniIndex);
        // System.out.println("Sprite amount: " + GetSpriteAmount(EnemyAction));
    
    }

    private void HitPlayer(Player player) {
        player.damaged();
    }
    public void damaged(){
        this.health--;
    }

    private void loadAnimations() {
        this.animations = new BufferedImage[3][13];
        InputStream is = getClass().getResourceAsStream("res/enemy 1 IDLE.png");
        try {
            this.idlePic = ImageIO.read(is);
            for (int j = 0; j < GetSpriteAmount(IDLE); j++) {
            this.animations[0][j] = idlePic.getSubimage(j * 32, 0, 32, 32);
        }  
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        is = getClass().getResourceAsStream("res/enemy 1 walking.png");
        try {
            this.walkingPic = ImageIO.read(is);
            for (int j = 0; j < GetSpriteAmount(RUNNING); j++) {
            this.animations[1][j] = this.walkingPic.getSubimage(j * 32, 0, 32, 32);
        }  
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        is = getClass().getResourceAsStream("res/enemy 1 punch.png");
        try {
            this.punchPic = ImageIO.read(is);
            for (int j = 0; j < GetSpriteAmount(ATTACK_1); j++) {
            this.animations[2][j] = this.punchPic.getSubimage(j * 32, 0, 32, 32);
        }  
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

    public void updatePos() {
        if(this.right){
            x += 1;
        }else if(this.left){
            x -= 1;
        }
        if(this.up){
            y -= 1;
        }else if(this.down){
            y += 1;
        }
    }

    private void setAnimation() {
        int startAni = EnemyAction;

        if (isMoving) {
            EnemyAction = RUNNING;
        } else {
            EnemyAction = IDLE;
        }
        if (attacking) {
            EnemyAction = ATTACK_1;
        }
        if (startAni != EnemyAction) {
            aniTick = 0;
            aniIndex = 0;
        }
        // System.out.println("EnemyAction = " + EnemyAction);
    }

    private void updateAnimationTick() {
        this.aniTick++;
        if (this.aniTick >= this.aniSpeed) {
            this.aniTick = 0;
            this.aniIndex++;
            if (this.aniIndex >= GetSpriteAmount(EnemyAction)) {
                this.aniIndex = 0;
                attacking = false;
            }
        }
    }



    public void setAttacking(boolean attacking) {
        this.attacking = attacking;

    }
    public void resetDirBooleans() {
        left = false;
        right = false;
        up = false;
        down = false;
    }
    public void setLeft(boolean left) {
        if(left){
            this.isMoving = true;
        }
        this.left = left;
    }

    public void setUp(boolean up) {
        if(up){
            this.isMoving = true;
        }
        this.up = up;
    }
  

    public void setRight(boolean right) {
        if(right){
            this.isMoving = true;
        }
        this.right = right;
    }

    public void setDown(boolean down) {
        if(down){
            this.isMoving = true;
        }
        this.down = down;
    }
    public void resetIsMoving(){
        this.isMoving = false;
    }

    public int getHealth(){
        return this.health;
    }
}
