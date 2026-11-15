package utilz;

public interface SoundEffects {
    SoundEffects SILENT = new SoundEffects() {
        @Override
        public void playPunch() {
        }

        @Override
        public void playHit() {
        }
    };

    void playPunch();

    void playHit();

    default void setVolume(int volume) {
    }
}
