package model;

/** Titoli di coda dopo l'ultimo livello (US-26): allo scadere del timer si torna al menu principale. */
public class CreditsState implements GameState {
    private double remainingTime;

    public CreditsState(double duration) {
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
            model.finishCredits();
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