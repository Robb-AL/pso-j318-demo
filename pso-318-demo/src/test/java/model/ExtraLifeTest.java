package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExtraLifeTest {

    private Player player;
    private ExtraLife extraLife;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        extraLife = new ExtraLife("1", 110.0, 368.0, 24.0, 24.0);
    }

    @Test
    void shouldDetectCollisionWhenBoundingBoxesOverlap() {
        assertTrue(extraLife.intersects(player));
    }

    @Test
    void shouldNotDetectCollisionWhenPlayerIsFarAway() {
        Player farPlayer = new Player(200.0, 368.0, 32.0, 32.0);
        assertFalse(extraLife.intersects(farPlayer));
    }

    @Test
    void shouldIncreasePlayerLivesByOneWhenCollected() {
        int initialLives = player.getLives(); // 5

        extraLife.onPlayerCollect(player);

        assertEquals(initialLives + 1, player.getLives());
        assertTrue(extraLife.isCollected());
    }

    @Test
    void shouldNotExceedNinetyNineLivesWhenCollected() {
        Player maxLivesPlayer = new Player(100.0, 368.0, 32.0, 32.0, 99, 4, 0);

        extraLife.onPlayerCollect(maxLivesPlayer);

        assertEquals(99, maxLivesPlayer.getLives());
        assertTrue(extraLife.isCollected());
    }

    @Test
    void shouldNotGrantLifeMoreThanOnceIfAlreadyCollected() {
        int initialLives = player.getLives(); // 5

        extraLife.onPlayerCollect(player);
        extraLife.onPlayerCollect(player);

        assertEquals(initialLives + 1, player.getLives());
    }
    @Test
    void shouldStoreIdWhenCreated() {
        ExtraLife extraLife = new ExtraLife("extra_life_1", 100.0, 200.0, 24.0, 24.0);

        assertEquals("extra_life_1", extraLife.getId());
    }

}

