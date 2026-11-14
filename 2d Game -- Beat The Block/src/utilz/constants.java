package src.utilz;

public final class Constants {
    private Constants() {
    }

    public static final class Directions {
        public static final int LEFT = 0;
        public static final int UP = 1;
        public static final int RIGHT = 2;
        public static final int DOWN = 3;

        private Directions() {
        }
    }

    public static final class PlayerAnimation {
        public static final int IDLE = 0;
        public static final int RUNNING = 1;
        public static final int ATTACK_1 = 2;

        private PlayerAnimation() {
        }

        public static int spriteAmount(int action) {
            switch (action) {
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

    public static final class EnemyAnimation {
        public static final int IDLE = 0;
        public static final int RUNNING = 1;
        public static final int ATTACK_1 = 2;

        private EnemyAnimation() {
        }

        public static int spriteAmount(int action) {
            switch (action) {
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
