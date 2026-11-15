package utilz;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ConstantsTest {
    @Test
    void exposesDirectionAndAnimationValues() {
        assertEquals(0, Constants.Directions.LEFT);
        assertEquals(1, Constants.Directions.UP);
        assertEquals(2, Constants.Directions.RIGHT);
        assertEquals(3, Constants.Directions.DOWN);

        assertEquals(13, Constants.PlayerAnimation.spriteAmount(Constants.PlayerAnimation.IDLE));
        assertEquals(13, Constants.PlayerAnimation.spriteAmount(Constants.PlayerAnimation.RUNNING));
        assertEquals(5, Constants.PlayerAnimation.spriteAmount(Constants.PlayerAnimation.ATTACK_1));
        assertEquals(7, Constants.EnemyAnimation.spriteAmount(Constants.EnemyAnimation.IDLE));
        assertEquals(13, Constants.EnemyAnimation.spriteAmount(Constants.EnemyAnimation.RUNNING));
        assertEquals(5, Constants.EnemyAnimation.spriteAmount(Constants.EnemyAnimation.ATTACK_1));
    }
}

