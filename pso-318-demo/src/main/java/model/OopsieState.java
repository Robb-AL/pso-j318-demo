package model;

public class OopsieState implements GameState{
    public static final double DEFAULT_DURATION = 1.5;

    private final double duration;
    private double elapsed;

    public OopsieState() {
        this(DEFAULT_DURATION);
    }

    public OopsieState(double duration) {
        if (duration <= 0.0) {
            throw new IllegalArgumentException("La durata dell'animazione Ops! deve essere positiva.");
        }
        this.duration = duration;
    }

    @Override
    public void update(LevelModel model, double deltaTime) {
        if (model == null || deltaTime <= 0.0) {
            return;
        }
        elapsed += deltaTime;
        if (elapsed >= duration) {
            model.finishOopsieEvent();
        }
    }

    @Override
    public boolean isPaused() {
        return false;
    }
}
