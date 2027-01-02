package view;

import model.CreditsState;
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

/** US-26: schermata dei titoli di coda. */
class CreditsViewTest {

    private static final int SCREEN_HEIGHT = 720;
    private static final double CREDITS_DURATION = 10.0;

    private LevelModel model;
    private CreditsView view;

    @BeforeEach
    void setUp() {
        Player player = new Player(100.0, 368.0, 32.0, 32.0, 5, 4, 0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        view = new CreditsView(model);
    }

    @Test
    void shouldContainGameTitleAndAuthors() {
        List<String> texts = findLabelTexts(view);

        assertTrue(texts.contains("CHASING STARS"));
        assertTrue(texts.contains("Angela"));
        assertTrue(texts.contains("Matthias"));
        assertTrue(texts.contains("Roberto"));
        assertTrue(texts.contains("Simona"));
    }

    @Test
    void shouldBeHiddenWhilePlaying() {
        assertFalse(view.isVisible());
    }

    @Test
    void shouldStayHiddenUntilSavePromptIsAnswered() {
        model.setLastLevel(true);

        model.completeLevel();
        assertFalse(view.isVisible());

        model.update(LevelModel.DEFAULT_LEVEL_COMPLETED_DURATION);
        assertFalse(view.isVisible());

        model.answerSavePrompt(false);
        assertTrue(view.isVisible());
    }

    @Test
    void shouldBeHiddenWhenCreditsAreNoLongerActive() {
        model.setGameState(new CreditsState(6.0));
        assertTrue(view.isVisible());

        model.resume();

        assertFalse(view.isVisible());
    }

    @Test
    void shouldStartBelowTheScreen() {
        startCredits();

        assertEquals(SCREEN_HEIGHT, view.cardPanel.getY());
    }

    @Test
    void shouldScrollUpAsTimePasses() {
        startCredits();
        int startY = view.cardPanel.getY();

        model.update(2.0);
        int firstY = view.cardPanel.getY();
        model.update(2.0);
        int secondY = view.cardPanel.getY();

        assertTrue(firstY < startY);
        assertTrue(secondY < firstY);
    }

    @Test
    void shouldEndAboveTheScreenWhenTimerExpires() {
        startCredits();

        model.update(CREDITS_DURATION);

        assertTrue(view.cardPanel.getHeight() > 0);
        assertTrue(view.cardPanel.getY() + view.cardPanel.getHeight() <= 0);
    }

    private void startCredits() {
        view.setSize(1280, SCREEN_HEIGHT);
        model.setGameState(new CreditsState(CREDITS_DURATION));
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
