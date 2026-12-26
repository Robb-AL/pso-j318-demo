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

class OopsViewTest {

    private Player player;
    private LevelModel model;
    private OopsView oopsView;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        oopsView = new OopsView(model);
    }

    @Test
    void shouldContainOopsTitleAndRemainingLivesLabel() {
        List<JLabel> labels = findLabels(oopsView);

        assertEquals(2, labels.size());
        assertTrue(labels.stream().anyMatch(l -> l.getText().equalsIgnoreCase("OPS!")));
    }

    @Test
    void shouldBeVisibleOnlyDuringOopsStateAndShowUpdatedLives() {
        assertFalse(oopsView.isVisible());

        player.takeFatalDamage();
        model.update(0.016);

        assertTrue(oopsView.isVisible());
        List<JLabel> labels = findLabels(oopsView);
        assertTrue(labels.stream().anyMatch(l -> l.getText().contains("4")));

        model.update(LevelModel.DEFAULT_OOPS_DURATION + 0.01);
        assertFalse(oopsView.isVisible());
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
