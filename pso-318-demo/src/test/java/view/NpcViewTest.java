package view;

import model.LevelModel;
import model.Npc;
import model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

class NpcViewTest {

    private Player player;
    private LevelModel model;
    private GameView gameView;

    @BeforeEach
    void setUp() {
        player = new Player(120.0, 568.0, 32.0, 32.0);
        model = new LevelModel(player, 600.0, 250.0, 500.0, 500.0);
        Npc npc = new Npc(240.0, 552.0, 32.0, 48.0, 20);
        model.setNpc(npc);

        gameView = new GameView(model, 1280, 720);
        gameView.setSize(1280, 720);
    }

    @Test
    void shouldRenderNpcAndDialogueBubbleOnScreenAtLevelStart() {
        BufferedImage frame = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = frame.createGraphics();
        gameView.paintComponent(g2d);
        g2d.dispose();

        Color backgroundColor = gameView.getBackground();

        // Verifica presenza grafica dell'NPC nella sua posizione iniziale (x=240..272, y=552..600)
        boolean npcRendered = false;
        for (int x = 242; x < 270; x++) {
            for (int y = 555; y < 598; y++) {
                if (frame.getRGB(x, y) != backgroundColor.getRGB()) {
                    npcRendered = true;
                    break;
                }
            }
            if (npcRendered) {
                break;
            }
        }
        assertTrue(npcRendered, "L'NPC deve essere disegnato nella schermata iniziale del livello.");

        // Verifica presenza grafica del fumetto/riquadro dialogo sopra l'NPC (y < 552)
        boolean dialogueRendered = false;
        for (int x = 180; x < 420; x++) {
            for (int y = 470; y < 548; y++) {
                if (frame.getRGB(x, y) != backgroundColor.getRGB()) {
                    dialogueRendered = true;
                    break;
                }
            }
            if (dialogueRendered) {
                break;
            }
        }
        assertTrue(dialogueRendered,
                "La linea di dialogo dell'NPC relativa al costo del componente deve essere impressa su schermo.");
    }
}

