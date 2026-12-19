package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AirborneStateTest {

    private static final double DELTA = 1e-6;

    private Player player;
    private AirborneState airborneState;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 200.0, 32.0, 32.0);
        airborneState = new AirborneState();
        player.setVerticalState(airborneState);
        player.setVy(0.0);
    }

    @Test
    void shouldIgnoreJumpWhileAirborne() {
        airborneState.jump(player, 300.0);

        assertEquals(0.0, player.getVy(), DELTA);
        assertEquals(200.0, player.getY(), DELTA);
        assertInstanceOf(AirborneState.class, player.getVerticalState());
    }

    @Test
    void shouldUpdateVyAndYUnderGravity() {
        airborneState.updateVerticalPhysics(player, 800.0, 0.5);

        // vy = 0 + 800 * 0.5 = 400.0; y = 200 + 400 * 0.5 = 400.0
        assertEquals(400.0, player.getVy(), DELTA);
        assertEquals(400.0, player.getY(), DELTA);
    }

    @Test
    void shouldTransitionToGroundedStateOnGroundCollisionWhenFalling() {
        player.setY(375.0);
        player.setVy(100.0);

        airborneState.checkGroundCollision(player, 400.0);

        assertEquals(368.0, player.getY(), DELTA);
        assertEquals(0.0, player.getVy(), DELTA);
        assertInstanceOf(GroundedState.class, player.getVerticalState());
    }

    @Test
    void shouldRemainAirborneWhenAboveGround() {
        player.setY(250.0);
        player.setVy(100.0);

        airborneState.checkGroundCollision(player, 400.0);

        assertEquals(250.0, player.getY(), DELTA);
        assertEquals(100.0, player.getVy(), DELTA);
        assertInstanceOf(AirborneState.class, player.getVerticalState());
    }
}
