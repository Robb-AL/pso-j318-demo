package model;

public class PlayingState implements GameState {

    @Override
    public void update(LevelModel model, double deltaTime) {
        model.updatePlaying(deltaTime);
    }

    @Override
    public boolean isPaused() {
        return false;
    }
}
