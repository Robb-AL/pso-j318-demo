package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StarFragmentCreatorTest {

    private static final double TOLERANCE = 0.0001;

    private ObstacleCreator creator;
    private LevelModel model;

    @BeforeEach
    void setUp() {
        creator = new StarFragmentCreator(20.0, 150.0, 400.0);
        Player player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
    }

    @Test
    void shouldCreateStarFragmentInstanceWithGivenBoundsAndVelocity() {
        Obstacle obstacle = creator.createObstacle(250.0, 50.0, 16.0, 16.0);

        assertInstanceOf(StarFragment.class, obstacle);
        assertEquals(250.0, obstacle.getX(), TOLERANCE);
        assertEquals(50.0, obstacle.getY(), TOLERANCE);
        assertEquals(16.0, obstacle.getWidth(), TOLERANCE);
        assertEquals(16.0, obstacle.getHeight(), TOLERANCE);

        StarFragment fragment = (StarFragment) obstacle;
        assertEquals(20.0, fragment.getVx(), TOLERANCE);
        assertEquals(150.0, fragment.getVy(), TOLERANCE);
    }

    @Test
    void shouldSpawnStarFragmentIntoLevelModel() {
        Obstacle spawned = creator.spawnObstacle(model, 250.0, 50.0, 16.0, 16.0);

        assertEquals(1, model.getObstacles().size());
        assertSame(spawned, model.getObstacles().get(0));
    }
}
