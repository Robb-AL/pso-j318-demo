package model;

/** Titoli di coda dopo l'ultimo livello (US-26): allo scadere del timer si torna al menu principale. */
public class CreditsState extends TimedState {

    public CreditsState(double duration) {
        super(duration);
    }

    @Override
    protected void onTimeExpired(LevelModel model) {
        model.finishCredits();
    }
}
