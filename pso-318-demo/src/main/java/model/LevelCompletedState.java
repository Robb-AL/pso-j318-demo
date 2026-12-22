package model;

public class LevelCompletedState implements GameState {

    @Override
    public void update(LevelModel model, double deltaTime) {
        // Routine di livello completato avviata: movimento e fisica di gioco si fermano
    }

    @Override
    public boolean isPaused() {
        return false;
    }
}

