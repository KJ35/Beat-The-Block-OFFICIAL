package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.Objects;

import static utilz.Constants.EnemyAnimation.ATTACK_1;
import static utilz.Constants.EnemyAnimation.IDLE;
import static utilz.Constants.EnemyAnimation.RUNNING;

import utilz.Constants.EnemyAnimation;
import utilz.ImageLoader;
import utilz.SoundEffects;

public class Enemy extends Entity {
    private static final int FRAME_WIDTH = 32;
    private static final int FRAME_HEIGHT = 32;
    private static final int RENDER_SIZE = 128;
    private static final int ANIMATION_SPEED = 10;
    private static final int MOVEMENT_STEP = 1;
    private static final double ENTRANCE_SPEED = 6;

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
    private boolean entering;
    private double entranceTargetX;
    private int health = 2;
    private SoundEffects soundEffects = SoundEffects.SILENT;
    private boolean attackHitResolved;

    public Enemy(double x, double y) {
        super(x, y);
        loadAnimations();
    }

    public void update() {
        update(null);
    }

    public void update(Player player) {
        if (entering) {
            updateAnimationTick();
            x -= ENTRANCE_SPEED;
            if (x <= entranceTargetX) {
                x = entranceTargetX;
                entering = false;
                left = false;
                isMoving = false;
                enemyAction = IDLE;
                animationIndex = 0;
                animationTick = 0;
            }
            return;
        }
        updateAnimationTick();
        setAnimation();
        updatePos();
        if (player != null) {
            resolveAttack(player);
        }
    }

    private void hitPlayer(Player player) {
        if (player.getHealth() > 0) {
            player.damaged();
            soundEffects.playHit();
        }
    }

    private void resolveAttack(Player player) {
        if (!attackHitResolved && player.getHealth() > 0 && enemyAction == ATTACK_1
                && animationIndex + 1 == EnemyAnimation.spriteAmount(ATTACK_1)) {
            attackHitResolved = true;
            hitPlayer(player);
        }
    }

    public void beginEntrance(double startX, double targetX) {
        x = startX;
        entranceTargetX = targetX;
        entering = true;
        attacking = false;
        attackHitResolved = false;
        resetDirBooleans();
        left = true;
        isMoving = true;
        enemyAction = RUNNING;
        animationIndex = 0;
        animationTick = 0;
    }

    public boolean isEntering() {
        return entering;
    }

    public void render(Graphics g, Player player) {
        drawSprite(g, animations[enemyAction][animationIndex], RENDER_SIZE, RENDER_SIZE,
                getX() <= player.getX());
    }

    public boolean damaged() {
        if (health <= 0) {
            return false;
        }
        health--;
        return true;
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
        if (attacking && !this.attacking) {
            soundEffects.playPunch();
            attackHitResolved = false;
        }
        this.attacking = attacking;
    }

    public void setSoundEffects(SoundEffects soundEffects) {
        this.soundEffects = Objects.requireNonNull(soundEffects);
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

