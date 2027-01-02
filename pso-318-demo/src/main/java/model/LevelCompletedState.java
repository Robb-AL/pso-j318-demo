package model;

/** Schermata di congratulazioni a fine livello (US-25): allo scadere del timer si passa al prompt di salvataggio. */
public class LevelCompletedState extends TimedState {

    public LevelCompletedState(double duration) {
        super(duration);
    }

    @Override
    protected void onTimeExpired(LevelModel model) {
        model.finishLevelCompleted();
    }
}
