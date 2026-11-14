package src.entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import static src.utilz.Constants.PlayerAnimation.ATTACK_1;
import static src.utilz.Constants.PlayerAnimation.IDLE;
import static src.utilz.Constants.PlayerAnimation.RUNNING;

import src.utilz.Constants.PlayerAnimation;
import src.utilz.ImageLoader;

public class Player extends Entity {
    private static final int FRAME_WIDTH = 32;
    private static final int FRAME_HEIGHT = 32;
    private static final int RENDER_SIZE = 128;
    private static final int ANIMATION_SPEED = 10;
    private static final double PLAYER_SPEED = 3;
    private static final double MIN_Y = 350;
    private static final double MAX_Y = 960 - RENDER_SIZE;

    private final BufferedImage[][] animations = new BufferedImage[3][];
    private int animationIndex;
    private int animationTick;
    private int playerAction = IDLE;
    private volatile boolean left;
    private volatile boolean up;
    private volatile boolean right;
    private volatile boolean down;
    private volatile boolean attacking;
    private boolean facingLeft;
    private int health = 10;
    private double previousHitTime;

    public Player(double x, double y) {
        super(x, y);
        loadAnimations();
        previousHitTime = currentTimeSeconds();
    }

    public void render(Graphics graphics, Enemy[] enemies) {
        drawSprite(graphics, animations[playerAction][animationIndex], RENDER_SIZE, RENDER_SIZE, facingLeft);

        if (playerAction == ATTACK_1
                && animationIndex + 1 == PlayerAnimation.spriteAmount(ATTACK_1)) {
            double currentTime = currentTimeSeconds();
            for (Enemy enemy : enemies) {
                if (currentTime - previousHitTime > 0.5) {
                    previousHitTime = currentTime;
                    enemy.damaged();
                }
            }
        }
    }

    private double currentTimeSeconds() {
        return System.currentTimeMillis() / 1000.0;
    }

    private void loadAnimations() {
        animations[IDLE] = ImageLoader.loadFrames(Player.class, "res/KJ_IDLE.png",
                PlayerAnimation.spriteAmount(IDLE), FRAME_WIDTH, FRAME_HEIGHT);
        animations[RUNNING] = ImageLoader.loadFrames(Player.class, "res/KJ_RUN.png",
                PlayerAnimation.spriteAmount(RUNNING), FRAME_WIDTH, FRAME_HEIGHT);
        animations[ATTACK_1] = ImageLoader.loadFrames(Player.class, "res/KJ_LEFT_PUNCH.png",
                PlayerAnimation.spriteAmount(ATTACK_1), FRAME_WIDTH, FRAME_HEIGHT);
    }

    private void updatePos() {
        if (left && !right) {
            facingLeft = true;
            x -= PLAYER_SPEED;
        } else if (!left && right) {
            facingLeft = false;
            x += PLAYER_SPEED;
        }

        if (up && !down && y > MIN_Y) {
            y -= PLAYER_SPEED;
        } else if (!up && down && y < MAX_Y) {
            y += PLAYER_SPEED;
        }
    }

    private boolean isMoving() {
        return left || right || up || down;
    }

    public void updateGame() {
        updatePos();
        updateAnimationTick();
        setAnimation();

    }

    private void setAnimation() {
        int previousAction = playerAction;
        playerAction = isMoving() ? RUNNING : IDLE;
        if (attacking) {
            playerAction = ATTACK_1;
        }
        if (previousAction != playerAction) {
            animationTick = 0;
            animationIndex = 0;
        }
    }

    private void updateAnimationTick() {
        animationTick++;
        if (animationTick >= ANIMATION_SPEED) {
            animationTick = 0;
            animationIndex++;
            if (animationIndex >= PlayerAnimation.spriteAmount(playerAction)) {
                animationIndex = 0;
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

    public int getHealth() {
        return health;
    }

    public void damaged() {
        health--;
    }

}
