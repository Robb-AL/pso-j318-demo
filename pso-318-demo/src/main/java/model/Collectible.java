package model;

public abstract class Collectible {
    private double x;
    private double y;
    private final double width;
    private final double height;
    private boolean collected = false;

    protected Collectible(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public abstract void onPlayerCollect(Player player);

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

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public boolean isCollected() {
        return collected;
    }

    protected void markCollected() {
        this.collected = true;
    }
}

