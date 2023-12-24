package src.utilz;

public class constants {
    public static class Directions{
        public static final int LEFT = 0;
        public static final int UP = 1;
        public static final int RIGHT = 2;
        public static final int DOWN = 3;
        
    }
    public static class PlayerConstants{
        public static final int IDLE = 0;
        public static final int RUNNING = 1;
        public static final int ATTACK_1 = 2;

        public static int GetSpriteAmount(int player_action){
            switch(player_action){
                case RUNNING:
                case IDLE:
                    return 13;
                case ATTACK_1:
                    return 5;
                default:
                    return 1;
            }
        }
    }
    public static class EnemyOneConstants{
        public static final int IDLE = 0;
        public static final int RUNNING = 1;
        public static final int ATTACK_1 = 2;

        public static int GetSpriteAmount(int player_action){
            switch(player_action){
                case RUNNING:
                    return 13;
                case IDLE:
                    return 7;
                case ATTACK_1:
                    return 5;
                default:
                    return 1;
            }
        }
    }
}
