package model;

public abstract class TerrainSurface implements TerrainComponent {

    protected double x;
    protected double y;
    protected double width;
    protected double height;

    public TerrainSurface(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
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
}
