package model;

public interface GameState {
    void update(LevelModel model, double deltaTime);
    boolean isPaused();
}
