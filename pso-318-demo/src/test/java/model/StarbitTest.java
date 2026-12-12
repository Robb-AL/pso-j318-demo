package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StarbitTest {

    private static final double TOLERANCE = 0.0001;

    private Player player;
    private Starbit starbit;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        starbit = new Starbit(100.0, 100.0, 16.0, 16.0, 20.0, 150.0, 400.0);
    }

    @Test
    void shouldMoveAccordingToVelocityDuringUpdate() {
        starbit.update(0.5);

        assertEquals(110.0, starbit.getX(), TOLERANCE);
        assertEquals(175.0, starbit.getY(), TOLERANCE);
    }

    @Test
    void shouldInflictOnePointOfDamageOnPlayerContact() {
        int initialHealth = player.getHealth(); // 4

        starbit.onPlayerContact(player);

        assertEquals(initialHealth - 1, player.getHealth());
    }

    @Test
    void shouldMarkStarbitAsRemovedAfterPlayerContact() {
        assertFalse(starbit.isRemoved());

        starbit.onPlayerContact(player);

        assertTrue(starbit.isRemoved());
    }

    @Test
    void shouldRemoveStarbitFromLevelModelAfterCollision() {
        LevelModel model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        Starbit fallingStarbit = new Starbit(100.0, 340.0, 16.0, 16.0, 0.0, 100.0, 400.0);
        model.addObstacle(fallingStarbit);

        model.update(0.3);

        assertEquals(3, player.getHealth());
        assertTrue(model.getObstacles().isEmpty());
    }
}
