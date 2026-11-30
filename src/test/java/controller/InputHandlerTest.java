package controller;

import model.AirborneState;
import model.LevelModel;
import model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JPanel;
import java.awt.Component;
import java.awt.event.KeyEvent;

import static org.junit.jupiter.api.Assertions.*;

class InputHandlerTest {

    private static final double DELTA = 1e-6;

    private Component dummySource;
    private Player player;
    private LevelModel model;
    private GameController controller;
    private InputHandler inputHandler;

    @BeforeEach
    void setUp() {
        dummySource = new JPanel();
        player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        controller = new GameController(model);
        inputHandler = new InputHandler(controller);
    }

    private KeyEvent keyEvent(int id, int keyCode) {
        return new KeyEvent(
                dummySource,
                id,
                System.currentTimeMillis(),
                0,
                keyCode,
                KeyEvent.CHAR_UNDEFINED
        );
    }

    @Test
    void shouldHandleRightAndLeftArrowKeys() {
        inputHandler.keyPressed(keyEvent(KeyEvent.KEY_PRESSED, KeyEvent.VK_RIGHT));
        controller.onTick(0.5);
        assertEquals(200.0, player.getX(), DELTA);

        inputHandler.keyReleased(keyEvent(KeyEvent.KEY_RELEASED, KeyEvent.VK_RIGHT));
        controller.onTick(0.5);
        assertEquals(200.0, player.getX(), DELTA);

        inputHandler.keyPressed(keyEvent(KeyEvent.KEY_PRESSED, KeyEvent.VK_LEFT));
        controller.onTick(0.25);
        assertEquals(150.0, player.getX(), DELTA);
    }

    @Test
    void shouldHandleJumpKey() {
        inputHandler.keyPressed(keyEvent(KeyEvent.KEY_PRESSED, KeyEvent.VK_SPACE));

        assertFalse(player.isGrounded());
        assertInstanceOf(AirborneState.class, player.getState());
    }
}
