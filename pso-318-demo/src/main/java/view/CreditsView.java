package view;

import model.LevelModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import java.awt.Color;
import java.awt.Dimension;

/** Titoli di coda mostrati dopo l'ultimo livello (US-26): scorrono dal basso verso l'alto, come nei film. */
public class CreditsView extends OverlayView {
    private static final Color TITLE_COLOR = new Color(255, 65, 170);
    private static final Color ACCENT = new Color(80, 240, 180);
    private static final Color TEXT_COLOR = new Color(240, 225, 255);
    private static final String[] AUTHORS = {"Angela", "Matthias", "Roberto", "Simona"};

    private double progress;

    public CreditsView(LevelModel model) {
        super(model, TITLE_COLOR);

        // Sfondo pieno e nessun riquadro: si vede solo il testo che scorre
        setOpaque(true);
        setBackground(Color.BLACK);
        cardPanel.setOpaque(false);
        cardPanel.setBorder(BorderFactory.createEmptyBorder());

        cardPanel.add(createLabel("CHASING STARS", 48, TITLE_COLOR));
        cardPanel.add(Box.createVerticalStrut(8));
        cardPanel.add(createLabel("a sky without a sun", 22, TEXT_COLOR));
        cardPanel.add(Box.createVerticalStrut(100));

        cardPanel.add(createLabel("Un gioco di", 22, ACCENT));
        cardPanel.add(Box.createVerticalStrut(24));
        for (String author : AUTHORS) {
            cardPanel.add(createLabel(author, 28, TEXT_COLOR));
            cardPanel.add(Box.createVerticalStrut(16));
        }

        cardPanel.add(Box.createVerticalStrut(100));
        cardPanel.add(createLabel("Grazie per aver giocato!", 28, ACCENT));
    }

    @Override
    protected boolean shouldBeVisible(LevelModel model) {
        return model.isCredits();
    }

    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        progress = updatedModel.getCreditsProgress();
        placeText();
        super.onModelUpdated(updatedModel);
    }

    @Override
    public void doLayout() {
        placeText();
    }

    /** Il testo parte sotto il bordo inferiore (progress 0) e finisce sopra quello superiore (progress 1). */
    private void placeText() {
        Dimension size = cardPanel.getPreferredSize();
        int x = (getWidth() - size.width) / 2;
        int y = (int) Math.round(getHeight() - progress * (getHeight() + size.height));
        cardPanel.setBounds(x, y, size.width, size.height);
        cardPanel.validate();
    }
}
