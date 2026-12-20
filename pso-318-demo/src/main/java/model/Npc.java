package model;

public class Npc {
    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private int componentCost;

    public Npc(double x, double y, double width, double height, int componentCost) {
        if (componentCost < 0) {
            throw new IllegalArgumentException("Il costo del componente non può essere negativo.");
        }
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.componentCost = componentCost;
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

    public int getComponentCost() {
        return componentCost;
    }

    public void setComponentCost(int componentCost) {
        if (componentCost < 0) {
            throw new IllegalArgumentException("Il costo del componente non può essere negativo.");
        }
        this.componentCost = componentCost;
    }

    public String getDialogue() {
        return "Costo componente: " + componentCost + " frammenti";
    }
}
