package model;

public class ShipComponent extends Collectible {
    private final int cost;
    private final LevelModel levelModel;

    public ShipComponent(double x, double y, double width, double height, int cost, LevelModel levelModel) {
        super(x, y, width, height);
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

