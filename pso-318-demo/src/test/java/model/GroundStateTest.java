package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GroundedStateTest {

    private static final double tolerance = 0.0001;

    private Player player;
    private GroundedState groundedState;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        groundedState = new GroundedState();
        player.setState(groundedState);
        player.setGrounded(true);
    }

    @Test
    void shouldTransitionToAirborneStateOnJump() {
        groundedState.jump(player, 300.0);

        assertFalse(player.isGrounded());
        assertEquals(-300.0, player.getVy(), tolerance);
        assertInstanceOf(AirborneState.class, player.getState());
    }

    @Test
    void shouldKeepVerticalVelocityZeroOnPhysicsUpdate() {
        player.setVy(120.0);

        groundedState.updateVerticalPhysics(player, 800.0, 0.25);

        assertEquals(0.0, player.getVy(), tolerance);
        assertEquals(368.0, player.getY(), tolerance);
    }
}
