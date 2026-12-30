package model;

public class LevelCompletedState implements GameState {

    public LevelCompletedState(double duration) {
    }

    @Override
    public void update(LevelModel model, double deltaTime) {
        // US-25: da implementare nella fase verde
    }

    @Override
    public boolean isPaused() {
        return false;
    }

    public double getRemainingTime() {
        return 0.0;
    }
}
