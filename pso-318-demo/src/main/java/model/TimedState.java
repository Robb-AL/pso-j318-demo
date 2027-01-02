package model;

/**
 * Stato del gioco che dura un tempo prefissato (US-26).
 * Il conto alla rovescia è uguale per tutti: le sottoclassi dicono solo cosa succede alla fine (Template Method).
 */
public abstract class TimedState implements GameState {
    private final double duration;
    private double remainingTime;

    protected TimedState(double duration) {
        this.duration = Math.max(0.0, duration);
        this.remainingTime = this.duration;
    }

    @Override
    public final void update(LevelModel model, double deltaTime) {
        // Movimento e fisica di gioco sono fermi: avanza solo il timer
        if (deltaTime <= 0.0) {
            return;
        }
        remainingTime = Math.max(0.0, remainingTime - deltaTime);
        if (remainingTime == 0.0) {
            onTimeExpired(model);
        } else {
            model.notifyListeners();  // così le schermate possono animarsi mentre il tempo passa
        }
    }

    /** Cosa succede allo scadere del timer. */
    protected abstract void onTimeExpired(LevelModel model);

    @Override
    public boolean isPaused() {
        return false;
    }

    public double getRemainingTime() {
        return remainingTime;
    }

    /** Parte di tempo già trascorsa, da 0 (inizio) a 1 (fine). */
    public double getProgress() {
        return duration == 0.0 ? 1.0 : 1.0 - remainingTime / duration;
    }
}
