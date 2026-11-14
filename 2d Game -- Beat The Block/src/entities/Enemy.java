package src.entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import static src.utilz.Constants.EnemyAnimation.ATTACK_1;
import static src.utilz.Constants.EnemyAnimation.IDLE;
import static src.utilz.Constants.EnemyAnimation.RUNNING;

import src.utilz.Constants.EnemyAnimation;
import src.utilz.ImageLoader;

public class Enemy extends Entity {
    private static final int FRAME_WIDTH = 32;
    private static final int FRAME_HEIGHT = 32;
    private static final int RENDER_SIZE = 128;
    private static final int ANIMATION_SPEED = 10;
    private static final int MOVEMENT_STEP = 1;

    private final BufferedImage[][] animations = new BufferedImage[3][];
    private int animationIndex;
    private int animationTick;
    private int enemyAction = IDLE;
    private boolean attacking = false;
    private boolean isMoving;
    private boolean left;
    private boolean up;
    private boolean right;
    private boolean down;
    private double previousHitTime;
    private int health = 2;

    public Enemy(double x, double y) {
        super(x, y);
        loadAnimations();
        previousHitTime = currentTimeSeconds();
    }

    public void update() {
        updateAnimationTick();
        setAnimation();
        updatePos();
    }

    public void render(Graphics g, Player player) {
        drawSprite(g, animations[enemyAction][animationIndex], RENDER_SIZE, RENDER_SIZE,
                getX() <= player.getX());

        if (enemyAction == ATTACK_1 && animationIndex + 1 == EnemyAnimation.spriteAmount(ATTACK_1)) {
            double currentTime = currentTimeSeconds();
            if (currentTime - previousHitTime > 0.5) {
                previousHitTime = currentTime;
                hitPlayer(player);
            }
        }
    }

    private double currentTimeSeconds() {
        return System.currentTimeMillis() / 1000.0;
    }

    private void hitPlayer(Player player) {
        player.damaged();
    }

    public void damaged() {
        this.health--;
    }

    private void loadAnimations() {
        animations[IDLE] = ImageLoader.loadFrames(Enemy.class, "res/enemy 1 IDLE.png",
                EnemyAnimation.spriteAmount(IDLE), FRAME_WIDTH, FRAME_HEIGHT);
        animations[RUNNING] = ImageLoader.loadFrames(Enemy.class, "res/enemy 1 walking.png",
                EnemyAnimation.spriteAmount(RUNNING), FRAME_WIDTH, FRAME_HEIGHT);
        animations[ATTACK_1] = ImageLoader.loadFrames(Enemy.class, "res/enemy 1 punch.png",
                EnemyAnimation.spriteAmount(ATTACK_1), FRAME_WIDTH, FRAME_HEIGHT);
    }

    public void updatePos() {
        if (right) {
            x += MOVEMENT_STEP;
        } else if (left) {
            x -= MOVEMENT_STEP;
        }
        if (up) {
            y -= MOVEMENT_STEP;
        } else if (down) {
            y += MOVEMENT_STEP;
        }
    }

    private void setAnimation() {
        int previousAction = enemyAction;
        enemyAction = isMoving ? RUNNING : IDLE;
        if (attacking) {
            enemyAction = ATTACK_1;
        }
        if (previousAction != enemyAction) {
            animationTick = 0;
            animationIndex = 0;
        }
    }

    private void updateAnimationTick() {
        animationTick++;
        if (animationTick >= ANIMATION_SPEED) {
            animationTick = 0;
            animationIndex++;
            if (animationIndex >= EnemyAnimation.spriteAmount(enemyAction)) {
                animationIndex = 0;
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
        if (left) {
            this.isMoving = true;
        }
        this.left = left;
    }

    public void setUp(boolean up) {
        if (up) {
            this.isMoving = true;
        }
        this.up = up;
    }

    public void setRight(boolean right) {
        if (right) {
            this.isMoving = true;
        }
        this.right = right;
    }

    public void setDown(boolean down) {
        if (down) {
            this.isMoving = true;
        }
        this.down = down;
    }

    public void resetIsMoving() {
        this.isMoving = false;
    }

    public int getHealth() {
        return this.health;
    }
}
