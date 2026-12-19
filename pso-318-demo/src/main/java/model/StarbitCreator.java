package model;

public class StarbitCreator extends ObstacleCreator {
    private final double vx;
    private final double vy;
    private final double groundY;

    public StarbitCreator(double vx, double vy, double groundY) {
        this.vx = vx;
        this.vy = vy;
        this.groundY = groundY;
    }

    @Override
    protected Obstacle createObstacle(double x, double y, double width, double height) {
        return new Starbit(x, y, width, height, vx, vy, groundY);
    }
}
