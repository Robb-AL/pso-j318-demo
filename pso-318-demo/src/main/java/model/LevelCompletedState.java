package model;

/** Schermata di congratulazioni a fine livello (US-25): allo scadere del timer si passa al prompt di salvataggio. */
public class LevelCompletedState implements GameState {
    private double remainingTime;

    public LevelCompletedState(double duration) {
        this.remainingTime = Math.max(0.0, duration);
    }

    @Override
    public void update(LevelModel model, double deltaTime) {
        // Movimento e fisica di gioco sono fermi: avanza solo il timer
        if (deltaTime <= 0.0) {
            return;
        }
        remainingTime = Math.max(0.0, remainingTime - deltaTime);
        if (remainingTime == 0.0) {
            model.finishLevelCompleted();
        }
    }

    @Override
    public boolean isPaused() {
        return false;
    }

    public double getRemainingTime() {
        return remainingTime;
    }
}
