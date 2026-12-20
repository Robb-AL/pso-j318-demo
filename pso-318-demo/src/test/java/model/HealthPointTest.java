package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HealthPointTest {

    private Player player;
    private HealthPoint healthPoint;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        healthPoint = new HealthPoint(110.0, 368.0, 24.0, 24.0);
    }

    @Test
    void shouldDetectCollisionWhenBoundingBoxesOverlap() {
        assertTrue(healthPoint.intersects(player));
    }

    @Test
    void shouldNotDetectCollisionWhenPlayerIsFarAway() {
        Player farPlayer = new Player(200.0, 368.0, 32.0, 32.0);
        assertFalse(healthPoint.intersects(farPlayer));
    }

    @Test
    void shouldRestoreOneHealthPointWhenCollectedAfterTakingDamage() {
        player.takeDamage(2); // salute da 4 a 2
        assertEquals(2, player.getHealth());

        healthPoint.onPlayerCollect(player);

        assertEquals(3, player.getHealth());
        assertTrue(healthPoint.isCollected());
    }

    @Test
    void shouldNotExceedFourHealthPointsWhenCollected() {
        player.takeDamage(1); // salute da 4 a 3
        assertEquals(3, player.getHealth());

        healthPoint.onPlayerCollect(player);

        assertEquals(4, player.getHealth());
        assertTrue(healthPoint.isCollected());
    }

    @Test
    void shouldNotModifyHealthWhenAlreadyAtMaximumOfFour() {
        assertEquals(4, player.getHealth());

        healthPoint.onPlayerCollect(player);

        assertEquals(4, player.getHealth());
        assertTrue(healthPoint.isCollected());
    }

    @Test
    void shouldNotRestoreHealthMoreThanOnceIfAlreadyCollected() {
        player.takeDamage(2); // salute a 2

        healthPoint.onPlayerCollect(player);
        healthPoint.onPlayerCollect(player);

        assertEquals(3, player.getHealth());
    }

    @Test
    void shouldRestoreHealthAndRemoveCollectibleInLevelModel() {
        LevelModel model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        player.takeDamage(1); // salute a 3
        CollectibleCreator healthCreator = new HealthPointCreator();
        healthCreator.spawnCollectible(model, 180.0, 368.0, 24.0, 24.0);

        model.setMovingRight(true);
        model.update(0.5);

        assertEquals(4, player.getHealth());
        assertTrue(model.getCollectibles().isEmpty());
    }
}

