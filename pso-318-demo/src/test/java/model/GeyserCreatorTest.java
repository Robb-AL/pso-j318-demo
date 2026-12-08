package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GeyserCreatorTest {

    private static final double TOLERANCE = 0.0001;

    private ObstacleCreator creator;
    private LevelModel model;

    @BeforeEach
    void setUp() {
        creator = new GeyserCreator(2.0, 3.0, true);
        Player player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
    }

    @Test
    void shouldCreateGeyserInstanceWithGivenBoundsAndInitialState() {
        Obstacle obstacle = creator.createObstacle(250.0, 360.0, 32.0, 40.0);

        assertInstanceOf(Geyser.class, obstacle);
        assertEquals(250.0, obstacle.getX(), TOLERANCE);
        assertEquals(360.0, obstacle.getY(), TOLERANCE);
        assertEquals(32.0, obstacle.getWidth(), TOLERANCE);
        assertEquals(40.0, obstacle.getHeight(), TOLERANCE);
        assertTrue(((Geyser) obstacle).isActive());
    }

    @Test
    void shouldSpawnGeyserIntoLevelModel() {
        Obstacle spawned = creator.spawnObstacle(model, 250.0, 360.0, 32.0, 40.0);

        assertEquals(1, model.getObstacles().size());
        assertSame(spawned, model.getObstacles().get(0));
    }
}
