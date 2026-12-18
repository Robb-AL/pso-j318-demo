package model;

public class Starbit extends Obstacle {
    private static final int CONTACT_DAMAGE = 1;
    private final double vx;
    private final double vy;
    private final double groundY;

    public Starbit(double x, double y, double width, double height,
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

    public double getGroundY() {
        return groundY;
    }

    // --- US-15: stub per la fase rossa ---
    public StarbitState getState() {
        return null;
    }

    public void setState(StarbitState state) {
    }

    public boolean isCollectible() {
        return false;
    }

    @Override
    public void update(double deltaTime) {
        if (deltaTime <= 0.0 || isRemoved() || getY() + getHeight() >= groundY) {
            return;
        }
        double nextX = getX() + vx * deltaTime;
        double nextY = getY() + vy * deltaTime;
        if (nextY + getHeight() >= groundY) {
            double ratio = (vy > 0.0) ? (groundY - getHeight() - getY()) / vy : 1.0;
            nextX = getX() + vx * ratio;
            nextY = groundY - getHeight();
        }
        setX(nextX);
        setY(nextY);
    }

    @Override
    public void onPlayerContact(Player player) {
        if (!isRemoved() && player != null) {
            player.takeDamage(CONTACT_DAMAGE);
            markRemoved();
        }
    }
}
