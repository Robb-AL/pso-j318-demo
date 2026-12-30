package view;

import controller.GameController;
import model.LevelModel;
import model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** US-25: prompt di salvataggio mostrato dopo la schermata di congratulazioni. */
class SavePromptViewTest {

    private LevelModel model;
    private SavePromptView view;

    @BeforeEach
    void setUp() {
        Player player = new Player(100.0, 368.0, 32.0, 32.0, 5, 4, 0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        view = new SavePromptView(model);
        view.setController(new GameController(model));
    }

    @Test
    void shouldContainSaveAndDontSaveButtons() {
        List<String> texts = findButtons(view).stream().map(JButton::getText).toList();

        assertEquals(List.of("Salva", "Non salvare"), texts);
    }

    @Test
    void shouldBeHiddenWhileCongratulationsAreShown() {
        assertFalse(view.isVisible());

        model.completeLevel();
        model.update(LevelModel.DEFAULT_LEVEL_COMPLETED_DURATION / 2.0);

        assertFalse(view.isVisible());
    }

    @Test
    void shouldAppearWhenCongratulationsTimerExpires() {
        assertFalse(view.isVisible());
        model.completeLevel();

        model.update(LevelModel.DEFAULT_LEVEL_COMPLETED_DURATION);

        assertTrue(view.isVisible());
    }

    @Test
    void shouldRequestSaveWhenSaveButtonIsClicked() {
        openPrompt();

        clickButton("Salva");

        assertTrue(model.isSaveRequested());
        assertTrue(model.isMainMenuRequested());
    }

    @Test
    void shouldNotRequestSaveWhenDontSaveButtonIsClicked() {
        openPrompt();

        clickButton("Non salvare");

        assertFalse(model.isSaveRequested());
        assertTrue(model.isMainMenuRequested());
    }

    private void openPrompt() {
        model.completeLevel();
        model.update(LevelModel.DEFAULT_LEVEL_COMPLETED_DURATION);
    }

    private void clickButton(String text) {
        findButtons(view).stream()
                .filter(button -> button.getText().equals(text))
                .findFirst()
                .orElseThrow()
                .doClick();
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
}
