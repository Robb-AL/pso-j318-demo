
package view;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TutorialViewTest {

    @Test
    void tutorialDeveEssereVisibile() {

        BufferedImage immagine = new BufferedImage(
                1280, 720, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2d = immagine.createGraphics();

        Color sfondo = new Color(17, 24, 39);

        g2d.setColor(sfondo);
        g2d.fillRect(0, 0, 1280, 720);

        TutorialView tutorial = new TutorialView();

        tutorial.draw(g2d);

        g2d.dispose();

        boolean tutorialVisibile = false;

        for (int x = 900; x < 1280; x++) {
            for (int y = 20; y < 160; y++) {

                if (immagine.getRGB(x, y) != sfondo.getRGB()) {
                    tutorialVisibile = true;
                    break;
                }
            }

            if (tutorialVisibile) {
                break;
            }
        }

        assertTrue(tutorialVisibile,
                "Il tutorial deve essere visibile nella parte superiore destra");
    }

    @Test
    void tutorialDeveMostrareComandoSinistraEDestra() {

        TutorialView tutorial = new TutorialView();

        List<String> istruzioni = tutorial.getInstructions();

        assertTrue(istruzioni.contains("SINISTRA: ← / A"));
        assertTrue(istruzioni.contains("DESTRA: → / D"));
    }

    @Test
    void tutorialDeveMostrareComandoSaltoEPausa() {

        TutorialView tutorial = new TutorialView();

        List<String> istruzioni = tutorial.getInstructions();

        assertTrue(istruzioni.contains("SALTO: SPAZIO / W / ↑"));
        assertTrue(istruzioni.contains("PAUSA: ESC / P"));
    }
}
