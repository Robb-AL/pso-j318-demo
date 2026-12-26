package controller;

import model.AirborneState;
import model.GroundedState;
import model.LevelModel;
import model.Player;
import model.OopsieState;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameControllerTest {

    private static final double DELTA = 1e-6;

    private Player player;
    private LevelModel model;
    private GameController controller;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        controller = new GameController(model);
    }

    @Test
    void shouldMoveRightOnTickWhenRightPressedAndStopOnRelease() {
        controller.onRightPressed();
        controller.onTick(0.5);
        assertEquals(200.0, player.getX(), DELTA);

        controller.onRightReleased();
        controller.onTick(0.5);
        assertEquals(200.0, player.getX(), DELTA);
    }

    @Test
    void shouldMoveLeftOnTickWhenLeftPressed() {
        controller.onLeftPressed();
        controller.onTick(0.25);

        assertEquals(50.0, player.getX(), DELTA);
    }

    @Test
    void shouldTriggerJumpAndAdvancePhysicsOnTick() {
        controller.onJumpPressed();

        assertInstanceOf(AirborneState.class, player.getVerticalState());

        controller.onTick(0.1);
        assertTrue(player.getY() < 368.0);

        for (int i = 0; i < 20; i++) {
            controller.onTick(0.05);
        }

        assertInstanceOf(GroundedState.class, player.getVerticalState());
        assertEquals(368.0, player.getY(), DELTA);
    }

    @Test
    void shouldIgnorePauseToggleDuringOopsieState() {
        player.takeFatalDamage();
        model.update(0.016);

        controller.onPausePressed();

        assertInstanceOf(OopsieState.class, model.getGameState());
        assertFalse(model.isPaused());
    }

}
