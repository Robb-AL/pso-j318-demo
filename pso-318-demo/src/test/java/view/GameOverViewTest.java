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

class GameOverViewTest {

    private Player player;
    private LevelModel model;
    private GameOverView gameOverView;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0, 1, 4, 0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        gameOverView = new GameOverView(model);
    }

    @Test
    void shouldContainGameOverTitleAndSubtitleLabel() {
        List<JLabel> labels = findLabels(gameOverView);

        assertEquals(2, labels.size());
        assertTrue(labels.stream().anyMatch(l -> l.getText().equalsIgnoreCase("GAME OVER")));
    }

    @Test
    void shouldBeVisibleOnlyDuringGameOverState() {
        assertFalse(gameOverView.isVisible());

        player.takeFatalDamage();
        model.update(0.016);

        assertTrue(model.isGameOver());
        assertTrue(gameOverView.isVisible());

        model.update(LevelModel.DEFAULT_GAME_OVER_DURATION + 0.01);
        assertTrue(model.isMainMenuRequested());
    }

    private List<JLabel> findLabels(Component root) {
        List<JLabel> result = new ArrayList<>();
        if (root instanceof JLabel label) {
            result.add(label);
        } else if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                result.addAll(findLabels(child));
            }
        }
        return result;
    }
}