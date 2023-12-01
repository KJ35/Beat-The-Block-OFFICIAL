package src.entities;

import java.io.IOException;
import java.io.InputStream;

import static src.utilz.constants.PlayerConstants.ATTACK_1;
import static src.utilz.constants.PlayerConstants.GetSpriteAmount;
import static src.utilz.constants.PlayerConstants.IDLE;
import static src.utilz.constants.PlayerConstants.RUNNING;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

public class Player extends Entity {
    private BufferedImage[][] animations;
    private int aniIndex = 0, aniTick = 0, aniSpeed = 10;
    private int playerAction = IDLE;
    private boolean left, up, right, down;
    private boolean attacking = false;
    private double playerSpeed = 3;
    private BufferedImage runPic, idlePic, punchPic;

    public Player(double x, double y) {
        super(x, y);
        loadAnimations();
    }

    public void update() {
        updateAnimationTick();
        setAnimation();
        updatePos();
    }

    public void render(Graphics g) {
        g.drawImage(animations[playerAction][aniIndex], (int) x, (int) y, 2*64, 2*64, null);
        System.out.println("playerAction: " + playerAction + " | aniIndex: " + aniIndex);
    }

    private void loadAnimations() {
        InputStream is = getClass().getResourceAsStream("res/KJ_IDLE.png");
        try {
            this.idlePic = ImageIO.read(is);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        is = getClass().getResourceAsStream("res/KJ_RUN.png");
        try {
            this.runPic = ImageIO.read(is);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        is = getClass().getResourceAsStream("res/KJ_LEFT_PUNCH.png");
        try {
            this.punchPic = ImageIO.read(is);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                is.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        this.animations = new BufferedImage[3][13];
            for (int j = 0; j < animations.length; j++) {
                for (int i = 0; i < this.animations[j].length; i++) {
                    if (j == 0) {
                        this.animations[j][i] = idlePic.getSubimage(i * 32, 0, 32, 32);
                    }
                    if(j == 1){
                    this.animations[j][i] = runPic.getSubimage(i*32, 0, 32, 32);
                    }
                    if(j == 2 && i < 5){
                    this.animations[j][i] = punchPic.getSubimage(i*32, 0, 32, 32);
                    }
                }
            }
    }

    private void updatePos() {
        
        if (left && !right) {
            x -= playerSpeed;
        } else if (!left && right) {
            x += playerSpeed;
        }

        if (up && !down && y > 350) {
            System.out.println("y = " + y);
            y -= playerSpeed;
        } else if (!up && down) {
            y += playerSpeed;
        }
    }

    private boolean isMoving() {
        if (left || right || up || down) {
            return true;
        }
        return false;
    }

    public void updateGame() {
        updatePos();
        updateAnimationTick();
        setAnimation();

    }

    private void setAnimation() {
        int startAni = playerAction;

        if (isMoving()) {
            playerAction = RUNNING;
        } else {
            playerAction = IDLE;
        }
        if (attacking) {
            playerAction = ATTACK_1;
        }
        if (startAni != playerAction) {
            aniTick = 0;
            aniIndex = 0;
        }
    }

    private void updateAnimationTick() {
        this.aniTick++;
        if (this.aniTick >= this.aniSpeed) {
            this.aniTick = 0;
            this.aniIndex++;
            if (this.aniIndex >= GetSpriteAmount(playerAction)) {
                this.aniIndex = 0;
                attacking = false;
            }
        }
    }

    public void resetDirBooleans() {
        left = false;
        right = false;
        up = false;
        down = false;
    }

    public void setAttacking(boolean attacking) {
        this.attacking = attacking;

    }

    public boolean isLeft() {
        return left;
    }

    public void setLeft(boolean left) {
        this.left = left;
    }

    public boolean isUp() {
        return up;
    }

    public void setUp(boolean up) {
        this.up = up;
    }

    public boolean isRight() {
        return right;
    }

    public void setRight(boolean right) {
        this.right = right;
    }

    public boolean isDown() {
        return down;
    }

    public void setDown(boolean down) {
        this.down = down;
    }

}
