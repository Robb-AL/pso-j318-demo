package view;

import model.CollectibleCreator;
import model.HealthPointCreator;
import model.LevelModel;
import model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JLabel;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthPointHUDTest {

    private Player player;
    private LevelModel model;
    private HUDView hud;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, 368.0, 32.0, 32.0);
        model = new LevelModel(player, 400.0, 200.0, 300.0, 800.0);
        model.setRequiredStarbits(20);
        hud = new HUDView(model);
    }

    @Test
    void shouldUpdateHeartsWhenPlayerCollectsHealthPoint() {
        player.takeDamage(1); // 3 cuori pieni, 1 vuoto
        model.update(0.1);

        CollectibleCreator healthCreator = new HealthPointCreator();
        healthCreator.spawnCollectible(model, 180.0, 368.0, 24.0, 24.0);

        model.setMovingRight(true);
        model.update(0.5);

        assertEquals(
                "<html>SALUTE&nbsp;&nbsp;<font color='#FF41AA'>♥</font> <font color='#FF41AA'>♥</font> <font color='#FF41AA'>♥</font> <font color='#FF41AA'>♥</font> </html>",
                ((JLabel) hud.getComponent(0)).getText()
        );
    }
}

