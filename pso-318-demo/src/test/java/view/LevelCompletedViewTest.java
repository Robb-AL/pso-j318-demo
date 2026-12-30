package view;

import model.LevelModel;
import model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** US-25: schermata di congratulazioni. */
class LevelCompletedViewTest {

    private LevelModel model;
    private LevelCompletedView view;

    @BeforeEach
    void setUp() {
        Player player = new Player(100.0, 368.0, 32.0, 32.0, 5, 4, 0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        view = new LevelCompletedView(model);
    }

    @Test
    void shouldContainCongratulationsMessage() {
        List<String> texts = findLabelTexts(view);

        assertTrue(texts.contains("CONGRATULAZIONI!"));
        assertTrue(texts.contains("Livello completato"));
    }

    @Test
    void shouldBeHiddenWhilePlaying() {
        assertFalse(view.isVisible());
    }

    @Test
    void shouldBeVisibleWhenLevelIsCompleted() {
        assertFalse(view.isVisible());

        model.completeLevel();

        assertTrue(view.isVisible());
    }

    @Test
    void shouldBeHiddenWhenTimerExpires() {
        model.completeLevel();

        model.update(LevelModel.DEFAULT_LEVEL_COMPLETED_DURATION);

        assertFalse(view.isVisible());
    }

    private List<String> findLabelTexts(Component root) {
        List<String> result = new ArrayList<>();
        if (root instanceof JLabel label) {
            result.add(label.getText());
        } else if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                result.addAll(findLabelTexts(child));
            }
        }
        return result;
    }
}
