
package view;

import model.GameModelListener;
import model.LevelModel;
import model.Player;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class HUDView extends JPanel implements GameModelListener {
    // test rosso: fallimento, codice ancora non implementato
    private final LevelModel model;

    private final JLabel healthLabel;
    private final JLabel livesLabel;
    private final JLabel starbitsLabel;
    private final JLabel requiredStarbitsLabel;

    private static final Color PINK = new Color(255, 65, 170);
    private static final Color TEXT_COLOR = new Color(240, 225, 255);
    private static final Color EMPTY_HEART = new Color(100, 65, 100);

    public HUDView(LevelModel model) {
        // test rosso: inizializzo i campi final per compilare, ma non aggiungo nulla al pannello
        this.model = model;
        this.healthLabel = new JLabel();
        this.livesLabel = new JLabel();
        this.starbitsLabel = new JLabel();
        this.requiredStarbitsLabel = new JLabel();
    }
    @Override
    public void onModelUpdated(LevelModel updatedModel) {
        // test rosso: metodo vuoto, non aggiorna ancora nulla
    }
}
