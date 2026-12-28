package model;

public class CollectibleLayout {

    private final CollectibleCreator extraLifeCreator;
    private final CollectibleCreator healthPointCreator;

    private final double collectibleSize;

    private static final double[][] EXTRA_LIFE_POSITIONS = {
            {1600.0, 576.0},
            {2250.0, 306.0},
            {4600.0, 426.0},
            {6200.0, 576.0}
    };

    private static final double[][] HEALTH_POINT_POSITIONS = {
            {1150.0, 576.0},
            {1800.0, 416.0},
            {3000.0, 576.0},
            {3500.0, 576.0},
            {4400.0, 426.0},
            {5750.0, 436.0}
    };

    public CollectibleLayout() {
        this.extraLifeCreator = new ExtraLifeCreator();
        this.healthPointCreator = new HealthPointCreator();
        this.collectibleSize = 24.0;
    }

    public void spawnCollectibles(LevelModel model) {

        if (model == null) {
            return;
        }

        // Create and place health point collectibles.
        for (double[] position : HEALTH_POINT_POSITIONS) {
            healthPointCreator.spawnCollectible(
                    model,
                    position[0],
                    position[1],
                    collectibleSize,
                    collectibleSize
            );
        }

        // Create and place extra life collectibles.
        for (double[] position : EXTRA_LIFE_POSITIONS) {
            extraLifeCreator.spawnCollectible(
                    model,
                    position[0],
                    position[1],
                    collectibleSize,
                    collectibleSize
            );
        }
    }
}
