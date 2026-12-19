package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InvulnerableStateTest {

    private static final double TOLERANCE = 1e-6;

    private Player player;
    private InvulnerableState invulnerableState;

    @BeforeEach
    void setUp(){
        player = new Player(100.0, 200.0, 32.0, 32.0);
        invulnerableState = new InvulnerableState (3.0);
        player.setDamageState(invulnerableState);
    }

    @Test
    void shouldBeInvulnerable(){
        assertTrue(invulnerableState.isInvulnerable());
    }

    @Test
    void shouldIgnoreDamageWhileInvulnerable(){
        invulnerableState.takeDamage(player, 1);

        assertEquals(4, player.getHealth());
        assertInstanceOf(InvulnerableState.class, player.getDamageState());
        assertEquals(3.0, invulnerableState.getRemainingTime(), TOLERANCE);
    }

    @Test
    void shouldDecrementTimerAndStayInvulnerableBeforeThreeSeconds(){
        invulnerableState.update(player, 1.2);
        assertEquals(1.8, invulnerableState.getRemainingTime(), TOLERANCE);
        assertInstanceOf(InvulnerableState.class, player.getDamageState());
    }

    @Test
    void shouldTransitionBackToVulnerableAfterThreeSeconds(){
        invulnerableState.update(player, 3.0);

        assertInstanceOf(VulnerableState.class, player.getDamageState());
    }
    @Test
    void shouldTransitionBackToVulnerableStateWhenTimerExceedsDuration(){
        invulnerableState.update(player, 1.0);
        invulnerableState.update(player, 2.5);

        assertInstanceOf(VulnerableState.class, player.getDamageState());
    }
}
