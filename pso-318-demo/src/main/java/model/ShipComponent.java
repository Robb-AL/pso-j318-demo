package model;

import java.util.Objects;

public class ShipComponent extends Collectible {
    private final int cost;
    private final LevelModel levelModel;

    public ShipComponent(double x, double y, double width, double height, int cost, LevelModel levelModel) {
        super(x, y, width, height);
        if (cost < 0) {
            throw new IllegalArgumentException("Il costo del componente non può essere negativo.");
        }
        Objects.requireNonNull(levelModel, "Il LevelModel non può essere null.");
        this.cost = cost;
        this.levelModel = levelModel;
    }

    public int getCost() {
        return cost;
    }

    @Override
    public void onPlayerCollect(Player player) {
        if (!isCollected() && player != null && player.spendStarbits(cost)) {
            markCollected();
            if (levelModel != null) {
                levelModel.completeLevel();
            }
        }
    }
}

