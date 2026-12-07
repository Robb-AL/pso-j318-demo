package model;

public class GeyserCreator extends ObstacleCreator {
    private final double activeDuration;
    private final double inactiveDuration;
    private final boolean initiallyActive;

    public GeyserCreator(double activeDuration, double inactiveDuration, boolean initiallyActive) {
        this.activeDuration = activeDuration;
        this.inactiveDuration = inactiveDuration;
        this.initiallyActive = initiallyActive;
    }

    @Override
    protected Obstacle createObstacle(double x, double y, double width, double height) {
        return new Geyser(x, y, width, height, activeDuration, inactiveDuration, initiallyActive);
    }
}
