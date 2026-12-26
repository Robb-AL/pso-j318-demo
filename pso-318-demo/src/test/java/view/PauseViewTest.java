package view;

import controller.GameController;
import model.LevelModel;
import model.Player;
import model.SaveData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class PauseViewTest {

    private LevelModel model;
    private PauseView pauseView;

    @BeforeEach
    void setUp() {
        Player player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        pauseView = new PauseView(model);
    }

    @Test
    void shouldContainResumeAndReturnToMenuButtons() {
        List<JButton> buttons = findButtons(pauseView);

        assertEquals(2, buttons.size());
        assertTrue(buttons.stream().anyMatch(b -> b.getText().equalsIgnoreCase("Riprendi")));
        assertTrue(buttons.stream().anyMatch(b -> b.getText().equalsIgnoreCase("Torna al Menu")));
    }

    @Test
    void shouldToggleVisibilityWhenModelPausesAndResumes() {
        assertFalse(pauseView.isVisible());

        model.pause();
        assertTrue(pauseView.isVisible());

        model.resume();
        assertFalse(pauseView.isVisible());
    }

    @Test
    void shouldDelegateResumeAndReturnToMenuClicksToController() {
        AtomicBoolean returnedToMenu = new AtomicBoolean(false);
        ScreenNavigator dummyNavigator = new ScreenNavigator() {
            @Override
            public void restartLevel (int remainingLives){
            }

            @Override
            public void showMainMenu() {
                returnedToMenu.set(true);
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

        GameController controller = new GameController(model, dummyNavigator);
        pauseView.setController(controller);

        model.pause();
        assertTrue(pauseView.isVisible());

        JButton resumeButton = findButtonByText(pauseView, "Riprendi");
        assertNotNull(resumeButton);
        resumeButton.doClick();
        assertFalse(model.isPaused());

        model.pause();
        JButton menuButton = findButtonByText(pauseView, "Torna al Menu");
        assertNotNull(menuButton);
        menuButton.doClick();
        assertTrue(returnedToMenu.get());
    }

    private List<JButton> findButtons(Component root) {
        List<JButton> result = new ArrayList<>();
        if (root instanceof JButton button) {
            result.add(button);
        } else if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                result.addAll(findButtons(child));
            }
        }
        return result;
    }

    private JButton findButtonByText(Component root, String text) {
        return findButtons(root).stream()
                .filter(b -> b.getText().equalsIgnoreCase(text))
                .findFirst()
                .orElse(null);
    }
}
