package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VulnerableStateTest {

    private static final double TOLERANCE = 1e-6;

    private Player player;
    private VulnerableState vulnerableState;

    @BeforeEach
    void setUp() {
        player = new Player (100.0, 200.0, 32.0, 32.0);
        vulnerableState = new VulnerableState();
        player.setDamageState(vulnerableState);
    }

    @Test
    void shouldNotBeInvulnerable(){
        assertFalse(vulnerableState.isInvulnerable());
    }

    @Test
    void shouldApplyDamageAmdTransitionToInvulnerableStateForThreeSeconds(){
        vulnerableState.takeDamage(player, 1);

        assertEquals(3, player.getHealth());
        assertInstanceOf(InvulnerableState.class, player.getDamageState());

        InvulnerableState newState = (InvulnerableState) player.getDamageState();
        assertEquals(3.0, newState.getRemainingTime(), TOLERANCE);
    }

    @Test
    void shouldIgnoreNonPositiveDamageAndRemainVulnerable(){
        vulnerableState.takeDamage(player, 0);
        vulnerableState.takeDamage(player, -2);

        assertEquals(4, player.getHealth());
        assertInstanceOf(VulnerableState.class, player.getDamageState());

    }
}
