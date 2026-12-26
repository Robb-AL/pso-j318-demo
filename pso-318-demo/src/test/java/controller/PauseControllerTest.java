package controller;

import model.LevelModel;
import model.Player;
import model.SaveData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import view.ScreenNavigator;

import javax.swing.JPanel;
import java.awt.Component;
import java.awt.event.KeyEvent;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class PauseControllerTest {

    private Player player;
    private LevelModel model;
    private AtomicBoolean returnedToMainMenu;
    private ScreenNavigator stubNavigator;
    private GameController controller;
    private InputHandler inputHandler;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        returnedToMainMenu = new AtomicBoolean(false);

        stubNavigator = new ScreenNavigator() {
            @Override
            public void restartLevel(int remainingLives){
            }

            @Override
            public void showMainMenu() {
                returnedToMainMenu.set(true);
            }

            @Override
            public void startNewGame() {
            }

            @Override
            public void startLoadedGame(SaveData saveData) {
            }

            @Override
            public void exitApplication() {
            }
        };

        controller = new GameController(model, stubNavigator);
        inputHandler = new InputHandler(controller);
    }

    private KeyEvent keyPressedEvent(int keyCode) {
        Component dummySource = new JPanel();
        return new KeyEvent(
                dummySource,
                KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(),
                0,
                keyCode,
                KeyEvent.CHAR_UNDEFINED
        );
    }

    @Test
    void shouldPauseGameWhenEscapeOrPKeyIsPressed() {
        assertFalse(model.isPaused());

        inputHandler.keyPressed(keyPressedEvent(KeyEvent.VK_ESCAPE));
        assertTrue(model.isPaused());

        inputHandler.keyPressed(keyPressedEvent(KeyEvent.VK_P));
        assertFalse(model.isPaused());
    }

    @Test
    void shouldResumeGameWhenOnResumeClicked() {
        controller.onPausePressed();
        assertTrue(model.isPaused());

        controller.onResumeClicked();
        assertFalse(model.isPaused());
    }

    @Test
    void shouldReturnToMainMenuWithoutSavingWhenOnReturnToMenuClicked() {
        controller.onPausePressed();
        assertTrue(model.isPaused());

        controller.onReturnToMenuClicked();

        assertTrue(returnedToMainMenu.get());
    }
}
