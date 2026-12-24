package model;

import java.util.Objects;

public class ShipComponentCreator extends CollectibleCreator {
    private final int cost;
    private final LevelModel levelModel;

    public ShipComponentCreator(int cost, LevelModel levelModel) {
        if (cost < 0) {
            throw new IllegalArgumentException("Il costo del componente non può essere negativo.");
        }
        Objects.requireNonNull(levelModel, "Il LevelModel non può essere null.");
        this.cost = cost;
        this.levelModel = levelModel;
    }

    @Override
    protected Collectible createCollectible(double x, double y, double width, double height) {
        return new ShipComponent(x, y, width, height, cost, levelModel);
    }
}

