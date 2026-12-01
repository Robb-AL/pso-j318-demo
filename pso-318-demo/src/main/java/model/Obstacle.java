package model;

public abstract class Obstacle {
    protected Obstacle(double x, double y, double width, double height) {
        // TODO: implementare in fase verde
    }

    public double getX() { return 0.0; }
    public double getY() { return 0.0; }
    public double getWidth() { return 0.0; }
    public double getHeight() { return 0.0; }

    public boolean intersects(Player player) {
        return false; // Stub TDD Red
    }

    public abstract void onPlayerContact(Player player);
}