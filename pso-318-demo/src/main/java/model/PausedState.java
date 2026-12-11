package model;

public class PausedState implements GameState {

    @Override
    public void update(LevelModel model, double deltaTime) {
        // In pausa il flusso di gioco, il giocatore, i timer e le entità sono bloccati
    }

    @Override
    public boolean isPaused() {
        return true;
    }
}
