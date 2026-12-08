package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GeyserTest {

    private Player player;
    private Geyser activeGeyser;
    private Geyser inactiveGeyser;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        activeGeyser = new Geyser(110.0, 360.0, 32.0, 40.0, 2.0, 3.0, true);
        inactiveGeyser = new Geyser(110.0, 360.0, 32.0, 40.0, 2.0, 3.0, false);
    }

    @Test
    void shouldInflictOnePointOfDamageWhenActive() {
        int initialHealth = player.getHealth(); // 4

        activeGeyser.onPlayerContact(player);

        assertEquals(initialHealth - 1, player.getHealth());
    }

    @Test
    void shouldNotInflictDamageWhenInactive() {
        int initialHealth = player.getHealth(); // 4

        inactiveGeyser.onPlayerContact(player);

        assertEquals(initialHealth, player.getHealth());
    }

    @Test
    void shouldSwitchFromActiveToInactiveAfterActiveDuration() {
        assertTrue(activeGeyser.isActive());

        activeGeyser.update(2.1);

        assertFalse(activeGeyser.isActive());
    }

    @Test
    void shouldSwitchBackToActiveAfterInactiveDuration() {
        activeGeyser.update(2.1); // passa a inattivo (eccesso 0.1)
        activeGeyser.update(2.9); // completa i 3.0s di inattività

        assertTrue(activeGeyser.isActive());
    }

    @Test
    void shouldUpdatePhaseAndApplyDamageDuringLevelModelUpdate() {
        LevelModel model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        Geyser geyser = new Geyser(110.0, 360.0, 32.0, 40.0, 1.0, 2.0, false);
        model.addObstacle(geyser);

        model.update(0.5); // ancora inattivo -&gt; nessun danno
        assertEquals(4, player.getHealth());

        model.update(0.6); // ora parte inattivo per 2.0s: ancora inattivo
        assertEquals(4, player.getHealth());

        model.update(1.0); // supera i 2.0s -&gt; diventa attivo e colpisce
        assertEquals(3, player.getHealth());
    }
}
