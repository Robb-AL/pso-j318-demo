package model;

public class StarFragment extends Obstacle {
    private final double vx;
    private final double vy;
    private final double groundY;

    public StarFragment(double x, double y, double width, double height,
                        double vx, double vy, double groundY) {
        super(x, y, width, height);
        this.vx = vx;
        this.vy = vy;
        this.groundY = groundY;
    }

    public double getVx() {
        return vx;
    }

    public double getVy() {
        return vy;
    }

    @Override
    public void update(double deltaTime) {
        // Fase rossa (TDD)
    }

    @Override
    public void onPlayerContact(Player player) {
        // Fase rossa (TDD)
    }
}
