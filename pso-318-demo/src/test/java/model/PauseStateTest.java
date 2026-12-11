package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class PauseStateTest {

    private static final double TOLERANCE = 1e-6;

    private Player player;
    private LevelModel model;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
    }

    @Test
    void shouldStartInPlayingState() {
        assertFalse(model.isPaused());
        assertInstanceOf(PlayingState.class, model.getGameState());
    }

    @Test
    void shouldFreezePlayerMovementAndJumpPhysicsWhenPaused() {
        model.setMovingRight(true);
        model.jumpPlayer();

        // Un primo tick di movimento in stato attivo
        model.update(0.1);
        double pausedX = player.getX();
        double pausedY = player.getY();
        double pausedVy = player.getVy();

        model.pause();
        assertTrue(model.isPaused());
        assertInstanceOf(PausedState.class, model.getGameState());

        // Avanzamento del tempo in pausa: il giocatore non deve muoversi né cadere
        model.update(0.5);

        assertEquals(pausedX, player.getX(), TOLERANCE);
        assertEquals(pausedY, player.getY(), TOLERANCE);
        assertEquals(pausedVy, player.getVy(), TOLERANCE);
    }

    @Test
    void shouldFreezeEntityTimersAndFallingFragmentsWhenPaused() {
        // Geyser inizialmente inattivo con durata fase 1.0s
        Geyser geyser = new Geyser(200.0, 360.0, 32.0, 40.0, 1.0, 1.0, false);
        // Frammento di stella in caduta libera
        StarFragment fragment = new StarFragment(250.0, 100.0, 16.0, 16.0, 20.0, 150.0, 400.0);
        model.addObstacle(geyser);
        model.addObstacle(fragment);

        model.pause();
        model.update(1.5); // Supererebbe il timer di 1.0s del geyser e sposterebbe il frammento

        assertFalse(geyser.isActive());
        assertEquals(250.0, fragment.getX(), TOLERANCE);
        assertEquals(100.0, fragment.getY(), TOLERANCE);
    }

    @Test
    void shouldRestoreGameFlowAfterResume() {
        model.setMovingRight(true);
        model.pause();
        model.update(0.5);
        double xAfterPause = player.getX();

        model.resume();
        assertFalse(model.isPaused());
        assertInstanceOf(PlayingState.class, model.getGameState());

        model.update(0.5); // +100.0 px
        assertEquals(xAfterPause + 100.0, player.getX(), TOLERANCE);
    }

    @Test
    void shouldNotifyListenersWhenPauseStateChanges() {
        AtomicInteger notifications = new AtomicInteger(0);
        model.addListener(updated -> notifications.incrementAndGet());

        model.pause();
        model.resume();

        assertEquals(2, notifications.get());
    }
}
