package view;

import model.LevelModel;

import javax.swing.Box;
import java.awt.Color;

/** Titoli di coda mostrati dopo l'ultimo livello (US-26). */
public class CreditsView extends OverlayView {
    private static final Color BORDER_ACCENT = new Color(180, 90, 220);
    private static final Color TITLE_COLOR = new Color(255, 65, 170);
    private static final Color ACCENT = new Color(80, 240, 180);
    private static final Color TEXT_COLOR = new Color(240, 225, 255);
    private static final String[] AUTHORS = {"Angela", "Matthias", "Roberto", "Simona"};

    public CreditsView(LevelModel model) {
        super(model, BORDER_ACCENT);

        cardPanel.add(createLabel("CHASING STARS", 30, TITLE_COLOR));
        cardPanel.add(createLabel("a sky without a sun", 16, TEXT_COLOR));
        cardPanel.add(Box.createVerticalStrut(28));

        cardPanel.add(createLabel("Un gioco di", 16, ACCENT));
        cardPanel.add(Box.createVerticalStrut(8));
        for (String author : AUTHORS) {
            cardPanel.add(createLabel(author, 18, TEXT_COLOR));
            cardPanel.add(Box.createVerticalStrut(4));
        }

        cardPanel.add(Box.createVerticalStrut(24));
        cardPanel.add(createLabel("Grazie per aver giocato!", 16, ACCENT));
    }

    @Override
    protected boolean shouldBeVisible(LevelModel model) {
        return model.isCredits();
    }
}
