package model;

public class OopsState implements GameState {
    private double remainingTime;

    public OopsState(double duration) {
        this.remainingTime = Math.max(0.0, duration);
    }

    @Override
    public void update(LevelModel model, double deltaTime) {
        if (deltaTime <= 0.0) {
            return;
        }
        remainingTime = Math.max(0.0, remainingTime - deltaTime);
        if (remainingTime == 0.0) {
            model.finishOops();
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
