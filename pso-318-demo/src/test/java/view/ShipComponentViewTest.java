package view;

import model.CollectibleCreator;
import model.LevelModel;
import model.Player;
import model.ShipComponentCreator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ShipComponentViewTest {

    private static final double GROUND_Y = 600.0;

    private Player player;
    private LevelModel model;
    private GameView gameView;

    @BeforeEach
    void setUp() {
        player = new Player(100.0, GROUND_Y - 32.0, 32.0, 32.0, 5, 4, 20);
        model = new LevelModel(player, GROUND_Y, 250.0, 500.0, 500.0);
        gameView = new GameView(model, 1280, 720);
        gameView.setSize(1280, 720);
    }

    @Test
    void shouldRenderSpawnedShipComponentInGameView() {
        CollectibleCreator creator = new ShipComponentCreator(20, model);
        creator.spawnCollectible(model, 260.0, GROUND_Y - 28.0, 28.0, 28.0);

        BufferedImage frame = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = frame.createGraphics();
        gameView.paintComponent(g2d);
        g2d.dispose();

        Color backgroundColor = gameView.getBackground();
        boolean componentRendered = false;

        for (int x = 262; x < 286; x++) {
            for (int y = 574; y < 598; y++) {
                if (frame.getRGB(x, y) != backgroundColor.getRGB()) {
                    componentRendered = true;
                    break;
                }
            }
            if (componentRendered) {
                break;
            }
        }

        assertTrue(componentRendered,
                "Il componente collezionabile deve essere disegnato nella GameView quando compare.");
    }
}
