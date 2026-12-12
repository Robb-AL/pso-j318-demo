
package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

public class TutorialView {

    public void draw(Graphics2D g2d) {
        Graphics2D graphics = (Graphics2D) g2d.create();

        // Impostazioni grafiche coerenti con l'HUD
        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_OFF
        );

        // Disegna lo sfondo del tutorial
        graphics.setColor(new Color(18, 16, 36, 225));
        graphics.fillRect(910, 15, 350, 145);

        // Disegna il bordo
        graphics.setColor(new Color(180, 90, 220));
        graphics.drawRect(910, 15, 349, 144);

        // Imposta il carattere e il colore del testo
        graphics.setFont(new Font("Monospaced", Font.BOLD, 16));
        graphics.setColor(new Color(240, 225, 255));

        // Disegna il titolo
        graphics.drawString("COMANDI", 930, 42);

        // Disegna le istruzioni
        List<String> istruzioni = getInstructions();

        int posizioneY = 68;

        for (String istruzione : istruzioni) {
            graphics.drawString(istruzione, 930, posizioneY);
            posizioneY += 22;
        }

        graphics.dispose();

    }


    public List<String> getInstructions() {
        List<String> istruzioni = new ArrayList<>();

        istruzioni.add("SINISTRA: \u2190 / A");
        istruzioni.add("DESTRA: \u2192 / D");
        istruzioni.add("SALTO: SPAZIO / W / \u2191");
        istruzioni.add("PAUSA: ESC / P");

        return istruzioni;
    }
}
