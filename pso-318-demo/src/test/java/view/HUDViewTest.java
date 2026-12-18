package view;

import model.LevelModel;
import model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class HUDViewTest {

    private Player player;
    private LevelModel model;
    private HUDView hud;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);

        model = new LevelModel(
                player,
                400.0,
                200.0,
                300.0,
                800.0
        );

        model.setRequiredStarbits(20);

        hud = new HUDView(model);
    }

    @Test
    void shouldDisplayAllCountersInitially() {
        assertEquals(4, hud.getComponentCount());

        assertEquals(
                "<html>SALUTE&nbsp;&nbsp;<font color='#FF41AA'>♥</font> <font color='#FF41AA'>♥</font> <font color='#FF41AA'>♥</font> <font color='#FF41AA'>♥</font> </html>",
                ((JLabel) hud.getComponent(0)).getText()
        );

        assertEquals("VITE  x5",
                ((JLabel) hud.getComponent(1)).getText());

        assertEquals("FRAMMENTI  ◆ 0",
                ((JLabel) hud.getComponent(2)).getText());

        assertEquals("NECESSARI  ◆ 20",
                ((JLabel) hud.getComponent(3)).getText());
    }

    @Test
    void shouldUpdateHealthWhenModelNotifiesObservers() {
        player.takeDamage(1);

        model.update(0.1);

        assertEquals(
                "<html>SALUTE&nbsp;&nbsp;<font color='#FF41AA'>♥</font> <font color='#FF41AA'>♥</font> <font color='#FF41AA'>♥</font> <font color='#644164'>♥</font> </html>",
                ((JLabel) hud.getComponent(0)).getText()
        );
    }

    @Test
    void shouldUpdateRequiredStarbitsWhenCostChanges() {
        model.setRequiredStarbits(25);

        assertEquals("NECESSARI  ◆ 25",
                ((JLabel) hud.getComponent(3)).getText());
    }
    @Test
    void shouldUpdateLivesWhenPlayerCollectsExtraLife() {
        player.addLife(1);

        model.update(0.1);

        assertEquals("VITE  x6",
                ((JLabel) hud.getComponent(1)).getText());
    }

}