package model;

public abstract class Obstacle {
    private double x;
    private double y;
    private final double width;
    private final double height;
    private boolean removed = false;

    protected Obstacle(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public abstract void onPlayerContact(Player player);

    public void update(double deltaTime) {
    }

    public boolean intersects(Player player) {
        if (player == null) {
            return false;
        }
        return player.getX() < this.x + this.width
                && player.getX() + player.getWidth() > this.x
                && player.getY() < this.y + this.height
                && player.getY() + player.getHeight() > this.y;
    }

    public double getX() {
        return x;
    }

    protected void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    protected void setY(double y) {
        this.y = y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public boolean isRemoved() {
        return removed;
    }

    protected void markRemoved() {
        this.removed = true;
    }
}