package model;

public class Npc {
    private static final String DIALOGUE_TEMPLATE = "Portami %d frammenti per il componente!";
    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private int componentCost;
    private boolean componentSpawned = false;

    public Npc(double x, double y, double width, double height, int componentCost) {
        if (width <= 0.0 || height <= 0.0) {
            throw new IllegalArgumentException("Le dimensioni dell'NPC devono essere positive.");
        }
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
        if (componentSpawned) {
            return "Ecco il componente! Prendilo per riparare la nave!";
        }
        return String.format(DIALOGUE_TEMPLATE, componentCost);
    }
    public boolean isComponentSpawned() {
        return componentSpawned;
    }

    public void setComponentSpawned(boolean componentSpawned) {
        this.componentSpawned = componentSpawned;
    }

    public void markComponentSpawned() {
        this.componentSpawned = true;
    }

    public boolean isPlayerNear(Player player, double range) {
        if (player == null) {
            return false;
        }
        double npcCenterX = x + width / 2.0;
        double playerCenterX = player.getX() + player.getWidth() / 2.0;
        return Math.abs(npcCenterX - playerCenterX) <= range;
    }
}
