package model;

/** Prompt di salvataggio (US-25): il gioco resta fermo finché il giocatore non risponde. */
public class SavePromptState implements GameState {

    @Override
    public void update(LevelModel model, double deltaTime) {
        // Nessun timer: si esce solo con LevelModel.answerSavePrompt()
    }

    @Override
    public boolean isPaused() {
        return false;
    }
}
