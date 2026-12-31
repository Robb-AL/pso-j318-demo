package model;

/** Titoli di coda (US-26). */
public class CreditsState implements GameState {

    public CreditsState(double duration) {
    }

    @Override
    public void update(LevelModel model, double deltaTime) {
        // US-26: da implementare nella fase verde
    }

    @Override
    public boolean isPaused() {
        return true;
    }

    public double getRemainingTime() {
        return 0.0;
    }
}