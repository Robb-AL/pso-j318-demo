package model;

public class StarFragmentCreator extends ObstacleCreator {
    private final double vx;
    private final double vy;
    private final double groundY;

    public StarFragmentCreator(double vx, double vy, double groundY) {
        this.vx = vx;
        this.vy = vy;
        this.groundY = groundY;
    }

    @Override
    protected Obstacle createObstacle(double x, double y, double width, double height) {
        return new StarFragment(x, y, width, height, vx, vy, groundY);
    }
}
