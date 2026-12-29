package model;

public class CollectibleLayout {


    private static final double COLLECTIBLE_SIZE = 24.0;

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

    private final CollectibleCreator extraLifeCreator;
    private final CollectibleCreator healthPointCreator;

    public CollectibleLayout() {
        this.extraLifeCreator = new ExtraLifeCreator();
        this.healthPointCreator = new HealthPointCreator();

    }

    public void spawnCollectibles(LevelModel model) {

        if (model == null) {
            return;
        }

        // Create and place health point collectibles.
        spawnAtPositions(model, healthPointCreator, HEALTH_POINT_POSITIONS);

        // Create and place extra life collectibles.
        spawnAtPositions(model, extraLifeCreator, EXTRA_LIFE_POSITIONS);
    }

    private void spawnAtPositions(
            LevelModel model,
            CollectibleCreator creator,
            double[][] positions) {

        for (double[] position : positions) {
            creator.spawnCollectible(
                    model,
                    position[0],
                    position[1],
                    COLLECTIBLE_SIZE,
                    COLLECTIBLE_SIZE
            );
        }
    }
}
