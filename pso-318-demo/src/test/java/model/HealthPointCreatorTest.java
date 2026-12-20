package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HealthPointCreatorTest {

    private static final double TOLERANCE = 0.0001;

    private CollectibleCreator creator;
    private LevelModel model;

    @BeforeEach
    void setUp() {
        creator = new HealthPointCreator();
        Player player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
    }

    @Test
    void shouldCreateHealthPointInstanceWithGivenBounds() {
        Collectible collectible = creator.createCollectible(250.0, 360.0, 24.0, 24.0);

        assertInstanceOf(HealthPoint.class, collectible);
        assertEquals(250.0, collectible.getX(), TOLERANCE);
        assertEquals(360.0, collectible.getY(), TOLERANCE);
        assertEquals(24.0, collectible.getWidth(), TOLERANCE);
        assertEquals(24.0, collectible.getHeight(), TOLERANCE);
    }

    @Test
    void shouldSpawnHealthPointIntoLevelModel() {
        Collectible spawned = creator.spawnCollectible(model, 250.0, 360.0, 24.0, 24.0);

        assertEquals(1, model.getCollectibles().size());
        assertSame(spawned, model.getCollectibles().get(0));
    }
}

