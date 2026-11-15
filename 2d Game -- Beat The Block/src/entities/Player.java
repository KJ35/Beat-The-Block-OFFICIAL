package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.Objects;

import static utilz.Constants.PlayerAnimation.ATTACK_1;
import static utilz.Constants.PlayerAnimation.IDLE;
import static utilz.Constants.PlayerAnimation.RUNNING;

import utilz.Constants.PlayerAnimation;
import utilz.ImageLoader;
import utilz.SoundEffects;

public class Player extends Entity {
    private static final double START_X = 150;
    private static final double START_Y = 800;
    private static final int FRAME_WIDTH = 32;
    private static final int FRAME_HEIGHT = 32;
    private static final int RENDER_SIZE = 128;
    private static final double ATTACK_RANGE = RENDER_SIZE + 32;
    private static final double ATTACK_VERTICAL_RANGE = RENDER_SIZE / 2.0 + 16;
    private static final int ANIMATION_SPEED = 6;
    private static final double PLAYER_SPEED = 3;
    private static final double MIN_Y = 350;
    private static final double MAX_Y = 960 - RENDER_SIZE;
    private static final Enemy[] NO_ENEMIES = new Enemy[0];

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
    private boolean attackHitResolved;
    private SoundEffects soundEffects = SoundEffects.SILENT;

    public Player(double x, double y) {
        super(x, y);
        loadAnimations();
    }

    public void render(Graphics graphics) {
        drawSprite(graphics, animations[playerAction][animationIndex], RENDER_SIZE, RENDER_SIZE, facingLeft);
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
        updateGame(NO_ENEMIES);
    }

    public void updateGame(Enemy[] enemies) {
        updatePos();
        updateAnimationTick();
        setAnimation();
        resolveAttack(enemies);
    }

    public void beginEntrance() {
        resetDirBooleans();
        x = -RENDER_SIZE;
        y = START_Y;
        attacking = false;
        facingLeft = false;
        playerAction = IDLE;
        animationIndex = 0;
        animationTick = 0;
        attackHitResolved = false;
        right = true;
    }

    public boolean updateEntrance() {
        if (!right) {
            return false;
        }
        updatePos();
        updateAnimationTick();
        setAnimation();
        if (x >= START_X) {
            x = START_X;
            right = false;
            playerAction = IDLE;
            animationIndex = 0;
            animationTick = 0;
            return false;
        }
        return true;
    }

    private void resolveAttack(Enemy[] enemies) {
        if (attackHitResolved || playerAction != ATTACK_1
                || animationIndex + 1 != PlayerAnimation.spriteAmount(ATTACK_1)) {
            return;
        }
        attackHitResolved = true;
        for (Enemy enemy : enemies) {
            if (enemy.getHealth() > 0 && isEnemyInPunchRange(enemy) && enemy.damaged()) {
                soundEffects.playHit();
                break;
            }
        }
    }

    private boolean isEnemyInPunchRange(Enemy enemy) {
        double horizontalDistance = enemy.getX() - x;
        boolean enemyIsAhead = facingLeft ? horizontalDistance < 0 : horizontalDistance > 0;
        return enemyIsAhead
                && Math.abs(horizontalDistance) <= ATTACK_RANGE
                && Math.abs(enemy.getY() - y) <= ATTACK_VERTICAL_RANGE;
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
        if (attacking && !this.attacking) {
            soundEffects.playPunch();
            attackHitResolved = false;
        }
        this.attacking = attacking;
    }

    public void setSoundEffects(SoundEffects soundEffects) {
        this.soundEffects = Objects.requireNonNull(soundEffects);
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

    public void reset() {
        x = START_X;
        y = START_Y;
        health = 10;
        resetDirBooleans();
        attacking = false;
        facingLeft = false;
        playerAction = IDLE;
        animationIndex = 0;
        animationTick = 0;
        attackHitResolved = false;
    }

    public void damaged() {
        health--;
    }

}

