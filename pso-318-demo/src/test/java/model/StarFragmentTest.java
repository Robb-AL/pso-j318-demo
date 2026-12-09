package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StarFragmentTest {

    private static final double TOLERANCE = 0.0001;

    private Player player;
    private StarFragment fragment;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        fragment = new StarFragment(100.0, 100.0, 16.0, 16.0, 20.0, 150.0, 400.0);
    }

    @Test
    void shouldMoveAccordingToVelocityDuringUpdate() {
        fragment.update(0.5);

        assertEquals(110.0, fragment.getX(), TOLERANCE);
        assertEquals(175.0, fragment.getY(), TOLERANCE);
    }

    @Test
    void shouldInflictOnePointOfDamageOnPlayerContact() {
        int initialHealth = player.getHealth(); // 4

        fragment.onPlayerContact(player);

        assertEquals(initialHealth - 1, player.getHealth());
    }

    @Test
    void shouldMarkFragmentAsRemovedAfterPlayerContact() {
        assertFalse(fragment.isRemoved());

        fragment.onPlayerContact(player);

        assertTrue(fragment.isRemoved());
    }

    @Test
    void shouldRemoveFragmentFromLevelModelAfterCollision() {
        LevelModel model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        StarFragment fallingFragment = new StarFragment(100.0, 340.0, 16.0, 16.0, 0.0, 100.0, 400.0);
        model.addObstacle(fallingFragment);

        model.update(0.3);

        assertEquals(3, player.getHealth());
        assertTrue(model.getObstacles().isEmpty());
    }
}
