package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CollectibleLayoutTest {

    private static final double DELTA = 0.0001;

    private LevelModel model;
    private CollectibleLayout layout;

    @BeforeEach
    void setUp() {
        // Creates the level model and the collectible layout.
        Player player = new Player(100.0, 568.0, 32.0, 32.0);
        model = new LevelModel(player, 600.0, 250.0, 500.0, 500.0);
        layout = new CollectibleLayout();
    }

    @Test
    void shouldSpawnSixHealthPointsAndFourExtraLives() {
        // Spawns all collectibles.
        layout.spawnCollectibles(model);

        long healthPoints = model.getCollectibles().stream()
                .filter(c -> c instanceof HealthPoint)
                .count();

        long extraLives = model.getCollectibles().stream()
                .filter(c -> c instanceof ExtraLife)
                .count();

        assertEquals(6, healthPoints);
        assertEquals(4, extraLives);
        assertEquals(10, model.getCollectibles().size());
    }

    @Test
    void shouldSpawnCollectiblesAtFixedPositions() {
        // Spawns all collectibles.
        layout.spawnCollectibles(model);

        // Checks the positions of extra lives.
        assertCollectibleAt(ExtraLife.class, 1600.0, 576.0);
        assertCollectibleAt(ExtraLife.class, 2250.0, 306.0);
        assertCollectibleAt(ExtraLife.class, 4600.0, 426.0);
        assertCollectibleAt(ExtraLife.class, 6200.0, 576.0);

        // Checks the positions of health points.
        assertCollectibleAt(HealthPoint.class, 1150.0, 576.0);
        assertCollectibleAt(HealthPoint.class, 1800.0, 416.0);
        assertCollectibleAt(HealthPoint.class, 3000.0, 576.0);
        assertCollectibleAt(HealthPoint.class, 3500.0, 576.0);
        assertCollectibleAt(HealthPoint.class, 4400.0, 426.0);
        assertCollectibleAt(HealthPoint.class, 5750.0, 436.0);
    }

    @Test
    void shouldUseTheSamePositionsForEveryLevelInitialization() {
        // Creates a second level model.
        Player secondPlayer = new Player(100.0, 568.0, 32.0, 32.0);
        LevelModel secondModel = new LevelModel(
                secondPlayer, 600.0, 250.0, 500.0, 500.0
        );

        // Spawns collectibles in both level models.
        layout.spawnCollectibles(model);
        layout.spawnCollectibles(secondModel);

        assertEquals(10, model.getCollectibles().size());
        assertEquals(10, secondModel.getCollectibles().size());

        // Compares the type and position of every collectible.
        for (int i = 0; i < model.getCollectibles().size(); i++) {
            Collectible first = model.getCollectibles().get(i);
            Collectible second = secondModel.getCollectibles().get(i);

            assertEquals(first.getClass(), second.getClass());
            assertEquals(first.getX(), second.getX(), DELTA);
            assertEquals(first.getY(), second.getY(), DELTA);
        }
    }

    @Test
    void shouldKeepCollectiblePositionsUnchangedDuringGameUpdates() {
        // Spawns collectibles.
        layout.spawnCollectibles(model);

        assertEquals(10, model.getCollectibles().size());

        // Saves the initial positions.
        double[][] initialPositions = new double[10][2];

        for (int i = 0; i < model.getCollectibles().size(); i++) {
            Collectible collectible = model.getCollectibles().get(i);

            initialPositions[i][0] = collectible.getX();
            initialPositions[i][1] = collectible.getY();
        }

        // Updates the level several times.
        for (int i = 0; i < 10; i++) {
            model.update(0.016);
        }

        // Checks that collectible positions have not changed.
        for (int i = 0; i < model.getCollectibles().size(); i++) {
            Collectible collectible = model.getCollectibles().get(i);

            assertEquals(initialPositions[i][0], collectible.getX(), DELTA);
            assertEquals(initialPositions[i][1], collectible.getY(), DELTA);
        }
    }

    private void assertCollectibleAt(
            Class<? extends Collectible> type,
            double expectedX,
            double expectedY) {

        boolean found = model.getCollectibles().stream().anyMatch(c ->
                type.isInstance(c)
                        && Math.abs(c.getX() - expectedX) < DELTA
                        && Math.abs(c.getY() - expectedY) < DELTA
        );

        assertTrue(found,
                "Expected " + type.getSimpleName()
                        + " at (" + expectedX + ", " + expectedY + ")");
    }
}

